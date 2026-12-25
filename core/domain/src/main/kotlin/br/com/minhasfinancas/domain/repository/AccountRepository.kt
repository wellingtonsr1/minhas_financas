package br.com.minhasfinancas.domain.repository

import br.com.minhasfinancas.domain.model.Account
import br.com.minhasfinancas.domain.model.AccountDraft
import br.com.minhasfinancas.domain.model.AccountSummary
import kotlinx.coroutines.flow.Flow

interface AccountRepository {
    fun observeSummaries(): Flow<List<AccountSummary>>
    fun observeAccount(id: Long): Flow<Account?>
    suspend fun get(id: Long): Account?
    suspend fun create(draft: AccountDraft): Long
    suspend fun update(id: Long, draft: AccountDraft)
    suspend fun archive(id: Long)
    suspend fun reactivate(id: Long)
    suspend fun existsDuplicate(name: String, institution: String?, excludeId: Long?): Boolean
}
