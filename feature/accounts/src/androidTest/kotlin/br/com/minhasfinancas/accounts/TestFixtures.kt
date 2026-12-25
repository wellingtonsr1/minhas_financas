package br.com.minhasfinancas.accounts

import br.com.minhasfinancas.domain.model.Account
import br.com.minhasfinancas.domain.model.AccountBalance
import br.com.minhasfinancas.domain.model.AccountStatus
import br.com.minhasfinancas.domain.model.AccountSummary
import br.com.minhasfinancas.domain.model.AccountType
import br.com.minhasfinancas.domain.model.LedgerEntry
import br.com.minhasfinancas.domain.model.LedgerEntryKind
import br.com.minhasfinancas.domain.model.Transfer
import java.time.LocalDate

object TestFixtures {

    fun account(
        id: Long = 1,
        name: String = "Carteira",
        status: AccountStatus = AccountStatus.ACTIVE,
        balanceCents: Long = 10_000,
        type: AccountType = AccountType.CASH,
    ) = Account(
        id = id,
        name = name,
        type = type,
        institution = "Banco Teste",
        initialBalanceCents = 10_000,
        initialBalanceDate = LocalDate.of(2026, 1, 1),
        colorArgb = 0xFF6750A4,
        iconKey = "wallet",
        description = "Conta de teste",
        status = status,
        createdAt = id,
        archivedAt = null,
    )

    fun summary(
        id: Long = 1,
        name: String = "Carteira",
        status: AccountStatus = AccountStatus.ACTIVE,
        balanceCents: Long = 10_000,
        type: AccountType = AccountType.CASH,
    ) = AccountSummary(account(id, name, status, balanceCents, type), balanceCents)

    fun balance() = AccountBalance(
        initialCents = 10_000,
        entriesCents = 5_000,
        exitsCents = 2_000,
        transfersInCents = 3_000,
        transfersOutCents = 1_000,
    )

    fun entry(
        id: Long = 1,
        kind: LedgerEntryKind = LedgerEntryKind.TRANSFER_IN,
        amountCents: Long = 3_000,
        transferId: Long? = 1,
    ) = LedgerEntry(
        id = id,
        accountId = 1,
        kind = kind,
        amountCents = amountCents,
        date = LocalDate.of(2026, 12, 20),
        description = "Teste",
        transferId = transferId,
        createdAt = 0,
    )

    fun transfer() = Transfer(
        id = 1,
        fromAccountId = 2,
        toAccountId = 1,
        amountCents = 3_000,
        date = LocalDate.of(2026, 12, 20),
        description = "Teste",
        requestId = "req-1",
        createdAt = 0,
    )
}
