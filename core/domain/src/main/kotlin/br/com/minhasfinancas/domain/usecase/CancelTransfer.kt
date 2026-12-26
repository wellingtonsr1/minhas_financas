package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.repository.TransactionRepository
import javax.inject.Inject

class CancelTransfer @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    suspend operator fun invoke(transferId: Long): Result<Unit> = runCatching {
        transactionRepository.cancelTransfer(transferId)
    }
}
