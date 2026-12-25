package br.com.minhasfinancas.accounts.transfer

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import br.com.minhasfinancas.accounts.TestFixtures
import br.com.minhasfinancas.ui.theme.MinhasFinancasTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TransferTest {

    @get:Rule
    val rule = createComposeRule()

    private fun setContent(state: TransferUiState, onDone: () -> Unit = {}) {
        rule.setContent {
            MinhasFinancasTheme {
                TransferScreen(
                    state = state,
                    onFromChange = {},
                    onToChange = {},
                    onAmountChange = {},
                    onDateChange = {},
                    onDescriptionChange = {},
                    onSave = {},
                    onBack = {},
                    onDone = onDone,
                )
            }
        }
    }

    @Test
    fun valorInvalidoMostraErro() {
        setContent(
            TransferUiState(
                loading = false,
                accounts = listOf(
                    TestFixtures.summary(id = 1),
                    TestFixtures.summary(id = 2, name = "Banco"),
                ),
                invalidAmountError = true,
            ),
        )
        rule.onNodeWithText("Informe um valor maior que zero.").assertIsDisplayed()
    }

    @Test
    fun mesmoDestinoMostraErro() {
        setContent(
            TransferUiState(
                loading = false,
                accounts = listOf(TestFixtures.summary()),
                sameAccountError = true,
            ),
        )
        rule.onNodeWithText("Escolha contas diferentes.").assertIsDisplayed()
    }

    @Test
    fun transferenciaConcluidaPermiteSair() {
        var done = false
        setContent(
            TransferUiState(loading = false, accounts = listOf(TestFixtures.summary()), saved = true),
            onDone = { done = true },
        )
        rule.onNodeWithText("Transferência concluída").assertIsDisplayed()
        rule.onNodeWithTag("transfer_done_button").performClick()
        assertTrue(done)
    }
}
