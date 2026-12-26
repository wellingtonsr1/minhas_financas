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
    val categoryId: Long? = null,
    val settledDate: LocalDate? = null,
    val notes: String? = null,
    val status: TransactionStatus = TransactionStatus.SETTLED,
    val updatedAt: Long? = null,
    val cancelledAt: Long? = null,
)
