package br.com.minhasfinancas.app.navigation

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import br.com.minhasfinancas.MainActivity
import org.junit.Rule
import org.junit.Test

class BackNavigationTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun voltarDeUmDestinoLevaAoPainel() {
        rule.onAllNodesWithText("Contas").onFirst().performClick()
        rule.onNodeWithText("Suas contas financeiras.").assertExists()

        rule.runOnUiThread {
            rule.activity.onBackPressedDispatcher.onBackPressed()
        }
        rule.waitForIdle()

        rule.onNodeWithText("Visão geral das suas finanças.").assertExists()
    }
}
