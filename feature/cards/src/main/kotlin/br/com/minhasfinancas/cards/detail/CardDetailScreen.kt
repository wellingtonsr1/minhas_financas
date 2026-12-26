package br.com.minhasfinancas.cards.detail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import br.com.minhasfinancas.cards.list.formatCurrency

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardDetailScreen(
    onBack: () -> Unit,
    onEditCard: (Long) -> Unit,
    onNewPurchase: (Long) -> Unit,
    onOpenInvoice: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CardDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val summary = state.summary

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(summary?.card?.name ?: "Detalhes do cartão") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    summary?.let {
                        IconButton(onClick = { onEditCard(it.card.id) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar cartão")
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            summary?.let {
                FloatingActionButton(onClick = { onNewPurchase(it.card.id) }) {
                    Icon(Icons.Default.Add, contentDescription = "Nova compra")
                }
            }
        },
    ) { padding ->
        if (summary == null) {
            Column(modifier = Modifier.padding(padding).padding(16.dp)) {
                Text("Cartão não encontrado.")
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text("Limite total: ${formatCurrency(summary.card.totalLimitCents)}")
                        Text("Limite utilizado: ${formatCurrency(summary.usedLimitCents)}")
                        Text("Limite disponível: ${formatCurrency(summary.availableLimitCents)}", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            item {
                Text("Faturas", style = MaterialTheme.typography.titleMedium)
            }
            items(state.invoices, key = { "inv_${it.id}" }) { inv ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenInvoice(inv.id) },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text("Fatura ${inv.referenceYearMonth}", style = MaterialTheme.typography.bodyLarge)
                            Text("Status: ${inv.status.code}", style = MaterialTheme.typography.bodySmall)
                        }
                        Text(formatCurrency(inv.totalCents), style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            item {
                Text("Compras recentes", style = MaterialTheme.typography.titleMedium)
            }
            items(state.purchases, key = { "pur_${it.id}" }) { purchase ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(purchase.description, style = MaterialTheme.typography.bodyLarge)
                            Text("${purchase.installmentsCount}x • ${purchase.status}", style = MaterialTheme.typography.bodySmall)
                        }
                        Text(formatCurrency(purchase.totalAmountCents), style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}
