package br.com.minhasfinancas.accounts.list

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.onNodeWithTag
import br.com.minhasfinancas.accounts.TestFixtures
import br.com.minhasfinancas.ui.theme.MinhasFinancasTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AccountsFilterTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun filtroDeArquivadasChamaCallbacks() {
        var selected: StatusFilter? = null
        rule.setContent {
            MinhasFinancasTheme {
                AccountsListScreen(
                    state = AccountsListUiState(
                        loading = false,
                        accounts = listOf(TestFixtures.summary()),
                    ),
                    onCreate = {},
                    onOpen = {},
                    onQueryChange = {},
                    onStatusFilter = { selected = it },
                    onTypeFilter = {},
                    onSort = {},
                )
            }
        }
        rule.onNodeWithText("Arquivadas").performClick()
        assertEquals(StatusFilter.ARCHIVED, selected)
    }

    @Test
    fun pesquisaEnviaTexto() {
        var query = ""
        rule.setContent {
            MinhasFinancasTheme {
                AccountsListScreen(
                    state = AccountsListUiState(loading = false),
                    onCreate = {},
                    onOpen = {},
                    onQueryChange = { query = it },
                    onStatusFilter = {},
                    onTypeFilter = {},
                    onSort = {},
                )
            }
        }
        rule.onNodeWithTag("search_field").performTextInput("nu")
        assertEquals("nu", query)
    }

    @Test
    fun ordenacaoPorMaiorSaldo() {
        var sort: SortOption? = null
        rule.setContent {
            MinhasFinancasTheme {
                AccountsListScreen(
                    state = AccountsListUiState(
                        loading = false,
                        accounts = listOf(TestFixtures.summary()),
                    ),
                    onCreate = {},
                    onOpen = {},
                    onQueryChange = {},
                    onStatusFilter = {},
                    onTypeFilter = {},
                    onSort = { sort = it },
                )
            }
        }
        rule.onNodeWithContentDescription("Ordenar").performClick()
        rule.onNodeWithText("Maior saldo").performClick()
        assertEquals(SortField.BALANCE, sort?.field)
        assertEquals(false, sort?.ascending)
    }
}
