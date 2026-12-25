package br.com.minhasfinancas.data.db

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import br.com.minhasfinancas.domain.model.Account
import br.com.minhasfinancas.domain.model.AccountStatus
import br.com.minhasfinancas.domain.model.AccountType
import java.time.LocalDate

@Entity(
    tableName = "accounts",
    indices = [
        Index(value = ["status"], name = "index_accounts_status"),
        Index(value = ["name"], name = "index_accounts_name"),
    ],
)
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String,
    val institution: String?,
    val initialBalanceCents: Long,
    val initialBalanceEpochDay: Long,
    val colorArgb: Long,
    val iconKey: String,
    val description: String?,
    val status: String,
    val createdAt: Long,
    val archivedAt: Long?,
)

data class AccountWithBalanceRow(
    @Embedded val account: AccountEntity,
    val balanceCents: Long,
)

fun AccountEntity.toDomain(): Account = Account(
    id = id,
    name = name,
    type = AccountType.fromCode(type),
    institution = institution,
    initialBalanceCents = initialBalanceCents,
    initialBalanceDate = LocalDate.ofEpochDay(initialBalanceEpochDay),
    colorArgb = colorArgb,
    iconKey = iconKey,
    description = description,
    status = AccountStatus.fromCode(status),
    createdAt = createdAt,
    archivedAt = archivedAt,
)
