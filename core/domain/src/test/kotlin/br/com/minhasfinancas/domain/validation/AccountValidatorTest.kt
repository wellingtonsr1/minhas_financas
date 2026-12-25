package br.com.minhasfinancas.domain.validation

import br.com.minhasfinancas.domain.model.AccountDraft
import br.com.minhasfinancas.domain.model.AccountType
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountValidatorTest {

    private val today = LocalDate.of(2026, 12, 25)

    private fun draft(
        name: String = "Carteira",
        institution: String? = null,
        description: String? = null,
        date: LocalDate = today,
    ) = AccountDraft(
        name = name,
        type = AccountType.CASH,
        institution = institution,
        initialBalanceCents = 0,
        initialBalanceDate = date,
        colorArgb = 0xFF6750A4,
        iconKey = "wallet",
        description = description,
    )

    @Test
    fun `nome vazio e recusado`() {
        val errors = AccountValidator.validate(draft(name = "  "), today)
        assertTrue(errors.contains(ValidationError.NAME_REQUIRED))
    }

    @Test
    fun `nome acima de 80 e recusado`() {
        val errors = AccountValidator.validate(draft(name = "a".repeat(81)), today)
        assertTrue(errors.contains(ValidationError.NAME_TOO_LONG))
    }

    @Test
    fun `data futura e recusada`() {
        val errors = AccountValidator.validate(draft(date = today.plusDays(1)), today)
        assertTrue(errors.contains(ValidationError.INITIAL_DATE_FUTURE))
    }

    @Test
    fun `conta valida nao tem erro`() {
        assertEquals(emptyList<ValidationError>(), AccountValidator.validate(draft(), today))
    }
}
