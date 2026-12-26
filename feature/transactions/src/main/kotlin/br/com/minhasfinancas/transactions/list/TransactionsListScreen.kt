package br.com.minhasfinancas.transactions.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.minhasfinancas.domain.model.LedgerEntry
import br.com.minhasfinancas.domain.model.LedgerEntryKind
import br.com.minhasfinancas.domain.model.TransactionStatus
import java.text.NumberFormat
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TransactionsListScreen(
    onNewTransaction: () -> Unit,
    onOpenTransaction: (Long) -> Unit,
    onOpenTransfer: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TransactionsListViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(onClick = onNewTransaction) {
                Icon(Icons.Default.Add, contentDescription = "Nova movimentação")
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            Text(
                text = "Movimentações",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier
                    .padding(top = 16.dp, bottom = 8.dp)
                    .semantics { heading() },
            )

            OutlinedTextField(
                value = state.filter.query,
                onValueChange = viewModel::setQuery,
                placeholder = { Text("Buscar por descrição ou observação") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.filter.query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setQuery("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Limpar busca")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = state.filter.kind == null,
                    onClick = { viewModel.setKindFilter(null) },
                    label = { Text("Todas") },
                )
                FilterChip(
                    selected = state.filter.kind == LedgerEntryKind.INCOME,
                    onClick = { viewModel.setKindFilter(LedgerEntryKind.INCOME) },
                    label = { Text("Receitas") },
                )
                FilterChip(
                    selected = state.filter.kind == LedgerEntryKind.EXPENSE,
                    onClick = { viewModel.setKindFilter(LedgerEntryKind.EXPENSE) },
                    label = { Text("Despesas") },
                )
                FilterChip(
                    selected = state.filter.includeCancelled,
                    onClick = viewModel::toggleIncludeCancelled,
                    label = { Text("Cancelados") },
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            SummaryCard(
                incomeCents = state.totalIncomeCents,
                expenseCents = state.totalExpenseCents,
                netCents = state.netCents,
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (state.groupedEntries.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Nenhuma movimentação encontrada",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "Toque em + para registrar uma receita ou despesa.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.groupedEntries.forEach { (date, entries) ->
                        item(key = "header_$date") {
                            Text(
                                text = date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .padding(top = 8.dp)
                                    .semantics { heading() },
                            )
                        }
                        items(entries, key = { it.id }) { entry ->
                            val accountName = state.accountsById[entry.accountId]?.name ?: "Conta"
                            val categoryName = entry.categoryId?.let { state.categoriesById[it]?.name }
                            TransactionRow(
                                entry = entry,
                                accountName = accountName,
                                categoryName = categoryName,
                                onClick = {
                                    val transferId = entry.transferId
                                    if (transferId != null) {
                                        onOpenTransfer(transferId)
                                    } else {
                                        onOpenTransaction(entry.id)
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(
    incomeCents: Long,
    expenseCents: Long,
    netCents: Long,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text("Receitas", style = MaterialTheme.typography.labelSmall)
                Text(formatCurrency(incomeCents), fontWeight = FontWeight.SemiBold)
            }
            Column {
                Text("Despesas", style = MaterialTheme.typography.labelSmall)
                Text(formatCurrency(expenseCents), fontWeight = FontWeight.SemiBold)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Resultado", style = MaterialTheme.typography.labelSmall)
                Text(formatCurrency(netCents), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun TransactionRow(
    entry: LedgerEntry,
    accountName: String,
    categoryName: String?,
    onClick: () -> Unit,
) {
    val isCancelled = entry.status == TransactionStatus.CANCELLED
    val isPending = entry.status == TransactionStatus.PENDING
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.description ?: if (entry.kind.isTransfer) "Transferência interna" else "Sem descrição",
                    style = MaterialTheme.typography.bodyLarge,
                    textDecoration = if (isCancelled) TextDecoration.LineThrough else TextDecoration.None,
                )
                val subtitle = listOfNotNull(accountName, categoryName).joinToString(" • ")
                Text(
                    text = when {
                        isCancelled -> "$subtitle • Cancelado"
                        isPending -> "$subtitle • Previsto"
                        else -> subtitle
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = formatCurrency(entry.amountCents),
                style = MaterialTheme.typography.titleMedium,
                color = when {
                    isCancelled -> MaterialTheme.colorScheme.onSurfaceVariant
                    entry.amountCents >= 0 -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.error
                },
            )
        }
    }
}

internal fun formatCurrency(cents: Long): String {
    val format = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
    return format.format(cents / 100.0)
}
