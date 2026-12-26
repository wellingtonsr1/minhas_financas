package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.model.BudgetAlertLevel
import org.junit.Assert.assertEquals
import org.junit.Test

class BudgetCalculatorTest {

    @Test
    fun alertLevel_normalBelow50() {
        assertEquals(BudgetAlertLevel.NORMAL, BudgetCalculator.alertLevel(0.0))
        assertEquals(BudgetAlertLevel.NORMAL, BudgetCalculator.alertLevel(49.9))
    }

    @Test
    fun alertLevel_attentionLight50to74() {
        assertEquals(BudgetAlertLevel.ATTENTION_LIGHT, BudgetCalculator.alertLevel(50.0))
        assertEquals(BudgetAlertLevel.ATTENTION_LIGHT, BudgetCalculator.alertLevel(74.9))
    }

    @Test
    fun alertLevel_attention75to89() {
        assertEquals(BudgetAlertLevel.ATTENTION, BudgetCalculator.alertLevel(75.0))
        assertEquals(BudgetAlertLevel.ATTENTION, BudgetCalculator.alertLevel(89.9))
    }

    @Test
    fun alertLevel_critical90to99() {
        assertEquals(BudgetAlertLevel.CRITICAL, BudgetCalculator.alertLevel(90.0))
        assertEquals(BudgetAlertLevel.CRITICAL, BudgetCalculator.alertLevel(99.9))
    }

    @Test
    fun alertLevel_exceededAt100() {
        assertEquals(BudgetAlertLevel.EXCEEDED, BudgetCalculator.alertLevel(100.0))
        assertEquals(BudgetAlertLevel.EXCEEDED, BudgetCalculator.alertLevel(150.0))
    }

    @Test
    fun consumedPercent_zeroPlanned() {
        assertEquals(0.0, BudgetCalculator.consumedPercent(100L, 0L), 0.001)
    }

    @Test
    fun consumedPercent_normal() {
        assertEquals(50.0, BudgetCalculator.consumedPercent(5000L, 10000L), 0.001)
    }

    @Test
    fun remainingCents() {
        assertEquals(5000L, BudgetCalculator.remainingCents(10000L, 5000L))
        assertEquals(-1000L, BudgetCalculator.remainingCents(10000L, 11000L))
    }
}