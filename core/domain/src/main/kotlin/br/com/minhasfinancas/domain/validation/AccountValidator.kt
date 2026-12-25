package br.com.minhasfinancas.domain.validation

import br.com.minhasfinancas.domain.model.AccountDraft
import java.time.LocalDate

object AccountValidator {

    const val NAME_MAX = 80
    const val INSTITUTION_MAX = 80
    const val DESCRIPTION_MAX = 500

    fun validate(draft: AccountDraft, today: LocalDate = LocalDate.now()): List<ValidationError> {
        val errors = mutableListOf<ValidationError>()
        val name = draft.name.trim()
        if (name.isEmpty()) errors += ValidationError.NAME_REQUIRED
        if (name.length > NAME_MAX) errors += ValidationError.NAME_TOO_LONG
        if ((draft.institution?.trim()?.length ?: 0) > INSTITUTION_MAX) {
            errors += ValidationError.INSTITUTION_TOO_LONG
        }
        if ((draft.description?.length ?: 0) > DESCRIPTION_MAX) {
            errors += ValidationError.DESCRIPTION_TOO_LONG
        }
        if (draft.initialBalanceDate.isAfter(today)) {
            errors += ValidationError.INITIAL_DATE_FUTURE
        }
        return errors
    }
}
