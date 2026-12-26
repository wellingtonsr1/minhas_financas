package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.model.BudgetAlertLevel

object BudgetCalculator {
    fun alertLevel(consumedPercent: Double): BudgetAlertLevel = when {
        consumedPercent >= 100.0 -> BudgetAlertLevel.EXCEEDED
        consumedPercent >= 90.0 -> BudgetAlertLevel.CRITICAL
        consumedPercent >= 75.0 -> BudgetAlertLevel.ATTENTION
        consumedPercent >= 50.0 -> BudgetAlertLevel.ATTENTION_LIGHT
        else -> BudgetAlertLevel.NORMAL
    }

    fun consumedPercent(spentCents: Long, plannedCents: Long): Double =
        if (plannedCents == 0L) 0.0 else (spentCents * 100.0) / plannedCents

    fun remainingCents(plannedCents: Long, spentCents: Long): Long =
        plannedCents - spentCents
}