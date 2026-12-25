package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.error.DomainError
import br.com.minhasfinancas.domain.error.toFailure
import br.com.minhasfinancas.domain.model.AccountStatus
import br.com.minhasfinancas.domain.model.TransferRequest
import br.com.minhasfinancas.domain.repository.AccountRepository
import br.com.minhasfinancas.domain.repository.TransferRepository
import br.com.minhasfinancas.domain.validation.ValidationError
import javax.inject.Inject

class CreateTransfer @Inject constructor(
    private val accountRepository: AccountRepository,
    private val transferRepository: TransferRepository,
) {
    suspend operator fun invoke(request: TransferRequest): Result<Long> {
        if (request.fromAccountId == request.toAccountId) {
            return DomainError.Validation(listOf(ValidationError.SAME_ACCOUNT)).toFailure()
        }
        if (request.amountCents <= 0) {
            return DomainError.Validation(listOf(ValidationError.INVALID_AMOUNT)).toFailure()
        }
        val from = accountRepository.get(request.fromAccountId)
            ?: return DomainError.Validation(listOf(ValidationError.ACCOUNT_NOT_FOUND)).toFailure()
        val to = accountRepository.get(request.toAccountId)
            ?: return DomainError.Validation(listOf(ValidationError.ACCOUNT_NOT_FOUND)).toFailure()
        if (from.status == AccountStatus.ARCHIVED || to.status == AccountStatus.ARCHIVED) {
            return DomainError.Validation(listOf(ValidationError.ARCHIVED_ACCOUNT)).toFailure()
        }
        return runCatchingStorage { transferRepository.create(request) }
    }
}
