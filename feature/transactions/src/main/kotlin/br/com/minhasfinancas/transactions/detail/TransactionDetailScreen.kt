package br.com.minhasfinancas.transactions.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.minhasfinancas.domain.model.LedgerEntryKind
import br.com.minhasfinancas.domain.model.TransactionStatus
import br.com.minhasfinancas.transactions.list.formatCurrency
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailScreen(
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onDuplicate: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TransactionDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showCancelDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.cancelledDone) {
        if (state.cancelledDone) onBack()
    }

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text("Cancelar movimentação") },
            text = { Text("O valor será revertido do saldo da conta, preservando o registro no histórico. Deseja continuar?") },
            confirmButton = {
                TextButton(onClick = {
                    showCancelDialog = false
                    viewModel.cancel()
                }) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text("Voltar")
                }
            },
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Detalhes da movimentação") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
            )
        },
    ) { padding ->
        val entry = state.entry
        if (entry == null) {
            Column(modifier = Modifier.padding(padding).padding(16.dp)) {
                Text("Movimentação não encontrada.")
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = if (entry.kind == LedgerEntryKind.INCOME) "Receita" else "Despesa",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Text(
                        text = formatCurrency(entry.amountCents),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text("Descrição: ${entry.description ?: "—"}")
                    Text("Conta: ${state.account?.name ?: "—"}")
                    Text("Categoria: ${state.category?.name ?: "—"}")
                    Text("Data: ${entry.date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}")
                    Text(
                        "Status: ${
                            when (entry.status) {
                                TransactionStatus.CANCELLED -> "Cancelado"
                                TransactionStatus.PENDING -> "Previsto"
                                TransactionStatus.SETTLED -> "Realizado"
                            }
                        }",
                    )
                    if (!entry.notes.isNullOrBlank()) {
                        Text("Observações: ${entry.notes}")
                    }
                }
            }

            state.errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (entry.status != TransactionStatus.CANCELLED) {
                if (entry.status == TransactionStatus.PENDING) {
                    Button(
                        onClick = { viewModel.settle() },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Efetivar lançamento")
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = { onEdit(entry.id) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Editar")
                    }
                    OutlinedButton(
                        onClick = { onDuplicate(entry.id) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Duplicar")
                    }
                }
                Button(
                    onClick = { showCancelDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Cancelar movimentação")
                }
            }
        }
    }
}
