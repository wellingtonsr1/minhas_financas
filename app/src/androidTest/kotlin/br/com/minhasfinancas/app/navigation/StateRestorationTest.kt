package br.com.minhasfinancas.app.navigation

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import br.com.minhasfinancas.MainActivity
import org.junit.Rule
import org.junit.Test

class StateRestorationTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun restauraDestinoAposRecriacao() {
        rule.onAllNodesWithText("Contas").onFirst().performClick()
        rule.onNodeWithText("Suas contas financeiras.").assertExists()

        rule.activityRule.scenario.recreate()

        rule.onNodeWithText("Suas contas financeiras.").assertExists()
    }
}
