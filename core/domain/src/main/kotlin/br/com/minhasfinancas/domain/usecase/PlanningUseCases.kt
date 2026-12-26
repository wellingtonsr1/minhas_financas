package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.model.SpendingCapacity
import br.com.minhasfinancas.domain.repository.PlanningRepository
import java.time.Clock
import java.time.Duration
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow

class GetSpendingCapacity @Inject constructor(
    private val repository: PlanningRepository,
) {
    /**
     * Emite a capacidade do mês corrente e atualiza na virada do dia.
     */
    operator fun invoke(clock: Clock = Clock.systemDefaultZone()): Flow<SpendingCapacity> =
        currentDateFlow(clock).flatMapLatest { today ->
            repository.observeSpendingCapacity(today)
        }

    internal fun currentDateFlow(clock: Clock): Flow<LocalDate> = flow {
        while (true) {
            val today = LocalDate.now(clock)
            emit(today)
            val nextMidnight = today.plusDays(1).atStartOfDay(clock.zone)
            val waitMillis = Duration.between(clock.instant(), nextMidnight.toInstant())
                .toMillis()
                .coerceAtLeast(1_000L)
            delay(waitMillis)
        }
    }
}

class GetMonthlyReserve @Inject constructor(
    private val repository: PlanningRepository,
) {
    operator fun invoke(yearMonth: YearMonth = YearMonth.now()): Flow<Long> =
        repository.observeMonthlyReserve(yearMonth)
}

class SetMonthlyReserve @Inject constructor(
    private val repository: PlanningRepository,
) {
    suspend operator fun invoke(
        monthlyReserveCents: Long,
        yearMonth: YearMonth = YearMonth.now(),
    ): Result<Unit> = runCatching {
        require(monthlyReserveCents >= 0L) { "A reserva mensal não pode ser negativa." }
        repository.setMonthlyReserve(yearMonth, monthlyReserveCents)
    }
}
