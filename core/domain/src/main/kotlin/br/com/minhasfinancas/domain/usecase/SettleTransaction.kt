package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.model.TransactionStatus
import br.com.minhasfinancas.domain.repository.TransactionRepository
import java.time.LocalDate
import javax.inject.Inject

class SettleTransaction @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    suspend operator fun invoke(id: Long, settledDate: LocalDate = LocalDate.now()): Result<Unit> = runCatching {
        val entry = transactionRepository.getTransactionById(id)
            ?: throw IllegalArgumentException("Lançamento não encontrado.")
        require(entry.status == TransactionStatus.PENDING) {
            "Somente lançamentos previstos podem ser efetivados."
        }
        transactionRepository.settleTransaction(id, settledDate)
    }
}
