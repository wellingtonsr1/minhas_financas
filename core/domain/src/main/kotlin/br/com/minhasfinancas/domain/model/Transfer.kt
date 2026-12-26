package br.com.minhasfinancas.domain.model

import java.time.LocalDate

data class Transfer(
    val id: Long,
    val fromAccountId: Long,
    val toAccountId: Long,
    val amountCents: Long,
    val date: LocalDate,
    val description: String?,
    val requestId: String,
    val createdAt: Long,
    val status: TransactionStatus = TransactionStatus.SETTLED,
    val notes: String? = null,
    val updatedAt: Long? = null,
    val cancelledAt: Long? = null,
)

data class TransferRequest(
    val fromAccountId: Long,
    val toAccountId: Long,
    val amountCents: Long,
    val date: LocalDate,
    val description: String?,
    val requestId: String,
)
