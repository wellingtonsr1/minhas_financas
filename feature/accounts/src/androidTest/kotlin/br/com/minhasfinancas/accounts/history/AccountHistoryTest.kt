package br.com.minhasfinancas.accounts.history

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import br.com.minhasfinancas.accounts.TestFixtures
import br.com.minhasfinancas.domain.model.LedgerEntryKind
import br.com.minhasfinancas.ui.theme.MinhasFinancasTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AccountHistoryTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun listaEntradasESaidas() {
        rule.setContent {
            MinhasFinancasTheme {
                AccountHistoryScreen(
                    state = AccountHistoryUiState(
                        loading = false,
                        entries = listOf(
                            TestFixtures.entry(id = 1, kind = LedgerEntryKind.TRANSFER_IN),
                            TestFixtures.entry(id = 2, kind = LedgerEntryKind.EXPENSE, amountCents = -500),
                        ),
                    ),
                    onBack = {},
                    onKindFilter = {},
                    onPeriod = {},
                    onEntrySelected = {},
                    onDismissDetail = {},
                )
            }
        }
        rule.onNodeWithText("Transferência recebida").assertIsDisplayed()
        rule.onNodeWithText("Saída").assertIsDisplayed()
    }

    @Test
    fun filtroDeEntradasChamaCallback() {
        var filter: HistoryKindFilter? = null
        rule.setContent {
            MinhasFinancasTheme {
                AccountHistoryScreen(
                    state = AccountHistoryUiState(loading = false),
                    onBack = {},
                    onKindFilter = { filter = it },
                    onPeriod = {},
                    onEntrySelected = {},
                    onDismissDetail = {},
                )
            }
        }
        rule.onNodeWithText("Entradas").performClick()
        assertEquals(HistoryKindFilter.IN, filter)
    }

    @Test
    fun detalheMostraContaRelacionada() {
        rule.setContent {
            MinhasFinancasTheme {
                AccountHistoryScreen(
                    state = AccountHistoryUiState(
                        loading = false,
                        detail = LedgerEntryDetail(
                            entry = TestFixtures.entry(),
                            relatedAccountName = "Banco",
                        ),
                    ),
                    onBack = {},
                    onKindFilter = {},
                    onPeriod = {},
                    onEntrySelected = {},
                    onDismissDetail = {},
                )
            }
        }
        rule.onNodeWithText("Detalhes do lançamento").assertIsDisplayed()
        rule.onNodeWithText("Conta relacionada: Banco", substring = true).assertIsDisplayed()
    }
}
