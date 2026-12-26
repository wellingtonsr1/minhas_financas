package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.model.SpendingCapacity
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpendingCapacityCalculatorTest {

    private val december = YearMonth.of(2026, 12)
    private val today = LocalDate.of(2026, 12, 26)

    @Test
    fun compute_subtractsReserveAndObligationsFromActiveBalance() {
        val capacity = SpendingCapacityCalculator.compute(
            yearMonth = december,
            today = today,
            activeAccountsBalanceCents = 500_000L,
            monthlyReserveCents = 100_000L,
            pendingIncomeCents = 300_000L,
            pendingExpenseCents = 50_000L,
            pendingInvoicesCents = 80_000L,
        )

        // Disponível = saldo - reserva - despesas previstas - faturas previstas (sem receita prevista)
        assertEquals(270_000L, capacity.availableCents)
        // Sobra prevista = saldo + receitas previstas - despesas previstas - faturas previstas
        assertEquals(670_000L, capacity.projectedEndBalanceCents)
        assertEquals(500_000L, capacity.activeAccountsBalanceCents)
        assertEquals(100_000L, capacity.monthlyReserveCents)
        assertEquals(300_000L, capacity.pendingIncomeCents)
        assertEquals(50_000L, capacity.pendingExpenseCents)
        assertEquals(80_000L, capacity.pendingInvoicesCents)
    }

    @Test
    fun compute_daysRemainingIncludesToday() {
        val capacity = SpendingCapacityCalculator.compute(
            yearMonth = december,
            today = today,
            activeAccountsBalanceCents = 0L,
            monthlyReserveCents = 0L,
            pendingIncomeCents = 0L,
            pendingExpenseCents = 0L,
            pendingInvoicesCents = 0L,
        )
        assertEquals(6, capacity.daysRemaining)
        assertEquals(december.atDay(1).toEpochDay(), capacity.monthStartEpochDay)
        assertEquals(december.atEndOfMonth().toEpochDay(), capacity.monthEndEpochDay)
    }

    @Test
    fun compute_afterMonthEndHasNoDaysRemaining() {
        val capacity = SpendingCapacityCalculator.compute(
            yearMonth = december,
            today = LocalDate.of(2027, 1, 2),
            activeAccountsBalanceCents = 10_000L,
            monthlyReserveCents = 0L,
            pendingIncomeCents = 0L,
            pendingExpenseCents = 0L,
            pendingInvoicesCents = 0L,
        )
        assertEquals(0, capacity.daysRemaining)
        assertEquals(0L, capacity.dailyLimitCents)
        assertEquals(0L, capacity.lastDayLimitCents)
    }

    @Test
    fun compute_negativeAvailableGivesZeroDailyLimit() {
        val capacity = SpendingCapacityCalculator.compute(
            yearMonth = december,
            today = today,
            activeAccountsBalanceCents = 10_000L,
            monthlyReserveCents = 0L,
            pendingIncomeCents = 0L,
            pendingExpenseCents = 50_000L,
            pendingInvoicesCents = 0L,
        )
        assertEquals(-40_000L, capacity.availableCents)
        assertEquals(0L, capacity.dailyLimitCents)
        assertEquals(0L, capacity.lastDayLimitCents)
    }

    @Test
    fun splitDaily_putsRemainderOnLastDay() {
        assertEquals(3_333L to 3_334L, SpendingCapacityCalculator.splitDaily(10_000L, 3))
        assertEquals(100L to 100L, SpendingCapacityCalculator.splitDaily(600L, 6))
        assertEquals(0L to 0L, SpendingCapacityCalculator.splitDaily(0L, 6))
        assertEquals(0L to 0L, SpendingCapacityCalculator.splitDaily(1_000L, 0))
    }

    @Test
    fun simulatePurchase_withinAvailable() {
        val capacity = SpendingCapacity(
            monthStartEpochDay = 20_788L,
            monthEndEpochDay = 20_818L,
            referenceEpochDay = 20_812L,
            daysRemaining = 6,
            activeAccountsBalanceCents = 600_000L,
            monthlyReserveCents = 0L,
            pendingIncomeCents = 0L,
            pendingExpenseCents = 0L,
            pendingInvoicesCents = 0L,
            availableCents = 600_000L,
            dailyLimitCents = 100_000L,
            lastDayLimitCents = 100_000L,
            projectedEndBalanceCents = 600_000L,
        )

        val impact = SpendingCapacityCalculator.simulatePurchase(capacity, 150_000L)

        assertEquals(450_000L, impact.availableAfterCents)
        assertEquals(75_000L, impact.dailyLimitAfterCents)
        assertEquals(75_000L, impact.lastDayLimitAfterCents)
        assertEquals(450_000L, impact.projectedEndAfterCents)
        assertFalse(impact.exceedsAvailable)
    }

    @Test
    fun simulatePurchase_exceedsAvailable() {
        val capacity = SpendingCapacity(
            monthStartEpochDay = 20_788L,
            monthEndEpochDay = 20_818L,
            referenceEpochDay = 20_812L,
            daysRemaining = 6,
            activeAccountsBalanceCents = 60_000L,
            monthlyReserveCents = 0L,
            pendingIncomeCents = 0L,
            pendingExpenseCents = 0L,
            pendingInvoicesCents = 0L,
            availableCents = 60_000L,
            dailyLimitCents = 10_000L,
            lastDayLimitCents = 10_000L,
            projectedEndBalanceCents = 60_000L,
        )

        val impact = SpendingCapacityCalculator.simulatePurchase(capacity, 100_000L)

        assertEquals(-40_000L, impact.availableAfterCents)
        assertEquals(0L, impact.dailyLimitAfterCents)
        assertEquals(0L, impact.lastDayLimitAfterCents)
        assertTrue(impact.exceedsAvailable)
    }

    @Test
    fun simulateCardPurchase_beforeClosingDueInCurrentMonth() {
        val capacity = capacityOf(available = 500_000L, month = december, daysRemaining = 6)
        val impact = SpendingCapacityCalculator.simulateCardPurchase(
            capacity = capacity,
            totalAmountCents = 30_000L,
            installmentsCount = 1,
            purchaseDate = LocalDate.of(2026, 12, 5),
            closingDay = 10,
            dueDay = 17,
        )
        assertEquals(30_000L, impact.impactThisMonthCents)
        assertEquals(0L, impact.futureInstallmentsCents)
        assertEquals(470_000L, impact.availableAfterCents)
        assertFalse(impact.exceedsAvailable)
    }

    @Test
    fun simulateCardPurchase_afterClosingCountsOnlyInFutureMonths() {
        val capacity = capacityOf(available = 500_000L, month = december, daysRemaining = 6)
        val impact = SpendingCapacityCalculator.simulateCardPurchase(
            capacity = capacity,
            totalAmountCents = 30_000L,
            installmentsCount = 1,
            purchaseDate = LocalDate.of(2026, 12, 26),
            closingDay = 10,
            dueDay = 17,
        )
        assertEquals(0L, impact.impactThisMonthCents)
        assertEquals(30_000L, impact.futureInstallmentsCents)
        assertEquals(500_000L, impact.availableAfterCents)
    }

    @Test
    fun simulateCardPurchase_installmentsSplitByInvoiceDueDate() {
        val capacity = capacityOf(available = 500_000L, month = december, daysRemaining = 6)
        val impact = SpendingCapacityCalculator.simulateCardPurchase(
            capacity = capacity,
            totalAmountCents = 30_000L,
            installmentsCount = 3,
            purchaseDate = LocalDate.of(2026, 12, 5),
            closingDay = 10,
            dueDay = 17,
        )
        // Parcelas de 100,00: vencem em dez, jan e fev. Só dez entra no mês.
        assertEquals(10_000L, impact.impactThisMonthCents)
        assertEquals(20_000L, impact.futureInstallmentsCents)
        assertEquals(490_000L, impact.availableAfterCents)
        assertEquals(490_000L, impact.projectedEndAfterCents)
    }

    @Test
    fun simulateCardPurchase_exceedingAvailable() {
        val capacity = capacityOf(available = 10_000L, month = december, daysRemaining = 6)
        val impact = SpendingCapacityCalculator.simulateCardPurchase(
            capacity = capacity,
            totalAmountCents = 30_000L,
            installmentsCount = 1,
            purchaseDate = LocalDate.of(2026, 12, 5),
            closingDay = 10,
            dueDay = 17,
        )
        assertEquals(-20_000L, impact.availableAfterCents)
        assertEquals(0L, impact.dailyLimitAfterCents)
        assertTrue(impact.exceedsAvailable)
    }

    private fun capacityOf(available: Long, month: YearMonth, daysRemaining: Int) = SpendingCapacity(
        monthStartEpochDay = month.atDay(1).toEpochDay(),
        monthEndEpochDay = month.atEndOfMonth().toEpochDay(),
        referenceEpochDay = LocalDate.of(2026, 12, 26).toEpochDay(),
        daysRemaining = daysRemaining,
        activeAccountsBalanceCents = available,
        monthlyReserveCents = 0L,
        pendingIncomeCents = 0L,
        pendingExpenseCents = 0L,
        pendingInvoicesCents = 0L,
        availableCents = available,
        dailyLimitCents = 0L,
        lastDayLimitCents = 0L,
        projectedEndBalanceCents = available,
    )
}
