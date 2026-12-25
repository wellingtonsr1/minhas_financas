package br.com.minhasfinancas.app.state

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import br.com.minhasfinancas.ui.component.EmptyState
import br.com.minhasfinancas.ui.component.ErrorState
import br.com.minhasfinancas.ui.component.LoadingState
import br.com.minhasfinancas.ui.component.SuccessState
import br.com.minhasfinancas.ui.component.UnavailableState
import br.com.minhasfinancas.ui.theme.MinhasFinancasTheme
import org.junit.Rule
import org.junit.Test

class ScreenStateTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun carregamentoMostraTexto() {
        rule.setContent { MinhasFinancasTheme { LoadingState() } }
        rule.onNodeWithText("Carregando…").assertExists()
    }

    @Test
    fun vazioMostraTitulo() {
        rule.setContent { MinhasFinancasTheme { EmptyState() } }
        rule.onNodeWithText("Nada por aqui").assertExists()
    }

    @Test
    fun erroMostraMensagemEAcao() {
        rule.setContent {
            MinhasFinancasTheme {
                ErrorState(message = "Falha simulada", onRetry = {})
            }
        }
        rule.onNodeWithText("Falha simulada").assertExists()
        rule.onNodeWithText("Tentar novamente").assertExists()
    }

    @Test
    fun feedbacksMostramTextos() {
        rule.setContent {
            MinhasFinancasTheme {
                androidx.compose.foundation.layout.Column {
                    SuccessState()
                    UnavailableState()
                }
            }
        }
        rule.onNodeWithText("Concluído").assertExists()
        rule.onNodeWithText("Recurso indisponível").assertExists()
    }
}
