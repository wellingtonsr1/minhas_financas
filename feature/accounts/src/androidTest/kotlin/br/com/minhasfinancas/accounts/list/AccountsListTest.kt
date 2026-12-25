package br.com.minhasfinancas.accounts.list

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import br.com.minhasfinancas.accounts.TestFixtures
import br.com.minhasfinancas.ui.theme.MinhasFinancasTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AccountsListTest {

    @get:Rule
    val rule = createComposeRule()

    private fun setContent(state: AccountsListUiState, onOpen: (Long) -> Unit = {}) {
        rule.setContent {
            MinhasFinancasTheme {
                AccountsListScreen(
                    state = state,
                    onCreate = {},
                    onOpen = onOpen,
                    onQueryChange = {},
                    onStatusFilter = {},
                    onTypeFilter = {},
                    onSort = {},
                )
            }
        }
    }

    @Test
    fun mostraTotalEDuasContas() {
        setContent(
            AccountsListUiState(
                loading = false,
                accounts = listOf(
                    TestFixtures.summary(id = 1, name = "Carteira", balanceCents = 10_000),
                    TestFixtures.summary(id = 2, name = "Banco", balanceCents = 5_000),
                ),
                totalCents = 15_000,
            ),
        )
        rule.onNodeWithText("R$ 150,00").assertIsDisplayed()
        rule.onNodeWithText("Carteira").assertIsDisplayed()
        rule.onNodeWithText("Banco").assertIsDisplayed()
    }

    @Test
    fun cliqueNaContaAbreDetalhe() {
        var opened: Long? = null
        setContent(
            AccountsListUiState(
                loading = false,
                accounts = listOf(TestFixtures.summary(id = 7, name = "Carteira")),
                totalCents = 10_000,
            ),
            onOpen = { opened = it },
        )
        rule.onNodeWithTag("account_card_7").performClick()
        assertEquals(7L, opened)
    }

    @Test
    fun listaVaziaMostraEstadoVazio() {
        setContent(AccountsListUiState(loading = false, accounts = emptyList()))
        rule.onNodeWithText("Nenhuma conta").assertIsDisplayed()
    }
}
