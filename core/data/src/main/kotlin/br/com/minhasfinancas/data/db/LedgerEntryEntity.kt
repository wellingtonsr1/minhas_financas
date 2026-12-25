package br.com.minhasfinancas.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import br.com.minhasfinancas.domain.model.LedgerEntry
import br.com.minhasfinancas.domain.model.LedgerEntryKind
import java.time.LocalDate

@Entity(
    tableName = "ledger_entries",
    foreignKeys = [
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = TransferEntity::class,
            parentColumns = ["id"],
            childColumns = ["transferId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["accountId", "occurredOnEpochDay"], name = "index_ledger_account_date"),
        Index(value = ["transferId"], name = "index_ledger_transfer_id"),
        Index(value = ["transferId", "accountId"], unique = true, name = "index_ledger_transfer_account"),
    ],
)
data class LedgerEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountId: Long,
    val kind: String,
    val amountCents: Long,
    val occurredOnEpochDay: Long,
    val description: String?,
    val transferId: Long?,
    val createdAt: Long,
)

data class LedgerTotals(
    val incomeCents: Long,
    val expenseCents: Long,
    val transferInCents: Long,
    val transferOutCents: Long,
)

fun LedgerEntryEntity.toDomain(): LedgerEntry = LedgerEntry(
    id = id,
    accountId = accountId,
    kind = LedgerEntryKind.fromCode(kind),
    amountCents = amountCents,
    date = LocalDate.ofEpochDay(occurredOnEpochDay),
    description = description,
    transferId = transferId,
    createdAt = createdAt,
)
