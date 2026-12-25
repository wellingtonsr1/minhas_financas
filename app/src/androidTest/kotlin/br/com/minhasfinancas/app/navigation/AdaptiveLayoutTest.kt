package br.com.minhasfinancas.app.navigation

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import br.com.minhasfinancas.navigation.AppNavHost
import br.com.minhasfinancas.ui.theme.MinhasFinancasTheme
import org.junit.Rule
import org.junit.Test

class AdaptiveLayoutTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun layoutExpandidoUsaTrilhoEExibeConteudo() {
        rule.setContent {
            MinhasFinancasTheme {
                AppNavHost(widthSizeClass = WindowWidthSizeClass.Expanded)
            }
        }
        rule.onAllNodesWithText("Contas").onFirst().assertExists()
        rule.onNodeWithText("Visão geral das suas finanças.").assertExists()
    }

    @Test
    fun layoutCompactoUsaBarraInferior() {
        rule.setContent {
            MinhasFinancasTheme {
                AppNavHost(widthSizeClass = WindowWidthSizeClass.Compact)
            }
        }
        rule.onAllNodesWithText("Mais").onFirst().assertExists()
    }
}
