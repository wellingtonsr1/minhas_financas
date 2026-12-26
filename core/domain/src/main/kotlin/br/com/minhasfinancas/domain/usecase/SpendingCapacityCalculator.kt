package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.model.PurchaseImpact
import br.com.minhasfinancas.domain.model.SpendingCapacity
import java.time.LocalDate
import java.time.YearMonth

object SpendingCapacityCalculator {

    fun compute(
        yearMonth: YearMonth,
        today: LocalDate,
        activeAccountsBalanceCents: Long,
        monthlyReserveCents: Long,
        pendingIncomeCents: Long,
        pendingExpenseCents: Long,
        pendingInvoicesCents: Long,
    ): SpendingCapacity {
        val monthStartEpochDay = yearMonth.atDay(1).toEpochDay()
        val monthEndEpochDay = yearMonth.atEndOfMonth().toEpochDay()
        val todayEpochDay = today.toEpochDay()
        val daysRemaining = if (todayEpochDay > monthEndEpochDay) {
            0
        } else {
            (monthEndEpochDay - maxOf(todayEpochDay, monthStartEpochDay) + 1L).toInt()
        }

        val obligationsCents = pendingExpenseCents + pendingInvoicesCents
        val availableCents = activeAccountsBalanceCents - monthlyReserveCents - obligationsCents
        val (dailyLimitCents, lastDayLimitCents) = splitDaily(availableCents, daysRemaining)
        val projectedEndBalanceCents =
            activeAccountsBalanceCents + pendingIncomeCents - obligationsCents

        return SpendingCapacity(
            monthStartEpochDay = monthStartEpochDay,
            monthEndEpochDay = monthEndEpochDay,
            referenceEpochDay = todayEpochDay,
            daysRemaining = daysRemaining,
            activeAccountsBalanceCents = activeAccountsBalanceCents,
            monthlyReserveCents = monthlyReserveCents,
            pendingIncomeCents = pendingIncomeCents,
            pendingExpenseCents = pendingExpenseCents,
            pendingInvoicesCents = pendingInvoicesCents,
            availableCents = availableCents,
            dailyLimitCents = dailyLimitCents,
            lastDayLimitCents = lastDayLimitCents,
            projectedEndBalanceCents = projectedEndBalanceCents,
        )
    }

    /**
     * Divide o disponível igualmente pelos dias restantes.
     * Os centavos restantes ficam no último dia.
     * Sem dias restantes ou sem disponível, retorna zero.
     */
    fun splitDaily(availableCents: Long, daysRemaining: Int): Pair<Long, Long> {
        if (daysRemaining <= 0 || availableCents <= 0L) return 0L to 0L
        val base = availableCents / daysRemaining
        val lastDay = availableCents - base * (daysRemaining - 1)
        return base to lastDay
    }

    fun simulatePurchase(capacity: SpendingCapacity, amountCents: Long): PurchaseImpact {
        require(amountCents >= 0L) { "O valor deve ser maior ou igual a zero." }
        val availableAfter = capacity.availableCents - amountCents
        val (dailyAfter, lastAfter) = splitDaily(availableAfter, capacity.daysRemaining)
        return PurchaseImpact(
            amountCents = amountCents,
            availableBeforeCents = capacity.availableCents,
            availableAfterCents = availableAfter,
            dailyLimitAfterCents = dailyAfter,
            lastDayLimitAfterCents = lastAfter,
            projectedEndBeforeCents = capacity.projectedEndBalanceCents,
            projectedEndAfterCents = capacity.projectedEndBalanceCents - amountCents,
            exceedsAvailable = availableAfter < 0L,
        )
    }
}
