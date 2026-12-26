package br.com.minhasfinancas.cards.invoice

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.minhasfinancas.cards.list.formatCurrency

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardInvoiceDetailScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CardInvoiceDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val invoice = state.invoice
    var selectedAccountId by remember { mutableStateOf<Long?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(invoice?.let { "Fatura ${it.referenceYearMonth}" } ?: "Fatura") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
            )
        },
    ) { padding ->
        if (invoice == null) {
            Column(modifier = Modifier.padding(padding).padding(16.dp)) {
                Text("Fatura não encontrada.")
            }
            return@Scaffold
        }

        val remainingCents = (invoice.totalCents - invoice.paidCents).coerceAtLeast(0L)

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
                        Text("Total: ${formatCurrency(invoice.totalCents)}", style = MaterialTheme.typography.titleLarge)
                        Text("Pago: ${formatCurrency(invoice.paidCents)}")
                        Text("Restante: ${formatCurrency(remainingCents)}")
                        Text("Status: ${invoice.status.code}")
                    }
                }
            }

            if (remainingCents > 0 && state.accounts.isNotEmpty()) {
                item {
                    Text("Pagar com a conta:", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        state.accounts.forEach { acc ->
                            FilterChip(
                                selected = selectedAccountId == acc.id,
                                onClick = { selectedAccountId = acc.id },
                                label = { Text(acc.name) },
                            )
                        }
                    }
                    Button(
                        onClick = {
                            val accId = selectedAccountId ?: state.accounts.first().id
                            viewModel.pay(accId, remainingCents)
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Pagar restante (${formatCurrency(remainingCents)})")
                    }
                }
            }

            state.errorMessage?.let { err ->
                item { Text(err, color = MaterialTheme.colorScheme.error) }
            }

            item { Text("Parcelas", style = MaterialTheme.typography.titleMedium) }
            items(state.installments, key = { "inst_${it.id}" }) { inst ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Parcela ${inst.installmentNumber}/${inst.totalInstallments}")
                        Text(formatCurrency(inst.amountCents))
                    }
                }
            }

            if (state.payments.isNotEmpty()) {
                item { Text("Pagamentos", style = MaterialTheme.typography.titleMedium) }
                items(state.payments, key = { "pay_${it.id}" }) { pay ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Pago em ${pay.paymentDate}")
                            Text(formatCurrency(pay.amountCents))
                        }
                    }
                }
            }
        }
    }
}
