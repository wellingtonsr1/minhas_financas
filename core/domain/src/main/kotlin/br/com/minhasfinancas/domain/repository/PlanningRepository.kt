package br.com.minhasfinancas.domain.repository

import br.com.minhasfinancas.domain.model.SpendingCapacity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface PlanningRepository {
    fun observeMonthlyReserve(): Flow<Long>
    suspend fun setMonthlyReserve(monthlyReserveCents: Long)
    fun observeSpendingCapacity(today: LocalDate): Flow<SpendingCapacity>
}
