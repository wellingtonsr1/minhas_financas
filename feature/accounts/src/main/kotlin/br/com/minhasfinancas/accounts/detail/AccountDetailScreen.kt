package br.com.minhasfinancas.accounts.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.minhasfinancas.accounts.R
import br.com.minhasfinancas.accounts.format.MoneyFormat
import br.com.minhasfinancas.accounts.ui.accountTypeLabel
import br.com.minhasfinancas.domain.model.Account
import br.com.minhasfinancas.domain.model.AccountBalance
import br.com.minhasfinancas.domain.model.AccountStatus
import br.com.minhasfinancas.ui.component.AppButton
import br.com.minhasfinancas.ui.component.AppCard
import br.com.minhasfinancas.ui.component.AppDialog
import br.com.minhasfinancas.ui.component.ErrorState
import br.com.minhasfinancas.ui.component.LoadingState
import br.com.minhasfinancas.ui.component.ScreenScaffold
import br.com.minhasfinancas.ui.theme.Dimens

@Composable
fun AccountDetailRoute(
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onHistory: (Long) -> Unit,
    onTransfer: (Long) -> Unit,
    viewModel: AccountDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AccountDetailScreen(
        state = state,
        onBack = onBack,
        onEdit = onEdit,
        onHistory = onHistory,
        onTransfer = onTransfer,
        onArchive = viewModel::archive,
        onReactivate = viewModel::reactivate,
    )
}

@Composable
fun AccountDetailScreen(
    state: AccountDetailUiState,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onHistory: (Long) -> Unit,
    onTransfer: (Long) -> Unit,
    onArchive: () -> Unit,
    onReactivate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val account = state.account
    var confirmArchive by remember { mutableStateOf(false) }
    var confirmReactivate by remember { mutableStateOf(false) }

    if (confirmArchive) {
        AppDialog(
            title = stringResource(R.string.account_archive_title),
            text = stringResource(R.string.account_archive_message),
            onConfirm = {
                confirmArchive = false
                onArchive()
            },
            onDismiss = { confirmArchive = false },
        )
    }
    if (confirmReactivate) {
        AppDialog(
            title = stringResource(R.string.account_reactivate_title),
            text = stringResource(R.string.account_reactivate_message),
            onConfirm = {
                confirmReactivate = false
                onReactivate()
            },
            onDismiss = { confirmReactivate = false },
        )
    }

    ScreenScaffold(
        title = account?.name ?: stringResource(R.string.account_detail_title),
        onBack = onBack,
        modifier = modifier.testTag("account_detail"),
        actions = {
            if (account != null && account.status == AccountStatus.ACTIVE) {
                IconButton(
                    onClick = { onEdit(account.id) },
                    modifier = Modifier.testTag("edit_button"),
                ) {
                    Icon(imageVector = Icons.Outlined.Edit, contentDescription = stringResource(R.string.account_edit))
                }
            }
        },
    ) {
        when {
            state.loading -> LoadingState()
            state.error != null -> ErrorState(error = state.error)
            account != null -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(Dimens.SpaceMd),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMd),
            ) {
                BalanceCard(state.balance)
                AccountInfoCard(account)
                if (account.status == AccountStatus.ACTIVE) {
                    Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)) {
                        AppButton(
                            text = stringResource(R.string.account_transfer),
                            onClick = { onTransfer(account.id) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("transfer_button"),
                        )
                        AppButton(
                            text = stringResource(R.string.account_history),
                            onClick = { onHistory(account.id) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("history_button"),
                        )
                    }
                    AppButton(
                        text = stringResource(R.string.account_archive),
                        onClick = { confirmArchive = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("archive_button"),
                    )
                } else {
                    AppButton(
                        text = stringResource(R.string.account_reactivate),
                        onClick = { confirmReactivate = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reactivate_button"),
                    )
                    AppButton(
                        text = stringResource(R.string.account_history),
                        onClick = { onHistory(account.id) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun BalanceCard(balance: AccountBalance?) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.account_detail_balance),
            style = MaterialTheme.typography.bodyMedium,
        )
        val current = balance?.currentCents ?: 0L
        Text(
            text = MoneyFormat.format(current),
            style = MaterialTheme.typography.headlineMedium,
            color = if (current < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.testTag("detail_balance"),
        )
        if (current < 0) {
            Text(
                text = stringResource(R.string.account_negative_warning),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
        if (balance != null) {
            BalanceRow(stringResource(R.string.account_balance_initial), balance.initialCents)
            BalanceRow(stringResource(R.string.account_balance_in), balance.entriesCents)
            BalanceRow(stringResource(R.string.account_balance_out), -balance.exitsCents)
            BalanceRow(stringResource(R.string.account_balance_transfer_in), balance.transfersInCents)
            BalanceRow(stringResource(R.string.account_balance_transfer_out), -balance.transfersOutCents)
        }
    }
}

@Composable
private fun BalanceRow(label: String, value: Long) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = Dimens.SpaceXs),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(
            text = MoneyFormat.format(value),
            style = MaterialTheme.typography.bodyMedium,
            color = if (value < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun AccountInfoCard(account: Account) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        InfoRow(stringResource(R.string.account_type), accountTypeLabel(account.type))
        InfoRow(
            stringResource(R.string.account_institution),
            account.institution?.takeIf { it.isNotBlank() }
                ?: stringResource(R.string.account_institution_empty),
        )
        account.description?.takeIf { it.isNotBlank() }?.let {
            InfoRow(stringResource(R.string.account_description), it)
        }
        InfoRow(stringResource(R.string.account_initial_date), br.com.minhasfinancas.accounts.format.DateFormat.format(account.initialBalanceDate))
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = Dimens.SpaceXs),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}
