package br.com.minhasfinancas.domain.repository

import br.com.minhasfinancas.domain.model.SpendingCapacity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.YearMonth

interface PlanningRepository {
    fun observeMonthlyReserve(yearMonth: YearMonth): Flow<Long>
    suspend fun setMonthlyReserve(yearMonth: YearMonth, monthlyReserveCents: Long)
    fun observeSpendingCapacity(today: LocalDate): Flow<SpendingCapacity>
}
