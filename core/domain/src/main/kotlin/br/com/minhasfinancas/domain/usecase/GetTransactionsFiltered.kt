package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.model.LedgerEntry
import br.com.minhasfinancas.domain.repository.TransactionFilter
import br.com.minhasfinancas.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTransactionsFiltered @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    operator fun invoke(filter: TransactionFilter): Flow<List<LedgerEntry>> =
        transactionRepository.observeTransactions(filter)
}
