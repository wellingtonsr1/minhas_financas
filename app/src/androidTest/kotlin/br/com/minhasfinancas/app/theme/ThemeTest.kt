package br.com.minhasfinancas.app.theme

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import br.com.minhasfinancas.navigation.AppNavHost
import br.com.minhasfinancas.ui.theme.MinhasFinancasTheme
import org.junit.Rule
import org.junit.Test

class ThemeTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun temaEscuroExibeConteudo() {
        rule.setContent {
            MinhasFinancasTheme(darkTheme = true) {
                AppNavHost(widthSizeClass = WindowWidthSizeClass.Compact)
            }
        }
        rule.onNodeWithText("Visão geral das suas finanças.").assertExists()
    }

    @Test
    fun temaClaroExibeConteudo() {
        rule.setContent {
            MinhasFinancasTheme(darkTheme = false) {
                AppNavHost(widthSizeClass = WindowWidthSizeClass.Compact)
            }
        }
        rule.onNodeWithText("Visão geral das suas finanças.").assertExists()
    }
}
