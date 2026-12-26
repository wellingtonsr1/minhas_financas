package br.com.minhasfinancas.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class CardCalculatorsTest {

    @Test
    fun split_oddAmount_allocatesRemainderToFirstInstallment() {
        val parts = CardInstallmentCalculator.split(10000L, 3)
        assertEquals(listOf(3334L, 3333L, 3333L), parts)
        assertEquals(10000L, parts.sum())
    }

    @Test
    fun invoiceCycle_afterClosingDay_movesToNextMonth() {
        val ym = CardInvoiceCycle.invoiceYearMonth(LocalDate.of(2026, 3, 16), closingDay = 15)
        assertEquals(YearMonth.of(2026, 4), ym)
    }

    @Test
    fun invoiceCycle_onClosingDay_staysInCurrentMonth() {
        val ym = CardInvoiceCycle.invoiceYearMonth(LocalDate.of(2026, 3, 15), closingDay = 15)
        assertEquals(YearMonth.of(2026, 3), ym)
    }
}
