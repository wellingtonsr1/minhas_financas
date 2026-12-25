package br.com.minhasfinancas.domain.model

import java.time.LocalDate

data class Account(
    val id: Long,
    val name: String,
    val type: AccountType,
    val institution: String?,
    val initialBalanceCents: Long,
    val initialBalanceDate: LocalDate,
    val colorArgb: Long,
    val iconKey: String,
    val description: String?,
    val status: AccountStatus,
    val createdAt: Long,
    val archivedAt: Long?,
)

data class AccountDraft(
    val name: String,
    val type: AccountType,
    val institution: String?,
    val initialBalanceCents: Long,
    val initialBalanceDate: LocalDate,
    val colorArgb: Long,
    val iconKey: String,
    val description: String?,
)

data class AccountSummary(
    val account: Account,
    val balanceCents: Long,
)
