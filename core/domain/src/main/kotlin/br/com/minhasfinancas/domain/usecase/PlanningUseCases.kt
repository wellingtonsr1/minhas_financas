package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.model.SpendingCapacity
import br.com.minhasfinancas.domain.repository.PlanningRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

class GetSpendingCapacity @Inject constructor(
    private val repository: PlanningRepository,
) {
    operator fun invoke(today: LocalDate = LocalDate.now()): Flow<SpendingCapacity> =
        repository.observeSpendingCapacity(today)
}

class GetMonthlyReserve @Inject constructor(
    private val repository: PlanningRepository,
) {
    operator fun invoke(): Flow<Long> = repository.observeMonthlyReserve()
}

class SetMonthlyReserve @Inject constructor(
    private val repository: PlanningRepository,
) {
    suspend operator fun invoke(monthlyReserveCents: Long): Result<Unit> = runCatching {
        require(monthlyReserveCents >= 0L) { "A reserva mensal não pode ser negativa." }
        repository.setMonthlyReserve(monthlyReserveCents)
    }
}
