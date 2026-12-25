package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.error.DomainError
import br.com.minhasfinancas.domain.error.toFailure
import br.com.minhasfinancas.domain.repository.AccountRepository
import javax.inject.Inject

class ReactivateAccount @Inject constructor(
    private val repository: AccountRepository,
) {
    suspend operator fun invoke(id: Long): Result<Unit> {
        repository.get(id) ?: return DomainError.NotFound.toFailure()
        return runCatchingStorage { repository.reactivate(id) }
    }
}
