package br.com.minhasfinancas.data.repository

import br.com.minhasfinancas.data.db.AccountDao
import br.com.minhasfinancas.data.db.AccountEntity
import br.com.minhasfinancas.data.db.toDomain
import br.com.minhasfinancas.domain.model.Account
import br.com.minhasfinancas.domain.model.AccountDraft
import br.com.minhasfinancas.domain.model.AccountStatus
import br.com.minhasfinancas.domain.model.AccountSummary
import br.com.minhasfinancas.domain.repository.AccountRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AccountRepositoryImpl @Inject constructor(
    private val dao: AccountDao,
) : AccountRepository {

    override fun observeSummaries(): Flow<List<AccountSummary>> =
        dao.observeSummaries().map { rows ->
            rows.map { AccountSummary(it.account.toDomain(), it.balanceCents) }
                .sortedBy { it.account.name.lowercase() }
        }

    override fun observeAccount(id: Long): Flow<Account?> =
        dao.observeById(id).map { it?.toDomain() }

    override suspend fun get(id: Long): Account? = dao.getById(id)?.toDomain()

    override suspend fun create(draft: AccountDraft): Long = dao.insert(
        AccountEntity(
            name = draft.name,
            type = draft.type.code,
            institution = draft.institution?.trim()?.ifEmpty { null },
            initialBalanceCents = draft.initialBalanceCents,
            initialBalanceEpochDay = draft.initialBalanceDate.toEpochDay(),
            colorArgb = draft.colorArgb,
            iconKey = draft.iconKey,
            description = draft.description?.trim()?.ifEmpty { null },
            status = AccountStatus.ACTIVE.code,
            createdAt = System.currentTimeMillis(),
            archivedAt = null,
        ),
    )

    override suspend fun update(id: Long, draft: AccountDraft) {
        val current = dao.getById(id) ?: return
        dao.update(
            current.copy(
                name = draft.name,
                type = draft.type.code,
                institution = draft.institution?.trim()?.ifEmpty { null },
                initialBalanceCents = draft.initialBalanceCents,
                initialBalanceEpochDay = draft.initialBalanceDate.toEpochDay(),
                colorArgb = draft.colorArgb,
                iconKey = draft.iconKey,
                description = draft.description?.trim()?.ifEmpty { null },
            ),
        )
    }

    override suspend fun archive(id: Long) {
        dao.archive(id, System.currentTimeMillis())
    }

    override suspend fun reactivate(id: Long) {
        dao.reactivate(id)
    }

    override suspend fun existsDuplicate(name: String, institution: String?, excludeId: Long?): Boolean =
        dao.countDuplicate(name, institution, excludeId) > 0
}
