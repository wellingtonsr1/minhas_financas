package br.com.minhasfinancas.accounts.form

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import br.com.minhasfinancas.ui.theme.MinhasFinancasTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AccountFormTest {

    @get:Rule
    val rule = createComposeRule()

    private fun setContent(state: AccountFormUiState, onSave: () -> Unit = {}) {
        rule.setContent {
            MinhasFinancasTheme {
                AccountFormScreen(
                    state = state,
                    onNameChange = {},
                    onInstitutionChange = {},
                    onBalanceChange = {},
                    onDateChange = {},
                    onDescriptionChange = {},
                    onTypeChange = {},
                    onColorChange = {},
                    onIconChange = {},
                    onSave = onSave,
                    onDone = {},
                    onBack = {},
                )
            }
        }
    }

    @Test
    fun salvarChamaGravacao() {
        var saved = false
        setContent(AccountFormUiState(loading = false), onSave = { saved = true })
        rule.onNodeWithTag("save_button").performClick()
        assertTrue(saved)
    }

    @Test
    fun erroDeNomeAparece() {
        setContent(
            AccountFormUiState(
                loading = false,
                name = "",
                errors = setOf(FormField.NAME),
            ),
        )
        rule.onNodeWithText("Campo obrigatório").assertIsDisplayed()
    }

    @Test
    fun avisoDeDuplicidadeAparece() {
        setContent(AccountFormUiState(loading = false, duplicateWarning = true))
        rule.onNodeWithTag("duplicate_warning").assertIsDisplayed()
    }
}
