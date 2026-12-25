package br.com.minhasfinancas.data.repository

import android.database.sqlite.SQLiteConstraintException
import androidx.room.withTransaction
import br.com.minhasfinancas.data.db.AppDatabase
import br.com.minhasfinancas.data.db.LedgerEntryDao
import br.com.minhasfinancas.data.db.LedgerEntryEntity
import br.com.minhasfinancas.data.db.TransferDao
import br.com.minhasfinancas.data.db.TransferEntity
import br.com.minhasfinancas.data.db.toDomain
import br.com.minhasfinancas.domain.model.LedgerEntryKind
import br.com.minhasfinancas.domain.model.Transfer
import br.com.minhasfinancas.domain.model.TransferRequest
import br.com.minhasfinancas.domain.repository.TransferRepository
import javax.inject.Inject

class TransferRepositoryImpl @Inject constructor(
    private val database: AppDatabase,
    private val transferDao: TransferDao,
    private val ledgerDao: LedgerEntryDao,
) : TransferRepository {

    override suspend fun get(id: Long): Transfer? = transferDao.getById(id)?.toDomain()

    override suspend fun create(request: TransferRequest): Long {
        transferDao.getByRequestId(request.requestId)?.let { return it.id }

        return try {
            database.withTransaction {
                val now = System.currentTimeMillis()
                val transferId = transferDao.insert(
                    TransferEntity(
                        requestId = request.requestId,
                        fromAccountId = request.fromAccountId,
                        toAccountId = request.toAccountId,
                        amountCents = request.amountCents,
                        occurredOnEpochDay = request.date.toEpochDay(),
                        description = request.description?.trim()?.ifEmpty { null },
                        createdAt = now,
                    ),
                )
                ledgerDao.insert(
                    LedgerEntryEntity(
                        accountId = request.fromAccountId,
                        kind = LedgerEntryKind.TRANSFER_OUT.code,
                        amountCents = -request.amountCents,
                        occurredOnEpochDay = request.date.toEpochDay(),
                        description = request.description?.trim()?.ifEmpty { null },
                        transferId = transferId,
                        createdAt = now,
                    ),
                )
                ledgerDao.insert(
                    LedgerEntryEntity(
                        accountId = request.toAccountId,
                        kind = LedgerEntryKind.TRANSFER_IN.code,
                        amountCents = request.amountCents,
                        occurredOnEpochDay = request.date.toEpochDay(),
                        description = request.description?.trim()?.ifEmpty { null },
                        transferId = transferId,
                        createdAt = now,
                    ),
                )
                transferId
            }
        } catch (error: SQLiteConstraintException) {
            transferDao.getByRequestId(request.requestId)?.id ?: throw error
        }
    }
}
