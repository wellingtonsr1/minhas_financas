package br.com.minhasfinancas.domain.model

/**
 * Capacidade de gasto e projeção financeira do mês.
 * Todos os valores em centavos.
 */
data class SpendingCapacity(
    val monthStartEpochDay: Long,
    val monthEndEpochDay: Long,
    val referenceEpochDay: Long,
    val daysRemaining: Int,
    val activeAccountsBalanceCents: Long,
    val monthlyReserveCents: Long,
    val pendingIncomeCents: Long,
    val pendingExpenseCents: Long,
    val pendingInvoicesCents: Long,
    val availableCents: Long,
    val dailyLimitCents: Long,
    val lastDayLimitCents: Long,
    val projectedEndBalanceCents: Long,
)

data class PurchaseImpact(
    val amountCents: Long,
    val availableBeforeCents: Long,
    val availableAfterCents: Long,
    val dailyLimitAfterCents: Long,
    val lastDayLimitAfterCents: Long,
    val projectedEndBeforeCents: Long,
    val projectedEndAfterCents: Long,
    val exceedsAvailable: Boolean,
)
