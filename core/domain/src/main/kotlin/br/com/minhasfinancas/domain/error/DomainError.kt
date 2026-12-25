package br.com.minhasfinancas.domain.error

import br.com.minhasfinancas.domain.validation.ValidationError

sealed interface DomainError {
    data object NotFound : DomainError
    data class Storage(val cause: Throwable? = null) : DomainError
    data object Unknown : DomainError
    data class Validation(val errors: List<ValidationError>) : DomainError
}

class DomainFailure(val error: DomainError) : Exception()

fun <T> DomainError.toFailure(): Result<T> = Result.failure(DomainFailure(this))
