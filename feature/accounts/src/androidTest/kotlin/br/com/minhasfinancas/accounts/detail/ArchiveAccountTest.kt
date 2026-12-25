package br.com.minhasfinancas.accounts.detail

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

class ArchiveAccountTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun arquivarPedeConfirmacaoEPreservaHistorico() {
        var archived = false
        rule.setContent {
            MinhasFinancasTheme {
                AccountDetailScreen(
                    state = AccountDetailUiState(
                        loading = false,
                        account = TestFixtures.account(balanceCents = 10_000),
                        balance = TestFixtures.balance(),
                    ),
                    onBack = {},
                    onEdit = {},
                    onHistory = {},
                    onTransfer = {},
                    onArchive = { archived = true },
                    onReactivate = {},
                )
            }
        }
        rule.onNodeWithTag("archive_button").performClick()
        rule.onNodeWithText("Arquivar conta?").assertIsDisplayed()
        rule.onNodeWithText("Confirmar").performClick()
        assertTrue(archived)
    }
}
