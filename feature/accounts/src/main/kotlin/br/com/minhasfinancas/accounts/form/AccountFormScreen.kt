package br.com.minhasfinancas.accounts.form

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.minhasfinancas.accounts.R
import br.com.minhasfinancas.accounts.ui.AccountColors
import br.com.minhasfinancas.accounts.ui.AccountIcons
import br.com.minhasfinancas.accounts.ui.accountTypeLabel
import br.com.minhasfinancas.domain.error.DomainError
import br.com.minhasfinancas.domain.model.AccountType
import br.com.minhasfinancas.ui.component.AppButton
import br.com.minhasfinancas.ui.component.AppDialog
import br.com.minhasfinancas.ui.component.AppTextField
import br.com.minhasfinancas.ui.component.LoadingState
import br.com.minhasfinancas.ui.component.ScreenScaffold
import br.com.minhasfinancas.ui.state.asUserMessage
import br.com.minhasfinancas.ui.theme.Dimens

@Composable
fun AccountFormRoute(
    onDone: () -> Unit,
    onBack: () -> Unit,
    viewModel: AccountFormViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AccountFormScreen(
        state = state,
        onNameChange = viewModel::onNameChange,
        onInstitutionChange = viewModel::onInstitutionChange,
        onBalanceChange = viewModel::onBalanceChange,
        onDateChange = viewModel::onDateChange,
        onDescriptionChange = viewModel::onDescriptionChange,
        onTypeChange = viewModel::onTypeChange,
        onColorChange = viewModel::onColorChange,
        onIconChange = viewModel::onIconChange,
        onSave = viewModel::save,
        onDone = onDone,
        onBack = onBack,
    )
}

