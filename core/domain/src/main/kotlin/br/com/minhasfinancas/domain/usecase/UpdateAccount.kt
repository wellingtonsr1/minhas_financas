package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.error.DomainError
import br.com.minhasfinancas.domain.error.toFailure
import br.com.minhasfinancas.domain.model.AccountDraft
import br.com.minhasfinancas.domain.model.AccountStatus
import br.com.minhasfinancas.domain.repository.AccountRepository
import br.com.minhasfinancas.domain.validation.AccountValidator
import br.com.minhasfinancas.domain.validation.ValidationError
import javax.inject.Inject

class UpdateAccount @Inject constructor(
    private val repository: AccountRepository,
) {
    suspend operator fun invoke(id: Long, draft: AccountDraft): Result<Unit> {
        val account = repository.get(id) ?: return DomainError.NotFound.toFailure()
        if (account.status == AccountStatus.ARCHIVED) {
            return DomainError.Validation(listOf(ValidationError.ACCOUNT_ARCHIVED)).toFailure()
        }
        val errors = AccountValidator.validate(draft)
        if (errors.isNotEmpty()) return DomainError.Validation(errors).toFailure()
        return runCatchingStorage { repository.update(id, draft.copy(name = draft.name.trim())) }
    }
}
