package br.com.minhasfinancas.budgets.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.minhasfinancas.budgets.components.BudgetAlertLabel
import br.com.minhasfinancas.budgets.components.budgetAlertStyle
import br.com.minhasfinancas.domain.model.BudgetPeriodType
import br.com.minhasfinancas.domain.model.SpendingCapacity
import br.com.minhasfinancas.ui.theme.Dimens
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetsListScreen(
    onNewBudget: () -> Unit,
    onOpenBudget: (Long) -> Unit,
    onOpenComparison: () -> Unit = {},
    onOpenCapacity: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: BudgetsListViewModel = hiltViewModel(),
) {
    val budgetItems by viewModel.items.collectAsStateWithLifecycle()
    val capacity by viewModel.capacity.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Planejamento") },
                actions = {
                    androidx.compose.material3.TextButton(onClick = onOpenComparison) {
                        Text("Comparar")
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNewBudget) {
                Icon(Icons.Default.Add, contentDescription = "Novo orçamento")
            }
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = Dimens.ContentMaxWidth),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            capacity?.let { cap ->
                item(key = "capacity") {
                    CapacitySummaryCard(capacity = cap, onClick = onOpenCapacity)
                }
            }
            if (budgetItems.isEmpty()) {
                item(key = "empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text("Nenhum orçamento cadastrado", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Toque em + para criar seu primeiro orçamento.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                items(budgetItems, key = { it.budget.id }) { item ->
                    BudgetCard(item = item, onClick = { onOpenBudget(item.budget.id) })
                }
            }
        }
        }
    }
}

@Composable
private fun CapacitySummaryCard(capacity: SpendingCapacity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Capacidade de gasto", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Disponível no mês: ${formatCurrency(capacity.availableCents)}",
                style = MaterialTheme.typography.bodyLarge,
                color = if (capacity.availableCents < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Limite por dia: ${formatCurrency(capacity.dailyLimitCents)} • ${capacity.daysRemaining} dias restantes",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "Ver projeção do mês",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun BudgetCard(item: BudgetListItem, onClick: () -> Unit) {
    val budget = item.budget
    val alert = budgetAlertStyle(item.alertLevel)
    val description = "${budget.name}. Consumo de ${"%.1f".format(item.consumedPercent)} por cento. Faixa: ${alert.label}"
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(budget.name, style = MaterialTheme.typography.titleMedium)
            Text(
                periodLabel(budget.periodType),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                "Limite: ${formatCurrency(budget.totalLimitCents)}",
                style = MaterialTheme.typography.bodyMedium,
            )
            BudgetAlertLabel(level = item.alertLevel, contentDescription = description)
            LinearProgressIndicator(
                progress = { (item.consumedPercent / 100.0).toFloat().coerceIn(0f, 1f) },
                color = alert.color,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = description },
            )
        }
    }
}

private fun periodLabel(type: BudgetPeriodType): String = when (type) {
    BudgetPeriodType.MONTHLY -> "Mensal"
    BudgetPeriodType.WEEKLY -> "Semanal"
    BudgetPeriodType.CUSTOM -> "Personalizado"
}

internal fun formatCurrency(cents: Long): String =
    NumberFormat.getCurrencyInstance(Locale("pt", "BR")).format(cents / 100.0)