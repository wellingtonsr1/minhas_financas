package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.error.DomainError
import br.com.minhasfinancas.domain.error.toFailure
import br.com.minhasfinancas.domain.model.AccountDraft
import br.com.minhasfinancas.domain.repository.AccountRepository
import br.com.minhasfinancas.domain.validation.AccountValidator
import javax.inject.Inject

class CreateAccount @Inject constructor(
    private val repository: AccountRepository,
) {
    suspend operator fun invoke(draft: AccountDraft): Result<Long> {
        val errors = AccountValidator.validate(draft)
        if (errors.isNotEmpty()) return DomainError.Validation(errors).toFailure()
        return runCatchingStorage { repository.create(draft.copy(name = draft.name.trim())) }
    }
}

internal inline fun <T> runCatchingStorage(block: () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (error: Exception) {
        DomainError.Storage(error).toFailure()
    }
