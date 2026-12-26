package br.com.minhasfinancas.data.repository

import br.com.minhasfinancas.data.db.LedgerEntryEntity
import br.com.minhasfinancas.data.db.TransactionDao
import br.com.minhasfinancas.data.db.toDomain
import br.com.minhasfinancas.domain.model.LedgerEntry
import br.com.minhasfinancas.domain.model.LedgerEntryKind
import br.com.minhasfinancas.domain.model.Transfer
import br.com.minhasfinancas.domain.repository.TransactionDraft
import br.com.minhasfinancas.domain.repository.TransactionFilter
import br.com.minhasfinancas.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

class TransactionRepositoryImpl @Inject constructor(
    private val dao: TransactionDao,
) : TransactionRepository {

    override fun observeTransactions(filter: TransactionFilter): Flow<List<LedgerEntry>> =
        dao.observeFiltered(
            kind = filter.kind?.code,
            accountId = filter.accountId,
            categoryId = filter.categoryId,
            startEpochDay = filter.startDate?.toEpochDay(),
            endEpochDay = filter.endDate?.toEpochDay(),
            includeCancelled = filter.includeCancelled,
            query = filter.query.trim(),
            sortOrder = filter.sortOrder.name,
        ).map { list -> list.map { it.toDomain() } }

    override fun observeTransactionById(id: Long): Flow<LedgerEntry?> =
        dao.observeById(id).map { it?.toDomain() }

    override suspend fun getTransactionById(id: Long): LedgerEntry? =
        dao.getById(id)?.toDomain()

    override suspend fun createTransaction(draft: TransactionDraft): Long {
        val now = System.currentTimeMillis()
        val signedAmount = signedAmount(draft.kind, draft.amountCents)
        return dao.insertEntry(
            LedgerEntryEntity(
                accountId = draft.accountId,
                kind = draft.kind.code,
                amountCents = signedAmount,
                occurredOnEpochDay = draft.date.toEpochDay(),
                description = draft.description,
                transferId = null,
                createdAt = now,
                categoryId = draft.categoryId,
                settledOnEpochDay = draft.settledDate?.toEpochDay(),
                notes = draft.notes,
                status = draft.status.code,
                updatedAt = now,
            ),
        )
    }

    override suspend fun updateTransaction(id: Long, draft: TransactionDraft) {
        val now = System.currentTimeMillis()
        val signedAmount = signedAmount(draft.kind, draft.amountCents)
        dao.updateEntry(
            id = id,
            accountId = draft.accountId,
            kind = draft.kind.code,
            amountCents = signedAmount,
            occurredOnEpochDay = draft.date.toEpochDay(),
            description = draft.description,
            categoryId = draft.categoryId,
            settledOnEpochDay = draft.settledDate?.toEpochDay(),
            notes = draft.notes,
            status = draft.status.code,
            updatedAt = now,
        )
    }

    override suspend fun cancelTransaction(id: Long) {
        dao.cancelEntry(id = id, cancelledAt = System.currentTimeMillis())
    }

    override suspend fun settleTransaction(id: Long, settledDate: LocalDate) {
        val now = System.currentTimeMillis()
        dao.settleEntry(
            id = id,
            settledOnEpochDay = settledDate.toEpochDay(),
            updatedAt = now,
        )
    }

    override fun observeTransferById(transferId: Long): Flow<Transfer?> =
        dao.observeTransferById(transferId).map { it?.toDomain() }

    override suspend fun updateTransfer(
        transferId: Long,
        fromAccountId: Long,
        toAccountId: Long,
        amountCents: Long,
        date: LocalDate,
        description: String?,
        notes: String?,
    ) {
        dao.updateTransferAtomically(
            transferId = transferId,
            fromAccountId = fromAccountId,
            toAccountId = toAccountId,
            amountCents = amountCents,
            occurredOnEpochDay = date.toEpochDay(),
            description = description,
            notes = notes,
            now = System.currentTimeMillis(),
        )
    }

    override suspend fun cancelTransfer(transferId: Long) {
        dao.cancelTransferAtomically(transferId = transferId, now = System.currentTimeMillis())
    }

    private fun signedAmount(kind: LedgerEntryKind, positiveCents: Long): Long =
        when (kind) {
            LedgerEntryKind.INCOME -> positiveCents
            LedgerEntryKind.EXPENSE -> -positiveCents
            else -> error("Tipo inválido para transação: $kind")
        }
}
