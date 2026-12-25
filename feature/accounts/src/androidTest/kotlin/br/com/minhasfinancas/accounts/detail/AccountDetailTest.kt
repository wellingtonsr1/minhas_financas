package br.com.minhasfinancas.accounts.detail

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import br.com.minhasfinancas.accounts.TestFixtures
import br.com.minhasfinancas.domain.model.AccountStatus
import br.com.minhasfinancas.ui.theme.MinhasFinancasTheme
import org.junit.Rule
import org.junit.Test

class AccountDetailTest {

    @get:Rule
    val rule = createComposeRule()

    private fun setContent(status: AccountStatus) {
        rule.setContent {
            MinhasFinancasTheme {
                AccountDetailScreen(
                    state = AccountDetailUiState(
                        loading = false,
                        account = TestFixtures.account(status = status),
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
    }

    @Test
    fun mostraComposicaoDoSaldo() {
        setContent(AccountStatus.ACTIVE)
        rule.onNodeWithTag("detail_balance").assertIsDisplayed()
        rule.onNodeWithText("Entradas").assertIsDisplayed()
        rule.onNodeWithText("Saídas").assertIsDisplayed()
        rule.onNodeWithText("Transferências recebidas").assertIsDisplayed()
        rule.onNodeWithText("Transferências enviadas").assertIsDisplayed()
    }

    @Test
    fun contaArquivadaMostraReativar() {
        setContent(AccountStatus.ARCHIVED)
        rule.onNodeWithTag("reactivate_button").assertIsEnabled()
    }
}
