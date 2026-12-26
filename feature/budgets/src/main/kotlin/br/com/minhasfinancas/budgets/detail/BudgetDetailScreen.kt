package br.com.minhasfinancas.budgets.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.minhasfinancas.budgets.components.BudgetAlertLabel
import br.com.minhasfinancas.budgets.components.budgetAlertStyle
import br.com.minhasfinancas.budgets.list.formatCurrency
import br.com.minhasfinancas.ui.theme.Dimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetDetailScreen(
    onBack: () -> Unit,
    onDuplicate: (Long) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: BudgetDetailViewModel = hiltViewModel(),
) {
    val budget by viewModel.budget.collectAsStateWithLifecycle()
    val execution by viewModel.execution.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(budget?.name ?: "Orçamento") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = androidx.compose.ui.Alignment.TopCenter,
        ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = Dimens.ContentMaxWidth)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            execution?.let { ex ->
                Text("Planejado: ${formatCurrency(ex.totalLimitCents)}", style = MaterialTheme.typography.bodyLarge)
                Text("Gasto: ${formatCurrency(ex.spentCents)}", style = MaterialTheme.typography.bodyLarge)
                Text("Restante: ${formatCurrency(ex.remainingCents)}", style = MaterialTheme.typography.bodyLarge)
                Text("Consumido: ${"%.1f".format(ex.consumedPercent)}%", style = MaterialTheme.typography.bodyLarge)
                val overallAlert = budgetAlertStyle(ex.alertLevel)
                BudgetAlertLabel(level = ex.alertLevel)
                val overallDescription = "Consumo de ${"%.1f".format(ex.consumedPercent)} por cento. Faixa: ${overallAlert.label}"
                LinearProgressIndicator(
                    progress = { (ex.consumedPercent / 100.0).toFloat().coerceIn(0f, 1f) },
                    color = overallAlert.color,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = overallDescription },
                )
                Text("Categorias", style = MaterialTheme.typography.titleMedium)
                ex.categoryProgress.forEach { cp ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(cp.categoryName, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "${formatCurrency(cp.spentCents)} / ${cp.limitCents?.let { formatCurrency(it) } ?: "Sem limite"}",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        if (cp.hasLimit) {
                            val categoryAlert = budgetAlertStyle(cp.alertLevel)
                            BudgetAlertLabel(
                                level = cp.alertLevel,
                                contentDescription = "${cp.categoryName}. Consumo de ${"%.1f".format(cp.consumedPercent)} por cento. Faixa: ${categoryAlert.label}",
                            )
                            LinearProgressIndicator(
                                progress = { (cp.consumedPercent / 100.0).toFloat().coerceIn(0f, 1f) },
                                color = categoryAlert.color,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            } ?: Text("Carregando...", style = MaterialTheme.typography.bodyMedium)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { viewModel.duplicate(onDuplicate) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Duplicar")
                }
                Button(
                    onClick = { viewModel.archive(onBack) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Arquivar")
                }
            }
        }
        }
    }
}
