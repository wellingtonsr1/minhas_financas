package br.com.minhasfinancas.accounts.transfer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import br.com.minhasfinancas.domain.model.AccountSummary
import br.com.minhasfinancas.ui.component.AppButton
import br.com.minhasfinancas.ui.component.AppCard
import br.com.minhasfinancas.ui.component.AppTextField
import br.com.minhasfinancas.ui.component.ErrorState
import br.com.minhasfinancas.ui.component.LoadingState
import br.com.minhasfinancas.ui.component.ScreenScaffold
import br.com.minhasfinancas.ui.theme.Dimens

@Composable
fun TransferRoute(
    onBack: () -> Unit,
    onDone: () -> Unit,
    viewModel: TransferViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    TransferScreen(
        state = state,
        onFromChange = viewModel::onFromChange,
        onToChange = viewModel::onToChange,
        onAmountChange = viewModel::onAmountChange,
        onDateChange = viewModel::onDateChange,
        onDescriptionChange = viewModel::onDescriptionChange,
        onSave = viewModel::save,
        onBack = onBack,
        onDone = onDone,
    )
}

@Composable
fun TransferScreen(
    state: TransferUiState,
    onFromChange: (Long) -> Unit,
    onToChange: (Long) -> Unit,
    onAmountChange: (String) -> Unit,
    onDateChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        title = stringResource(R.string.transfer_title),
        onBack = onBack,
        modifier = modifier.testTag("transfer_form"),
    ) {
        when {
            state.loading -> LoadingState()
            state.error != null && state.error !is br.com.minhasfinancas.domain.error.DomainError.Validation ->
                ErrorState(error = state.error)
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(Dimens.SpaceMd),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm),
            ) {
                AccountSelector(
                    label = stringResource(R.string.transfer_from),
                    accounts = state.accounts,
                    selectedId = state.fromId,
                    onSelected = onFromChange,
                    tag = "transfer_from",
                )
                AccountSelector(
                    label = stringResource(R.string.transfer_to),
                    accounts = state.accounts,
                    selectedId = state.toId,
                    onSelected = onToChange,
                    tag = "transfer_to",
                )
                AppTextField(
                    value = state.amountText,
                    onValueChange = onAmountChange,
                    label = stringResource(R.string.transfer_amount),
                    isError = state.invalidAmountError,
                    supportingText = if (state.invalidAmountError) {
                        stringResource(R.string.transfer_invalid_amount)
                    } else {
                        null
                    },
                    modifier = Modifier.testTag("transfer_amount_field"),
                )
                AppTextField(
                    value = state.dateText,
                    onValueChange = onDateChange,
                    label = stringResource(R.string.transfer_date),
                    isError = state.invalidDateError,
                    supportingText = if (state.invalidDateError) {
                        stringResource(R.string.account_date_invalid)
                    } else {
                        null
                    },
                    modifier = Modifier.testTag("transfer_date_field"),
                )
                AppTextField(
                    value = state.description,
                    onValueChange = onDescriptionChange,
                    label = stringResource(R.string.transfer_description),
                    singleLine = false,
                )
                if (state.sameAccountError) {
                    Text(
                        text = stringResource(R.string.transfer_same_account),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                if (state.archivedError) {
                    Text(
                        text = stringResource(R.string.transfer_archived),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                AppButton(
                    text = stringResource(R.string.transfer_confirm),
                    onClick = onSave,
                    enabled = !state.saving && !state.saved,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("transfer_confirm_button"),
                )
                if (state.saved) {
                    AppCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.transfer_success),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        AppButton(
                            text = stringResource(R.string.transfer_done),
                            onClick = onDone,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = Dimens.SpaceSm)
                                .testTag("transfer_done_button"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AccountSelector(
    label: String,
    accounts: List<AccountSummary>,
    selectedId: Long?,
    onSelected: (Long) -> Unit,
    tag: String,
) {
    var open by remember { mutableStateOf(false) }
    val selected = accounts.firstOrNull { it.account.id == selectedId }
    Column {
        Text(text = label, style = MaterialTheme.typography.labelLarge)
        Box(modifier = Modifier.fillMaxWidth()) {
            AppButton(
                text = selected?.let { it.account.name + " · " + MoneyFormat.format(it.balanceCents) }
                    ?: stringResource(R.string.transfer_select_account),
                onClick = { open = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(tag),
            )
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                accounts.forEach { summary ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = summary.account.name + " · " +
                                    MoneyFormat.format(summary.balanceCents),
                            )
                        },
                        onClick = {
                            onSelected(summary.account.id)
                            open = false
                        },
                    )
                }
            }
        }
    }
}
