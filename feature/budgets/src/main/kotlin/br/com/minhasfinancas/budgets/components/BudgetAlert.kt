package br.com.minhasfinancas.budgets.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import br.com.minhasfinancas.domain.model.BudgetAlertLevel

data class BudgetAlertStyle(
    val label: String,
    val color: Color,
)

@Composable
fun budgetAlertStyle(level: BudgetAlertLevel): BudgetAlertStyle = when (level) {
    BudgetAlertLevel.NORMAL -> BudgetAlertStyle("Dentro do planejado", MaterialTheme.colorScheme.primary)
    BudgetAlertLevel.ATTENTION_LIGHT -> BudgetAlertStyle("Atenção: 50% consumido", MaterialTheme.colorScheme.tertiary)
    BudgetAlertLevel.ATTENTION -> BudgetAlertStyle("Atenção: 75% consumido", MaterialTheme.colorScheme.tertiary)
    BudgetAlertLevel.CRITICAL -> BudgetAlertStyle("Crítico: 90% consumido", MaterialTheme.colorScheme.error)
    BudgetAlertLevel.EXCEEDED -> BudgetAlertStyle("Limite excedido", MaterialTheme.colorScheme.error)
}

@Composable
fun BudgetAlertLabel(
    level: BudgetAlertLevel,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    val style = budgetAlertStyle(level)
    Text(
        text = style.label,
        style = MaterialTheme.typography.labelMedium,
        color = style.color,
        modifier = if (contentDescription != null) {
            modifier.semantics { this.contentDescription = contentDescription }
        } else {
            modifier
        },
    )
}
