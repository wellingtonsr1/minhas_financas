package br.com.minhasfinancas.data.repository

import br.com.minhasfinancas.data.db.AccountDao
import br.com.minhasfinancas.data.db.LedgerEntryDao
import br.com.minhasfinancas.data.db.toDomain
import br.com.minhasfinancas.domain.model.AccountBalance
import br.com.minhasfinancas.domain.model.LedgerEntry
import br.com.minhasfinancas.domain.model.LedgerEntryKind
import br.com.minhasfinancas.domain.repository.LedgerRepository
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class LedgerRepositoryImpl @Inject constructor(
    private val accountDao: AccountDao,
    private val dao: LedgerEntryDao,
) : LedgerRepository {

    override fun observeEntries(
        accountId: Long,
        from: LocalDate?,
        to: LocalDate?,
        kind: LedgerEntryKind?,
    ): Flow<List<LedgerEntry>> = dao.observeEntries(
        accountId = accountId,
        fromDay = from?.toEpochDay(),
        toDay = to?.toEpochDay(),
        kind = kind?.code,
    ).map { entries -> entries.map { it.toDomain() } }

    override fun observeBalance(accountId: Long): Flow<AccountBalance?> =
        combine(
            accountDao.observeById(accountId),
            dao.observeTotals(accountId),
        ) { account, totals ->
            account ?: return@combine null
            AccountBalance(
                initialCents = account.initialBalanceCents,
                entriesCents = totals.incomeCents,
                exitsCents = totals.expenseCents,
                transfersInCents = totals.transferInCents,
                transfersOutCents = totals.transferOutCents,
            )
        }
}
