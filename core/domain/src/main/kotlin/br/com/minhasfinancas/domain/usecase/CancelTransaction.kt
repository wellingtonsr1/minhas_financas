package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.model.TransactionStatus
import br.com.minhasfinancas.domain.repository.TransactionRepository
import javax.inject.Inject

class CancelTransaction @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    suspend operator fun invoke(id: Long): Result<Unit> = runCatching {
        val existing = transactionRepository.getTransactionById(id)
            ?: throw IllegalArgumentException("Lançamento não encontrado.")
        require(!existing.kind.isTransfer) { "Use o cancelamento de transferências." }
        require(existing.status != TransactionStatus.CANCELLED) { "Lançamento já está cancelado." }
        transactionRepository.cancelTransaction(id)
    }
}
