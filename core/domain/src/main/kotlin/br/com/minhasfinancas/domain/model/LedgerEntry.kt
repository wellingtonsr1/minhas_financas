package br.com.minhasfinancas.domain.model

import java.time.LocalDate

/**
 * Lançamento único. O valor tem sinal: entrada positiva, saída negativa.
 * A tabela é compartilhada com as próximas SPECs.
 */
data class LedgerEntry(
    val id: Long,
    val accountId: Long,
    val kind: LedgerEntryKind,
    val amountCents: Long,
    val date: LocalDate,
    val description: String?,
    val transferId: Long?,
    val createdAt: Long,
)
