package br.com.minhasfinancas.data.db

data class CardInstallmentSpendRow(
    val amountCents: Long,
    val categoryId: Long,
    val dueEpochDay: Long,
)