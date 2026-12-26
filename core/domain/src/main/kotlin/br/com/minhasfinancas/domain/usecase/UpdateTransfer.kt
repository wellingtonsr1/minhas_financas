package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.repository.AccountRepository
import br.com.minhasfinancas.domain.repository.TransactionRepository
import java.time.LocalDate
import javax.inject.Inject

class UpdateTransfer @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val accountRepository: AccountRepository,
) {
    suspend operator fun invoke(
        transferId: Long,
        fromAccountId: Long,
        toAccountId: Long,
        amountCents: Long,
        date: LocalDate,
        description: String?,
        notes: String?,
    ): Result<Unit> = runCatching {
        require(fromAccountId != toAccountId) { "A conta de origem e destino não podem ser iguais." }
        require(amountCents > 0) { "O valor deve ser maior que zero." }
        require((description?.trim()?.length ?: 0) <= 120) { "A descrição deve ter no máximo 120 caracteres." }
        require((notes?.trim()?.length ?: 0) <= 500) { "As observações devem ter no máximo 500 caracteres." }

        accountRepository.get(fromAccountId) ?: throw IllegalArgumentException("Conta de origem não encontrada.")
        accountRepository.get(toAccountId) ?: throw IllegalArgumentException("Conta de destino não encontrada.")

        transactionRepository.updateTransfer(
            transferId = transferId,
            fromAccountId = fromAccountId,
            toAccountId = toAccountId,
            amountCents = amountCents,
            date = date,
            description = description?.trim()?.takeIf { it.isNotEmpty() },
            notes = notes?.trim()?.takeIf { it.isNotEmpty() },
        )
    }
}
