package br.com.minhasfinancas.domain.model

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class AccountBalanceTest {

    private fun entry(kind: LedgerEntryKind, amount: Long) = LedgerEntry(
        id = 1,
        accountId = 1,
        kind = kind,
        amountCents = amount,
        date = LocalDate.of(2026, 1, 1),
        description = null,
        transferId = null,
        createdAt = 0,
    )

    @Test
    fun `saldo sem lancamentos igual ao inicial`() {
        val balance = AccountBalance.of(10_000, emptyList())
        assertEquals(10_000, balance.currentCents)
    }

    @Test
    fun `saldo soma entradas saidas e transferencias`() {
        val entries = listOf(
            entry(LedgerEntryKind.INCOME, 5_000),
            entry(LedgerEntryKind.EXPENSE, -2_000),
            entry(LedgerEntryKind.TRANSFER_IN, 3_000),
            entry(LedgerEntryKind.TRANSFER_OUT, -1_000),
        )
        val balance = AccountBalance.of(1_000, entries)
        assertEquals(5_000, balance.entriesCents)
        assertEquals(2_000, balance.exitsCents)
        assertEquals(3_000, balance.transfersInCents)
        assertEquals(1_000, balance.transfersOutCents)
        assertEquals(6_000, balance.currentCents)
    }

    @Test
    fun `saldo negativo e permitido`() {
        val balance = AccountBalance.of(1_000, listOf(entry(LedgerEntryKind.EXPENSE, -5_000)))
        assertEquals(-4_000, balance.currentCents)
    }

    @Test
    fun `transferencia nao e receita nem despesa`() {
        val transfer = entry(LedgerEntryKind.TRANSFER_IN, 2_000)
        assertFalse(transfer.kind == LedgerEntryKind.INCOME)
        assertFalse(transfer.kind == LedgerEntryKind.EXPENSE)
    }
}
