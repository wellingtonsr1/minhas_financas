package br.com.minhasfinancas.domain.model

import kotlin.math.abs

data class AccountBalance(
    val initialCents: Long,
    val entriesCents: Long,
    val exitsCents: Long,
    val transfersInCents: Long,
    val transfersOutCents: Long,
) {
    val currentCents: Long
        get() = initialCents + entriesCents - exitsCents + transfersInCents - transfersOutCents

    companion object {
        fun of(initialCents: Long, entries: List<LedgerEntry>): AccountBalance {
            var income = 0L
            var expense = 0L
            var transferIn = 0L
            var transferOut = 0L
            entries.forEach { entry ->
                when (entry.kind) {
                    LedgerEntryKind.INCOME -> income += entry.amountCents
                    LedgerEntryKind.EXPENSE -> expense += abs(entry.amountCents)
                    LedgerEntryKind.TRANSFER_IN -> transferIn += entry.amountCents
                    LedgerEntryKind.TRANSFER_OUT -> transferOut += abs(entry.amountCents)
                    LedgerEntryKind.CARD_PAYMENT -> expense += abs(entry.amountCents)
                }
            }
            return AccountBalance(
                initialCents = initialCents,
                entriesCents = income,
                exitsCents = expense,
                transfersInCents = transferIn,
                transfersOutCents = transferOut,
            )
        }
    }
}
