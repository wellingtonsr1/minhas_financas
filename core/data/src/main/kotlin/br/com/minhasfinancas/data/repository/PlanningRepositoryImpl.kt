package br.com.minhasfinancas.data.repository

import br.com.minhasfinancas.data.db.MonthlyReserveEntity
import br.com.minhasfinancas.data.db.PlanningDao
import br.com.minhasfinancas.domain.model.SpendingCapacity
import br.com.minhasfinancas.domain.repository.PlanningRepository
import br.com.minhasfinancas.domain.usecase.SpendingCapacityCalculator
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class PlanningRepositoryImpl @Inject constructor(
    private val dao: PlanningDao,
) : PlanningRepository {

    override fun observeMonthlyReserve(yearMonth: YearMonth): Flow<Long> =
        dao.observeMonthlyReserve(yearMonth.toString()).map { it ?: 0L }

    override suspend fun setMonthlyReserve(yearMonth: YearMonth, monthlyReserveCents: Long) {
        dao.upsertMonthlyReserve(
            MonthlyReserveEntity(
                yearMonth = yearMonth.toString(),
                reserveCents = monthlyReserveCents,
            ),
        )
    }

    override fun observeSpendingCapacity(today: LocalDate): Flow<SpendingCapacity> {
        val yearMonth = YearMonth.from(today)
        val fromDay = yearMonth.atDay(1).toEpochDay()
        val toDay = yearMonth.atEndOfMonth().toEpochDay()
        return combine(
            dao.observeActiveAccountsBalance(),
            observeMonthlyReserve(yearMonth),
            dao.observePendingTotals(fromDay, toDay),
            dao.observePendingInvoicesUnpaid(fromDay, toDay),
        ) { balance, reserve, pending, invoices ->
            SpendingCapacityCalculator.compute(
                yearMonth = yearMonth,
                today = today,
                activeAccountsBalanceCents = balance,
                monthlyReserveCents = reserve,
                pendingIncomeCents = pending.pendingIncomeCents,
                pendingExpenseCents = pending.pendingExpenseCents,
                pendingInvoicesCents = invoices,
            )
        }
    }
}
