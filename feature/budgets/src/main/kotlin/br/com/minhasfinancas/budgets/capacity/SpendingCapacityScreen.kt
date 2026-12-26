package br.com.minhasfinancas.budgets.capacity

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.FilterChip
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
import br.com.minhasfinancas.domain.model.CardPurchaseImpact
import br.com.minhasfinancas.domain.model.CreditCard
import br.com.minhasfinancas.domain.model.PurchaseImpact
import br.com.minhasfinancas.domain.model.SpendingCapacity
import br.com.minhasfinancas.domain.usecase.SpendingCapacityCalculator
import br.com.minhasfinancas.ui.theme.Dimens
import java.text.DateFormatSymbols
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

private enum class SimulationMode { CASH, CARD }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpendingCapacityScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SpendingCapacityViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showReserveDialog by remember { mutableStateOf(false) }
    val month = state.capacity?.let { YearMonth.from(LocalDate.ofEpochDay(it.monthStartEpochDay)) }

    LaunchedEffect(state.reserveSaved) {
        if (state.reserveSaved) {
            showReserveDialog = false
            viewModel.dismissMessage()
        }
    }

    if (showReserveDialog && month != null) {
        ReserveDialog(
            month = month,
            currentReserveCents = state.capacity?.monthlyReserveCents ?: 0L,
            onDismiss = { showReserveDialog = false },
            onConfirm = { text -> viewModel.saveReserve(text, month) },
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
                    PurchaseSimulationCard(capacity, state.cards)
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
    val month = YearMonth.from(LocalDate.ofEpochDay(capacity.monthStartEpochDay))
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(Dimens.SpaceMd),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm),
        ) {
            Text("Projeção do mês", style = MaterialTheme.typography.titleMedium)
            ProjectionRow("Saldo das contas ativas", capacity.activeAccountsBalanceCents)
            ProjectionRow("Reserva mensal (${monthLabel(month)})", -capacity.monthlyReserveCents)
            ProjectionRow("Receitas previstas", capacity.pendingIncomeCents)
            ProjectionRow("Despesas previstas", -capacity.pendingExpenseCents)
            ProjectionRow("Faturas pendentes no mês", -capacity.pendingInvoicesCents)
            ProjectionRow(
                "Sobra prevista no fim do mês",
                capacity.projectedEndBalanceCents,
                highlight = true,
            )
            TextButton(onClick = onEditReserve) {
                Text("Editar reserva de ${monthLabel(month)}")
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
private fun PurchaseSimulationCard(capacity: SpendingCapacity, cards: List<CreditCard>) {
    var mode by remember { mutableStateOf(SimulationMode.CASH) }
    var amountText by remember { mutableStateOf("") }
    var installmentsText by remember { mutableStateOf("1") }
    var selectedCardId by remember(cards) { mutableStateOf(cards.firstOrNull()?.id) }
    var cashImpact by remember { mutableStateOf<PurchaseImpact?>(null) }
    var cardImpact by remember { mutableStateOf<CardPurchaseImpact?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(Dimens.SpaceMd),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm),
        ) {
            Text("Simular compra", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)) {
                FilterChip(
                    selected = mode == SimulationMode.CASH,
                    onClick = {
                        mode = SimulationMode.CASH
                        cashImpact = null
                        cardImpact = null
                        error = null
                    },
                    label = { Text("À vista") },
                )
                FilterChip(
                    selected = mode == SimulationMode.CARD,
                    onClick = {
                        mode = SimulationMode.CARD
                        cashImpact = null
                        cardImpact = null
                        error = null
                    },
                    label = { Text("Cartão") },
                )
            }
            Text(
                text = if (mode == SimulationMode.CASH) {
                    "Despesa à vista, paga hoje de uma conta ativa."
                } else {
                    "Compra no cartão. Entra no disponível do mês pelas parcelas cuja fatura vence neste mês."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (mode == SimulationMode.CARD) {
                if (cards.isEmpty()) {
                    Text(
                        "Nenhum cartão ativo cadastrado.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSm),
                    ) {
                        cards.forEach { card ->
                            FilterChip(
                                selected = selectedCardId == card.id,
                                onClick = { selectedCardId = card.id },
                                label = { Text(card.name) },
                            )
                        }
                    }
                    OutlinedTextField(
                        value = installmentsText,
                        onValueChange = {
                            installmentsText = it
                            cashImpact = null
                            cardImpact = null
                            error = null
                        },
                        label = { Text("Parcelas") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = {
                    amountText = it
                    cashImpact = null
                    cardImpact = null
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
                    error = null
                    cashImpact = null
                    cardImpact = null
                    if (cents == null || cents < 0L) {
                        error = "Informe um valor válido."
                        return@Button
                    }
                    if (mode == SimulationMode.CASH) {
                        cashImpact = SpendingCapacityCalculator.simulatePurchase(capacity, cents)
                    } else {
                        val card = cards.firstOrNull { it.id == selectedCardId }
                        val installments = installmentsText.trim().toIntOrNull()
                        when {
                            card == null -> error = "Selecione um cartão."
                            installments == null || installments < 1 -> error = "Informe as parcelas (1 ou mais)."
                            else -> {
                                cardImpact = SpendingCapacityCalculator.simulateCardPurchase(
                                    capacity = capacity,
                                    totalAmountCents = cents,
                                    installmentsCount = installments,
                                    purchaseDate = LocalDate.ofEpochDay(capacity.referenceEpochDay),
                                    closingDay = card.closingDay,
                                    dueDay = card.dueDay,
                                )
                            }
                        }
                    }
                },
                enabled = mode == SimulationMode.CASH || cards.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Simular")
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            cashImpact?.let { result ->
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
            cardImpact?.let { result ->
                ProjectionRow("Parcelas que vencem neste mês", result.impactThisMonthCents, highlight = true)
                ProjectionRow("Parcelas futuras", result.futureInstallmentsCents)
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
    month: YearMonth,
    currentReserveCents: Long,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var text by remember(month) {
        mutableStateOf(
            if (currentReserveCents == 0L) "" else (currentReserveCents / 100.0).toString().replace('.', ','),
        )
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reserva de ${monthLabel(month)}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)) {
                Text(
                    "Valor reservado neste mês. Não entra no disponível para gastar.",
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

private fun monthLabel(month: YearMonth): String {
    val monthName = DateFormatSymbols(Locale("pt", "BR")).months[month.monthValue - 1]
    return "$monthName/${month.year}"
}
