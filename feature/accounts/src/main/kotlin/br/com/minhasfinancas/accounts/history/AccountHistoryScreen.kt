package br.com.minhasfinancas.accounts.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.minhasfinancas.accounts.R
import br.com.minhasfinancas.accounts.format.DateFormat
import br.com.minhasfinancas.accounts.format.MoneyFormat
import br.com.minhasfinancas.domain.model.LedgerEntry
import br.com.minhasfinancas.domain.model.LedgerEntryKind
import br.com.minhasfinancas.ui.component.AppCard
import br.com.minhasfinancas.ui.component.AppDialog
import br.com.minhasfinancas.ui.component.EmptyState
import br.com.minhasfinancas.ui.component.ErrorState
import br.com.minhasfinancas.ui.component.LoadingState
import br.com.minhasfinancas.ui.component.ScreenScaffold
import br.com.minhasfinancas.ui.theme.Dimens

@Composable
fun AccountHistoryRoute(
    onBack: () -> Unit,
    viewModel: AccountHistoryViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AccountHistoryScreen(
        state = state,
        onBack = onBack,
        onKindFilter = viewModel::onKindFilter,
        onPeriod = viewModel::onPeriod,
        onEntrySelected = viewModel::onEntrySelected,
        onDismissDetail = viewModel::dismissDetail,
    )
}

@Composable
fun AccountHistoryScreen(
    state: AccountHistoryUiState,
    onBack: () -> Unit,
    onKindFilter: (HistoryKindFilter) -> Unit,
    onPeriod: (HistoryPeriod) -> Unit,
    onEntrySelected: (LedgerEntry) -> Unit,
    onDismissDetail: () -> Unit,
    modifier: Modifier = Modifier,
) {
    state.detail?.let { detail ->
        AppDialog(
            title = stringResource(R.string.history_detail_title),
            text = buildString {
                append(stringResource(R.string.history_detail_kind))
                append(": ")
                append(historyKindLabel(detail.entry.kind))
                append("\n")
                append(stringResource(R.string.history_detail_value))
                append(": ")
                append(MoneyFormat.format(detail.entry.amountCents))
                append("\n")
                append(stringResource(R.string.history_detail_date))
                append(": ")
                append(DateFormat.format(detail.entry.date))
                detail.entry.description?.takeIf { it.isNotBlank() }?.let {
                    append("\n")
                    append(stringResource(R.string.history_detail_description))
                    append(": ")
                    append(it)
                }
                detail.relatedAccountName?.let {
                    append("\n")
                    append(stringResource(R.string.history_detail_account))
                    append(": ")
                    append(it)
                }
            },
            onConfirm = onDismissDetail,
            onDismiss = onDismissDetail,
        )
    }

    ScreenScaffold(
        title = stringResource(R.string.history_title),
        onBack = onBack,
        modifier = modifier.testTag("history_screen"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(Dimens.SpaceMd),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceXs)) {
                HistoryKindFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = state.kindFilter == filter,
                        onClick = { onKindFilter(filter) },
                        label = {
                            Text(
                                text = stringResource(
                                    when (filter) {
                                        HistoryKindFilter.ALL -> R.string.history_filter_all
                                        HistoryKindFilter.IN -> R.string.history_filter_in
                                        HistoryKindFilter.OUT -> R.string.history_filter_out
                                    },
                                ),
                            )
                        },
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceXs)) {
                HistoryPeriod.entries.forEach { period ->
                    FilterChip(
                        selected = state.period == period,
                        onClick = { onPeriod(period) },
                        label = {
                            Text(
                                text = stringResource(
                                    when (period) {
                                        HistoryPeriod.ALL -> R.string.history_filter_period_all
                                        HistoryPeriod.LAST_30_DAYS -> R.string.history_filter_30
                                        HistoryPeriod.THIS_MONTH -> R.string.history_filter_month
                                    },
                                ),
                            )
                        },
                    )
                }
            }
            when {
                state.loading -> LoadingState()
                state.error != null -> ErrorState(error = state.error)
                state.entries.isEmpty() -> EmptyState(
                    title = stringResource(R.string.history_empty),
                    message = stringResource(R.string.history_empty),
                )
                else -> LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("history_list"),
                    verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm),
                ) {
                    items(state.entries, key = { it.id }) { entry ->
                        EntryCard(entry = entry, onClick = { onEntrySelected(entry) })
                    }
                }
            }
        }
    }
}

@Composable
private fun EntryCard(entry: LedgerEntry, onClick: () -> Unit) {
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(text = historyKindLabel(entry.kind), style = MaterialTheme.typography.titleSmall)
                Text(
                    text = DateFormat.format(entry.date) + " · " + (entry.description.orEmpty()),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Text(
                text = MoneyFormat.format(entry.amountCents),
                style = MaterialTheme.typography.titleSmall,
                color = if (entry.amountCents < 0) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                },
            )
        }
    }
}

@Composable
private fun historyKindLabel(kind: LedgerEntryKind): String = stringResource(
    when (kind) {
        LedgerEntryKind.INCOME -> R.string.history_kind_income
        LedgerEntryKind.EXPENSE -> R.string.history_kind_expense
        LedgerEntryKind.TRANSFER_IN -> R.string.history_kind_transfer_in
        LedgerEntryKind.TRANSFER_OUT -> R.string.history_kind_transfer_out
        LedgerEntryKind.CARD_PAYMENT -> R.string.history_kind_expense
    },
)
