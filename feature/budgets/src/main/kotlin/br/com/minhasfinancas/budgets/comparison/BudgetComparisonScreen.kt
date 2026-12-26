package br.com.minhasfinancas.budgets.comparison

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.minhasfinancas.budgets.list.formatCurrency

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetComparisonScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BudgetComparisonViewModel = hiltViewModel(),
) {
    val items by viewModel.items.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Comparação de orçamentos") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(items, key = { it.budget.id }) { item ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(item.budget.name, style = MaterialTheme.typography.titleMedium)
                    val ex = item.execution
                    if (ex != null) {
                        Text("Planejado: ${formatCurrency(ex.totalLimitCents)}", style = MaterialTheme.typography.bodySmall)
                        Text("Gasto: ${formatCurrency(ex.spentCents)}", style = MaterialTheme.typography.bodySmall)
                        Text("Restante: ${formatCurrency(ex.remainingCents)}", style = MaterialTheme.typography.bodySmall)
                        LinearProgressIndicator(
                            progress = { (ex.consumedPercent / 100.0).toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        Text("Sem dados", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}