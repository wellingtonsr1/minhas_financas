package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.model.LedgerEntry
import br.com.minhasfinancas.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTransactionDetail @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    operator fun invoke(id: Long): Flow<LedgerEntry?> =
        transactionRepository.observeTransactionById(id)
}
