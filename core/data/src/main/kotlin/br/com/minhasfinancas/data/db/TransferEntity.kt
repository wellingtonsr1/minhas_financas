package br.com.minhasfinancas.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import br.com.minhasfinancas.domain.model.TransactionStatus
import br.com.minhasfinancas.domain.model.Transfer
import java.time.LocalDate

@Entity(
    tableName = "transfers",
    foreignKeys = [
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["fromAccountId"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["toAccountId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["requestId"], unique = true, name = "index_transfers_request_id"),
        Index(value = ["fromAccountId"], name = "index_transfers_from_account_id"),
        Index(value = ["toAccountId"], name = "index_transfers_to_account_id"),
        Index(value = ["occurredOnEpochDay"], name = "index_transfers_date"),
    ],
)
data class TransferEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val requestId: String,
    val fromAccountId: Long,
    val toAccountId: Long,
    val amountCents: Long,
    val occurredOnEpochDay: Long,
    val description: String?,
    val createdAt: Long,
    val status: String = TransactionStatus.SETTLED.code,
    val notes: String? = null,
    val updatedAt: Long? = null,
    val cancelledAt: Long? = null,
)

fun TransferEntity.toDomain(): Transfer = Transfer(
    id = id,
    fromAccountId = fromAccountId,
    toAccountId = toAccountId,
    amountCents = amountCents,
    date = LocalDate.ofEpochDay(occurredOnEpochDay),
    description = description,
    requestId = requestId,
    createdAt = createdAt,
    status = TransactionStatus.fromCode(status),
    notes = notes,
    updatedAt = updatedAt,
    cancelledAt = cancelledAt,
)
