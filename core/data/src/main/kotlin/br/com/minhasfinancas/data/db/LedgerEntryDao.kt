package br.com.minhasfinancas.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LedgerEntryDao {

    @Insert
    suspend fun insert(entity: LedgerEntryEntity): Long

    @Query(
        """
        SELECT * FROM ledger_entries
        WHERE accountId = :accountId
          AND (:fromDay IS NULL OR occurredOnEpochDay >= :fromDay)
          AND (:toDay IS NULL OR occurredOnEpochDay <= :toDay)
          AND (:kind IS NULL OR kind = :kind)
        ORDER BY occurredOnEpochDay DESC, id DESC
        """,
    )
    fun observeEntries(
        accountId: Long,
        fromDay: Long?,
        toDay: Long?,
        kind: String?,
    ): Flow<List<LedgerEntryEntity>>

    @Query(
        """
        SELECT
            COALESCE(SUM(CASE WHEN kind = 'INCOME' THEN amountCents ELSE 0 END), 0) AS incomeCents,
            COALESCE(SUM(CASE WHEN kind = 'EXPENSE' THEN -amountCents ELSE 0 END), 0) AS expenseCents,
            COALESCE(SUM(CASE WHEN kind = 'TRANSFER_IN' THEN amountCents ELSE 0 END), 0) AS transferInCents,
            COALESCE(SUM(CASE WHEN kind = 'TRANSFER_OUT' THEN -amountCents ELSE 0 END), 0) AS transferOutCents
        FROM ledger_entries
        WHERE accountId = :accountId
        """,
    )
    fun observeTotals(accountId: Long): Flow<LedgerTotals>

    @Query("SELECT * FROM ledger_entries WHERE transferId = :transferId ORDER BY id")
    suspend fun getByTransferId(transferId: Long): List<LedgerEntryEntity>

    @Query(
        """
        SELECT * FROM ledger_entries
        WHERE kind = 'EXPENSE'
          AND status = 'SETTLED'
          AND occurredOnEpochDay >= :fromDay
          AND occurredOnEpochDay <= :toDay
        """,
    )
    suspend fun getSettledExpensesInRange(fromDay: Long, toDay: Long): List<LedgerEntryEntity>
}
