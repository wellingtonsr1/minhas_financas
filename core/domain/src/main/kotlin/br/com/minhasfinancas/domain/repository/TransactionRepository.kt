package br.com.minhasfinancas.domain.repository

import br.com.minhasfinancas.domain.model.LedgerEntry
import br.com.minhasfinancas.domain.model.LedgerEntryKind
import br.com.minhasfinancas.domain.model.TransactionStatus
import br.com.minhasfinancas.domain.model.Transfer
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

enum class TransactionSortOrder {
    DATE_DESC,
    DATE_ASC,
    AMOUNT_DESC,
}

data class TransactionFilter(
    val kind: LedgerEntryKind? = null,
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    val accountId: Long? = null,
    val categoryId: Long? = null,
    val query: String = "",
    val includeCancelled: Boolean = false,
    val sortOrder: TransactionSortOrder = TransactionSortOrder.DATE_DESC,
)

data class TransactionDraft(
    val kind: LedgerEntryKind,
    val description: String,
    val amountCents: Long,
    val accountId: Long,
    val categoryId: Long,
    val date: LocalDate,
    val settledDate: LocalDate? = null,
    val notes: String? = null,
    val status: TransactionStatus = TransactionStatus.SETTLED,
)

interface TransactionRepository {
    fun observeTransactions(filter: TransactionFilter): Flow<List<LedgerEntry>>
    fun observeTransactionById(id: Long): Flow<LedgerEntry?>
    suspend fun getTransactionById(id: Long): LedgerEntry?
    suspend fun createTransaction(draft: TransactionDraft): Long
    suspend fun updateTransaction(id: Long, draft: TransactionDraft)
    suspend fun cancelTransaction(id: Long)
    suspend fun settleTransaction(id: Long, settledDate: LocalDate)

    fun observeTransferById(transferId: Long): Flow<Transfer?>
    suspend fun updateTransfer(
        transferId: Long,
        fromAccountId: Long,
        toAccountId: Long,
        amountCents: Long,
        date: LocalDate,
        description: String?,
        notes: String?,
    )
    suspend fun cancelTransfer(transferId: Long)
}
