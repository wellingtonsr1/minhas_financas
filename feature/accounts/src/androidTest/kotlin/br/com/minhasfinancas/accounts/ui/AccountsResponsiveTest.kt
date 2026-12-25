package br.com.minhasfinancas.accounts.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import br.com.minhasfinancas.accounts.TestFixtures
import br.com.minhasfinancas.accounts.list.AccountsListScreen
import br.com.minhasfinancas.accounts.list.AccountsListUiState
import br.com.minhasfinancas.ui.theme.MinhasFinancasTheme
import org.junit.Rule
import org.junit.Test

class AccountsResponsiveTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun listaFuncionaEmTelaEstreitaNoTemaEscuro() {
        rule.setContent {
            MinhasFinancasTheme(darkTheme = true) {
                Box(modifier = Modifier.width(320.dp).fillMaxHeight()) {
                    AccountsListScreen(
                        state = AccountsListUiState(
                            loading = false,
                            accounts = listOf(TestFixtures.summary()),
                            totalCents = 10_000,
                        ),
                        onCreate = {},
                        onOpen = {},
                        onQueryChange = {},
                        onStatusFilter = {},
                        onTypeFilter = {},
                        onSort = {},
                    )
                }
            }
        }
        rule.onNodeWithTag("total_balance").assertIsDisplayed()
        rule.onNodeWithText("Contas").assertIsDisplayed()
    }
}
