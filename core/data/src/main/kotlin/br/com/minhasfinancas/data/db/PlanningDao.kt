package br.com.minhasfinancas.data.db

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Tabela legada (v7). Mantida para preservar dados; não é mais usada.
 */
@Entity(tableName = "planning_settings")
data class PlanningSettingsEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    val monthlyReserveCents: Long,
) {
    companion object {
        const val SINGLETON_ID = 1
    }
}

@Entity(tableName = "monthly_reserves")
data class MonthlyReserveEntity(
    @PrimaryKey val yearMonth: String,
    val reserveCents: Long,
)

data class PendingTotalsRow(
    val pendingIncomeCents: Long,
    val pendingExpenseCents: Long,
)

@Dao
interface PlanningDao {

    @Query("SELECT reserveCents FROM monthly_reserves WHERE yearMonth = :yearMonth")
    fun observeMonthlyReserve(yearMonth: String): Flow<Long?>

    @Query("SELECT reserveCents FROM monthly_reserves WHERE yearMonth = :yearMonth")
    suspend fun getMonthlyReserve(yearMonth: String): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMonthlyReserve(entity: MonthlyReserveEntity)

    /**
     * Saldo das contas ativas, considerando apenas lançamentos SETTLED.
     * Contas arquivadas ficam fora.
     */
    @Query(
        """
        SELECT COALESCE(SUM(
            a.initialBalanceCents + COALESCE(
                (SELECT SUM(l.amountCents) FROM ledger_entries l
                 WHERE l.accountId = a.id AND l.status = 'SETTLED'), 0
            )
        ), 0)
        FROM accounts a
        WHERE a.status = 'ACTIVE'
        """,
    )
    fun observeActiveAccountsBalance(): Flow<Long>

    /**
     * Receitas e despesas previstas (PENDING) no intervalo de datas.
     * Transferências e pagamentos de fatura não entram.
     */
    @Query(
        """
        SELECT
            COALESCE(SUM(CASE WHEN kind = 'INCOME' THEN amountCents ELSE 0 END), 0) AS pendingIncomeCents,
            COALESCE(SUM(CASE WHEN kind = 'EXPENSE' THEN -amountCents ELSE 0 END), 0) AS pendingExpenseCents
        FROM ledger_entries
        WHERE status = 'PENDING'
          AND kind IN ('INCOME', 'EXPENSE')
          AND occurredOnEpochDay >= :fromDay
          AND occurredOnEpochDay <= :toDay
        """,
    )
    fun observePendingTotals(fromDay: Long, toDay: Long): Flow<PendingTotalsRow>

    /**
     * Soma do que ainda falta pagar nas faturas de cartão com vencimento no intervalo.
     * Saldo devedor = parcelas ACTIVE da fatura - valor já pago.
     */
    @Query(
        """
        SELECT COALESCE(SUM(
            (SELECT COALESCE(SUM(i.amountCents), 0) FROM card_installments i
             WHERE i.invoiceId = inv.id AND i.status = 'ACTIVE') - inv.paidCents
        ), 0)
        FROM card_invoices inv
        WHERE inv.status != 'PAID'
          AND inv.dueEpochDay >= :fromDay
          AND inv.dueEpochDay <= :toDay
          AND ((SELECT COALESCE(SUM(i.amountCents), 0) FROM card_installments i
                WHERE i.invoiceId = inv.id AND i.status = 'ACTIVE') - inv.paidCents) > 0
        """,
    )
    fun observePendingInvoicesUnpaid(fromDay: Long, toDay: Long): Flow<Long>
}
