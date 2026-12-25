package br.com.minhasfinancas.app.designsystem

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import br.com.minhasfinancas.ui.component.AppButton
import br.com.minhasfinancas.ui.theme.MinhasFinancasTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DesignSystemConsistencyTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun botaoPadraoTemAlvoMinimoDe48Dp() {
        rule.setContent {
            MinhasFinancasTheme {
                AppButton(
                    text = "Salvar",
                    onClick = {},
                    modifier = Modifier.testTag("app_button"),
                )
            }
        }

        val bounds = rule.onNodeWithTag("app_button").getUnclippedBoundsInRoot()
        val height = bounds.bottom - bounds.top
        assertTrue("Altura do botão: $height", height >= 48.dp)
    }
}