@Composable
fun AccountFormScreen(
    state: AccountFormUiState,
    onNameChange: (String) -> Unit,
    onInstitutionChange: (String) -> Unit,
    onBalanceChange: (String) -> Unit,
    onDateChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onTypeChange: (AccountType) -> Unit,
    onColorChange: (Long) -> Unit,
    onIconChange: (String) -> Unit,
    onSave: () -> Unit,
    onDone: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var confirmDiscard by remember { mutableStateOf(false) }

    if (confirmDiscard) {
        AppDialog(
            title = stringResource(R.string.account_discard_title),
            text = stringResource(R.string.account_discard_message),
            onConfirm = {
                confirmDiscard = false
                onDone()
            },
            onDismiss = { confirmDiscard = false },
        )
    }

    ScreenScaffold(
        title = stringResource(
            if (state.editing) R.string.account_edit_title else R.string.account_new_title,
        ),
        onBack = { if (state.dirty) confirmDiscard = true else onBack() },
        modifier = modifier.testTag("account_form"),
    ) {
        if (state.loading) {
            LoadingState()
            return@ScreenScaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(Dimens.SpaceMd),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm),
        ) {
            if (state.archived) {
                Text(
                    text = stringResource(R.string.account_archived_read_only),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            AppTextField(
                value = state.name,
                onValueChange = onNameChange,
                label = stringResource(R.string.account_name),
                isError = FormField.NAME in state.errors,
                supportingText = fieldError(state, FormField.NAME),
                modifier = Modifier.testTag("name_field"),
            )
            AppTextField(
                value = state.institution,
                onValueChange = onInstitutionChange,
                label = stringResource(R.string.account_institution),
                isError = FormField.INSTITUTION in state.errors,
                supportingText = fieldError(state, FormField.INSTITUTION),
                modifier = Modifier.testTag("institution_field"),
            )
            TypeSelector(state.type, onTypeChange)
            AppTextField(
                value = state.balanceText,
                onValueChange = onBalanceChange,
                label = stringResource(R.string.account_initial_balance),
                isError = FormField.BALANCE in state.errors,
                supportingText = fieldError(state, FormField.BALANCE),
                modifier = Modifier.testTag("balance_field"),
            )
            AppTextField(
                value = state.dateText,
                onValueChange = onDateChange,
                label = stringResource(R.string.account_initial_date),
                isError = FormField.DATE in state.errors,
                supportingText = fieldError(state, FormField.DATE),
                modifier = Modifier.testTag("date_field"),
            )
            AppTextField(
                value = state.description,
                onValueChange = onDescriptionChange,
                label = stringResource(R.string.account_description),
                singleLine = false,
                isError = FormField.DESCRIPTION in state.errors,
                supportingText = fieldError(state, FormField.DESCRIPTION),
                modifier = Modifier.testTag("description_field"),
            )
            Text(
                text = stringResource(R.string.account_color),
                style = MaterialTheme.typography.labelLarge,
            )
            ColorPicker(state.colorArgb, onColorChange)
            Text(
                text = stringResource(R.string.account_icon),
                style = MaterialTheme.typography.labelLarge,
            )
            IconPicker(state.iconKey, onIconChange)
            if (state.duplicateWarning) {
                Text(
                    text = stringResource(R.string.account_duplicate_warning),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.testTag("duplicate_warning"),
                )
            }
            val error = state.error
            if (error != null && error !is DomainError.Validation) {
                Text(
                    text = error.asUserMessage(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSm),
                modifier = Modifier.fillMaxWidth(),
            ) {
                AppButton(
                    text = stringResource(R.string.account_save),
                    onClick = onSave,
                    enabled = !state.saving && !state.archived,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_button"),
                )
            }
            if (state.saved) {
                AppButton(
                    text = stringResource(R.string.account_saved),
                    onClick = onDone,
                    modifier = Modifier.testTag("account_saved_button"),
                )
            }
        }
    }
}

@Composable
private fun fieldError(state: AccountFormUiState, field: FormField): String? = when (field) {
    FormField.NAME -> when {
        state.errors.contains(FormField.NAME) && state.name.isBlank() -> stringResource(R.string.account_required)
        FormField.NAME in state.errors -> stringResource(R.string.account_name_too_long)
        else -> null
    }
    FormField.INSTITUTION -> if (state.errors.contains(FormField.INSTITUTION)) {
        stringResource(R.string.account_institution_too_long)
    } else {
        null
    }
    FormField.DESCRIPTION -> if (state.errors.contains(FormField.DESCRIPTION)) {
        stringResource(R.string.account_description_too_long)
    } else {
        null
    }
    FormField.BALANCE -> if (state.errors.contains(FormField.BALANCE)) {
        stringResource(R.string.account_amount_invalid)
    } else {
        null
    }
    FormField.DATE -> if (state.errors.contains(FormField.DATE)) {
        stringResource(R.string.account_date_future)
    } else {
        null
    }
}

@Composable
private fun TypeSelector(type: AccountType, onTypeChange: (AccountType) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Column {
        Text(text = stringResource(R.string.account_type), style = MaterialTheme.typography.labelLarge)
        Box {
            AppButton(
                text = accountTypeLabel(type),
                onClick = { open = true },
                modifier = Modifier.fillMaxWidth(),
            )
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                AccountType.entries.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(text = accountTypeLabel(option)) },
                        onClick = {
                            onTypeChange(option)
                            open = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ColorPicker(selected: Long, onColorChange: (Long) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)) {
        AccountColors.values.forEach { color ->
            Box(
                modifier = Modifier
                    .size(Dimens.TouchTarget)
                    .background(Color(color), CircleShape)
                    .border(
                        width = if (color == selected) Dimens.SpaceXs else 0.dp,
                        color = MaterialTheme.colorScheme.onSurface,
                        shape = CircleShape,
                    )
                    .clickable { onColorChange(color) }
                    .testTag("color_$color"),
            )
        }
    }
}

@Composable
private fun IconPicker(selected: String, onIconChange: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)) {
        AccountIcons.keys.forEach { key ->
            IconButton(
                onClick = { onIconChange(key) },
                modifier = Modifier.testTag("icon_$key"),
            ) {
                Icon(
                    imageVector = AccountIcons.icon(key),
                    contentDescription = null,
                    tint = if (key == selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}

