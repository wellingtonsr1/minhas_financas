package br.com.minhasfinancas.accounts.accessibility

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import br.com.minhasfinancas.accounts.TestFixtures
import br.com.minhasfinancas.accounts.detail.AccountDetailScreen
import br.com.minhasfinancas.accounts.detail.AccountDetailUiState
import br.com.minhasfinancas.accounts.form.AccountFormScreen
import br.com.minhasfinancas.accounts.form.AccountFormUiState
import br.com.minhasfinancas.ui.theme.MinhasFinancasTheme
import org.junit.Rule
import org.junit.Test

class AccountsAccessibilityTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun botaoVoltarTemRotulo() {
        rule.setContent {
            MinhasFinancasTheme {
                AccountDetailScreen(
                    state = AccountDetailUiState(
                        loading = false,
                        account = TestFixtures.account(),
                        balance = TestFixtures.balance(),
                    ),
                    onBack = {},
                    onEdit = {},
                    onHistory = {},
                    onTransfer = {},
                    onArchive = {},
                    onReactivate = {},
                )
            }
        }
        rule.onNodeWithContentDescription("Voltar").assertIsDisplayed()
    }

    @Test
    fun camposDoFormularioTemRotulos() {
        rule.setContent {
            MinhasFinancasTheme {
                AccountFormScreen(
                    state = AccountFormUiState(loading = false),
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
        rule.onNodeWithText("Nome").assertIsDisplayed()
        rule.onNodeWithText("Saldo inicial").assertIsDisplayed()
        rule.onNodeWithText("Data de referência").assertIsDisplayed()
    }
}
