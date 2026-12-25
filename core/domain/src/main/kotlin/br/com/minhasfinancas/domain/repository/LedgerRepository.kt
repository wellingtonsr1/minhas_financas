package br.com.minhasfinancas.domain.repository

import br.com.minhasfinancas.domain.model.AccountBalance
import br.com.minhasfinancas.domain.model.LedgerEntry
import br.com.minhasfinancas.domain.model.LedgerEntryKind
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface LedgerRepository {
    fun observeEntries(
        accountId: Long,
        from: LocalDate? = null,
        to: LocalDate? = null,
        kind: LedgerEntryKind? = null,
    ): Flow<List<LedgerEntry>>

    fun observeBalance(accountId: Long): Flow<AccountBalance?>
}
