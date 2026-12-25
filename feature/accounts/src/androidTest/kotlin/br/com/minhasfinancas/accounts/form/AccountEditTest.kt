package br.com.minhasfinancas.accounts.form

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import br.com.minhasfinancas.ui.theme.MinhasFinancasTheme
import org.junit.Rule
import org.junit.Test

class AccountEditTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun formularioDeEdicaoMostraDados() {
        rule.setContent {
            MinhasFinancasTheme {
                AccountFormScreen(
                    state = AccountFormUiState(
                        editing = true,
                        loading = false,
                        name = "Carteira",
                        balanceText = "100,00",
                        dateText = "01/01/2026",
                    ),
                    onNameChange = {},
                    onInstitutionChange = {},
                    onBalanceChange = {},
                    onDateChange = {},
                    onDescriptionChange = {},
                    onTypeChange = {},
                    onColorChange = {},
                    onIconChange = {},
                    onSave = {},
                    onDone = {},
                    onBack = {},
                )
            }
        }
        rule.onNodeWithText("Editar conta").assertIsDisplayed()
        rule.onNodeWithText("Carteira").assertIsDisplayed()
        rule.onNodeWithTag("save_button").assertIsDisplayed()
    }
}
