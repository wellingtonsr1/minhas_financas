package br.com.minhasfinancas.domain.validation

enum class ValidationError {
    NAME_REQUIRED,
    NAME_TOO_LONG,
    INSTITUTION_TOO_LONG,
    DESCRIPTION_TOO_LONG,
    INITIAL_DATE_FUTURE,
    SAME_ACCOUNT,
    INVALID_AMOUNT,
    ARCHIVED_ACCOUNT,
    ACCOUNT_NOT_FOUND,
    ACCOUNT_ARCHIVED,
}
