package br.com.minhasfinancas.app.accessibility

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import br.com.minhasfinancas.navigation.AppNavHost
import br.com.minhasfinancas.ui.theme.MinhasFinancasTheme
import org.junit.Rule
import org.junit.Test

class AccessibilityTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun destinosTemRotulosAcessiveis() {
        rule.setContent {
            MinhasFinancasTheme {
                AppNavHost(widthSizeClass = WindowWidthSizeClass.Compact)
            }
        }

        listOf("Painel", "Movimentações", "Contas", "Planejamento", "Mais").forEach { label ->
            rule.onAllNodesWithText(label).onFirst().assertExists()
        }
    }
}
