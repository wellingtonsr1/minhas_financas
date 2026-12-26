package br.com.minhasfinancas.budgets.capacity

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.minhasfinancas.budgets.list.formatCurrency
import br.com.minhasfinancas.domain.model.PurchaseImpact
import br.com.minhasfinancas.domain.model.SpendingCapacity
import br.com.minhasfinancas.domain.usecase.SpendingCapacityCalculator
import br.com.minhasfinancas.ui.theme.Dimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpendingCapacityScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SpendingCapacityViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showReserveDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.reserveSaved) {
        if (state.reserveSaved) {
            showReserveDialog = false
            viewModel.dismissMessage()
        }
    }

    if (showReserveDialog) {
        ReserveDialog(
            currentReserveCents = state.capacity?.monthlyReserveCents ?: 0L,
            onDismiss = { showReserveDialog = false },
            onConfirm = viewModel::saveReserve,
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Capacidade de gasto") },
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
            contentAlignment = Alignment.TopCenter,
        ) {
            val capacity = state.capacity
            if (capacity == null) {
                Text(
                    text = "Carregando...",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(Dimens.SpaceMd),
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = Dimens.ContentMaxWidth)
                        .verticalScroll(rememberScrollState())
                        .padding(Dimens.SpaceMd),
                    verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMd),
                ) {
                    CapacitySummaryCard(capacity)
                    ProjectionCard(capacity, onEditReserve = { showReserveDialog = true })
                    PurchaseSimulationCard(capacity)
                    state.errorMessage?.let { error ->
                        Text(error, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun CapacitySummaryCard(capacity: SpendingCapacity) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(Dimens.SpaceMd),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceXs),
        ) {
            Text("Disponível para gastar no mês", style = MaterialTheme.typography.labelLarge)
            Text(
                text = formatCurrency(capacity.availableCents),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = if (capacity.availableCents < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Limite por dia: ${formatCurrency(capacity.dailyLimitCents)}",
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = "Dias restantes: ${capacity.daysRemaining}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "Último dia: ${formatCurrency(capacity.lastDayLimitCents)} (centavos ajustados)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ProjectionCard(capacity: SpendingCapacity, onEditReserve: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(Dimens.SpaceMd),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm),
        ) {
            Text("Projeção do mês", style = MaterialTheme.typography.titleMedium)
            ProjectionRow("Saldo das contas ativas", capacity.activeAccountsBalanceCents)
            ProjectionRow("Reserva mensal", -capacity.monthlyReserveCents)
            ProjectionRow("Receitas previstas", capacity.pendingIncomeCents)
            ProjectionRow("Despesas previstas", -capacity.pendingExpenseCents)
            ProjectionRow("Faturas pendentes no mês", -capacity.pendingInvoicesCents)
            ProjectionRow(
                "Sobra prevista no fim do mês",
                capacity.projectedEndBalanceCents,
                highlight = true,
            )
            TextButton(onClick = onEditReserve) {
                Text("Editar reserva mensal")
            }
        }
    }
}

@Composable
private fun ProjectionRow(label: String, valueCents: Long, highlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = if (highlight) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = formatCurrency(valueCents),
            style = if (highlight) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal,
        )
    }
}

@Composable
private fun PurchaseSimulationCard(capacity: SpendingCapacity) {
    var amountText by remember { mutableStateOf("") }
    var impact by remember { mutableStateOf<PurchaseImpact?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(Dimens.SpaceMd),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm),
        ) {
            Text("Simular compra", style = MaterialTheme.typography.titleMedium)
            Text(
                "Despesa à vista, paga hoje de uma conta ativa.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = amountText,
                onValueChange = {
                    amountText = it
                    impact = null
                    error = null
                },
                label = { Text("Valor (R$)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = {
                    val cents = parseCents(amountText)
                    if (cents == null || cents < 0L) {
                        error = "Informe um valor válido."
                        impact = null
                    } else {
                        impact = SpendingCapacityCalculator.simulatePurchase(capacity, cents)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Simular")
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            impact?.let { result ->
                ProjectionRow("Disponível depois", result.availableAfterCents, highlight = true)
                ProjectionRow("Limite diário depois", result.dailyLimitAfterCents)
                ProjectionRow("Sobra prevista depois", result.projectedEndAfterCents)
                if (result.exceedsAvailable) {
                    Text(
                        "A compra excede o disponível do mês.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun ReserveDialog(
    currentReserveCents: Long,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var text by remember {
        mutableStateOf(
            if (currentReserveCents == 0L) "" else (currentReserveCents / 100.0).toString().replace('.', ','),
        )
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reserva mensal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)) {
                Text(
                    "Valor que fica reservado e não entra no disponível para gastar.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Valor (R$)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(text) }) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        },
    )
}

private fun parseCents(input: String): Long? {
    val normalized = input.trim().replace(".", "").replace(",", ".")
    val value = normalized.toBigDecimalOrNull() ?: return null
    return value.movePointRight(2).toLong()
}
