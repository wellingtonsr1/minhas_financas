package br.com.minhasfinancas.app.accessibility

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import br.com.minhasfinancas.navigation.AppNavHost
import br.com.minhasfinancas.ui.theme.MinhasFinancasTheme
import org.junit.Rule
import org.junit.Test

class FontScaleTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun fonteAmpliadaMantemConteudoVisivel() {
        rule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = density.density, fontScale = 2f),
            ) {
                MinhasFinancasTheme {
                    AppNavHost(widthSizeClass = WindowWidthSizeClass.Compact)
                }
            }
        }

        rule.onNodeWithText("Visão geral das suas finanças.").assertIsDisplayed()
    }
}
