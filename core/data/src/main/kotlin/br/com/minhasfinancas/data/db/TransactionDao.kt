package br.com.minhasfinancas.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Query(
        """
        SELECT * FROM ledger_entries
        WHERE (:kind IS NULL OR kind = :kind)
          AND (:accountId IS NULL OR accountId = :accountId)
          AND (:categoryId IS NULL OR categoryId = :categoryId)
          AND (:startEpochDay IS NULL OR occurredOnEpochDay >= :startEpochDay)
          AND (:endEpochDay IS NULL OR occurredOnEpochDay <= :endEpochDay)
          AND (:includeCancelled = 1 OR status != 'CANCELLED')
          AND (:query = '' OR LOWER(COALESCE(description, '')) LIKE '%' || LOWER(:query) || '%'
               OR LOWER(COALESCE(notes, '')) LIKE '%' || LOWER(:query) || '%')
        ORDER BY
          CASE WHEN :sortOrder = 'DATE_ASC' THEN occurredOnEpochDay END ASC,
          CASE WHEN :sortOrder = 'AMOUNT_DESC' THEN ABS(amountCents) END DESC,
          occurredOnEpochDay DESC,
          id DESC
        """,
    )
    fun observeFiltered(
        kind: String?,
        accountId: Long?,
        categoryId: Long?,
        startEpochDay: Long?,
        endEpochDay: Long?,
        includeCancelled: Boolean,
        query: String,
        sortOrder: String,
    ): Flow<List<LedgerEntryEntity>>

    @Query("SELECT * FROM ledger_entries WHERE id = :id")
    fun observeById(id: Long): Flow<LedgerEntryEntity?>

    @Query("SELECT * FROM ledger_entries WHERE id = :id")
    suspend fun getById(id: Long): LedgerEntryEntity?

    @Insert
    suspend fun insertEntry(entry: LedgerEntryEntity): Long

    @Query(
        """
        UPDATE ledger_entries
        SET accountId = :accountId,
            kind = :kind,
            amountCents = :amountCents,
            occurredOnEpochDay = :occurredOnEpochDay,
            description = :description,
            categoryId = :categoryId,
            settledOnEpochDay = :settledOnEpochDay,
            notes = :notes,
            status = :status,
            updatedAt = :updatedAt
        WHERE id = :id
        """,
    )
    suspend fun updateEntry(
        id: Long,
        accountId: Long,
        kind: String,
        amountCents: Long,
        occurredOnEpochDay: Long,
        description: String?,
        categoryId: Long?,
        settledOnEpochDay: Long?,
        notes: String?,
        status: String,
        updatedAt: Long,
    )

    @Query("UPDATE ledger_entries SET status = 'CANCELLED', cancelledAt = :cancelledAt, updatedAt = :cancelledAt WHERE id = :id")
    suspend fun cancelEntry(id: Long, cancelledAt: Long)

    @Query("UPDATE ledger_entries SET status = 'SETTLED', settledOnEpochDay = :settledOnEpochDay, updatedAt = :updatedAt WHERE id = :id AND status = 'PENDING'")
    suspend fun settleEntry(id: Long, settledOnEpochDay: Long, updatedAt: Long)

    @Query("SELECT * FROM transfers WHERE id = :transferId")
    fun observeTransferById(transferId: Long): Flow<TransferEntity?>

    @Query("SELECT * FROM transfers WHERE id = :transferId")
    suspend fun getTransferById(transferId: Long): TransferEntity?

    @Query(
        """
        UPDATE transfers
        SET fromAccountId = :fromAccountId,
            toAccountId = :toAccountId,
            amountCents = :amountCents,
            occurredOnEpochDay = :occurredOnEpochDay,
            description = :description,
            notes = :notes,
            updatedAt = :updatedAt
        WHERE id = :transferId
        """,
    )
    suspend fun updateTransferRow(
        transferId: Long,
        fromAccountId: Long,
        toAccountId: Long,
        amountCents: Long,
        occurredOnEpochDay: Long,
        description: String?,
        notes: String?,
        updatedAt: Long,
    )

    @Query("DELETE FROM ledger_entries WHERE transferId = :transferId")
    suspend fun deleteTransferEntries(transferId: Long)

    @Query("UPDATE transfers SET status = 'CANCELLED', cancelledAt = :cancelledAt, updatedAt = :cancelledAt WHERE id = :transferId")
    suspend fun cancelTransferRow(transferId: Long, cancelledAt: Long)

    @Query("UPDATE ledger_entries SET status = 'CANCELLED', cancelledAt = :cancelledAt, updatedAt = :cancelledAt WHERE transferId = :transferId")
    suspend fun cancelTransferEntries(transferId: Long, cancelledAt: Long)

    @Transaction
    suspend fun updateTransferAtomically(
        transferId: Long,
        fromAccountId: Long,
        toAccountId: Long,
        amountCents: Long,
        occurredOnEpochDay: Long,
        description: String?,
        notes: String?,
        now: Long,
    ) {
        updateTransferRow(
            transferId = transferId,
            fromAccountId = fromAccountId,
            toAccountId = toAccountId,
            amountCents = amountCents,
            occurredOnEpochDay = occurredOnEpochDay,
            description = description,
            notes = notes,
            updatedAt = now,
        )
        deleteTransferEntries(transferId)
        insertEntry(
            LedgerEntryEntity(
                accountId = fromAccountId,
                kind = "TRANSFER_OUT",
                amountCents = -amountCents,
                occurredOnEpochDay = occurredOnEpochDay,
                description = description,
                transferId = transferId,
                createdAt = now,
                updatedAt = now,
            ),
        )
        insertEntry(
            LedgerEntryEntity(
                accountId = toAccountId,
                kind = "TRANSFER_IN",
                amountCents = amountCents,
                occurredOnEpochDay = occurredOnEpochDay,
                description = description,
                transferId = transferId,
                createdAt = now,
                updatedAt = now,
            ),
        )
    }

    @Transaction
    suspend fun cancelTransferAtomically(transferId: Long, now: Long) {
        cancelTransferRow(transferId, now)
        cancelTransferEntries(transferId, now)
    }
}
