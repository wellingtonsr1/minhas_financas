package br.com.minhasfinancas.accounts.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Sort
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.minhasfinancas.accounts.R
import br.com.minhasfinancas.accounts.format.MoneyFormat
import br.com.minhasfinancas.accounts.ui.AccountCard
import br.com.minhasfinancas.domain.model.AccountType
import br.com.minhasfinancas.ui.component.AppCard
import br.com.minhasfinancas.ui.component.AppTextField
import br.com.minhasfinancas.ui.component.EmptyState
import br.com.minhasfinancas.ui.component.ErrorState
import br.com.minhasfinancas.ui.component.LoadingState
import br.com.minhasfinancas.ui.component.ScreenScaffold
import br.com.minhasfinancas.ui.theme.Dimens

@Composable
fun AccountsListRoute(
    onCreate: () -> Unit,
    onOpen: (Long) -> Unit,
    viewModel: AccountsListViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AccountsListScreen(
        state = state,
        onCreate = onCreate,
        onOpen = onOpen,
        onQueryChange = viewModel::onQueryChange,
        onStatusFilter = viewModel::onStatusFilter,
        onTypeFilter = viewModel::onTypeFilter,
        onSort = viewModel::onSort,
    )
}

@Composable
fun AccountsListScreen(
    state: AccountsListUiState,
    onCreate: () -> Unit,
    onOpen: (Long) -> Unit,
    onQueryChange: (String) -> Unit,
    onStatusFilter: (StatusFilter) -> Unit,
    onTypeFilter: (AccountType?) -> Unit,
    onSort: (SortOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        title = stringResource(R.string.accounts_title),
        modifier = modifier.testTag("accounts_list"),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreate,
                modifier = Modifier.testTag("fab_new_account"),
            ) {
                Icon(imageVector = Icons.Outlined.Add, contentDescription = null)
                Text(
                    text = stringResource(R.string.accounts_new),
                    modifier = Modifier.padding(start = Dimens.SpaceSm),
                )
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(Dimens.SpaceMd),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm),
        ) {
            when {
                state.loading -> LoadingState()
                state.error != null -> ErrorState(error = state.error)
                else -> {
                    AppCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.accounts_total),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = MoneyFormat.format(state.totalCents),
                            style = MaterialTheme.typography.headlineMedium,
                            color = if (state.totalCents < 0) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.testTag("total_balance"),
                        )
                    }
                    AppTextField(
                        value = state.query,
                        onValueChange = onQueryChange,
                        label = stringResource(R.string.accounts_search),
                        modifier = Modifier.testTag("search_field"),
                    )
                    FiltersRow(
                        state = state,
                        onStatusFilter = onStatusFilter,
                        onTypeFilter = onTypeFilter,
                        onSort = onSort,
                    )
                    if (state.accounts.isEmpty()) {
                        EmptyState(
                            title = stringResource(R.string.accounts_empty_title),
                            message = stringResource(R.string.accounts_empty_message),
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm),
                        ) {
                            items(state.accounts, key = { it.account.id }) { summary ->
                                AccountCard(summary = summary, onClick = { onOpen(summary.account.id) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FiltersRow(
    state: AccountsListUiState,
    onStatusFilter: (StatusFilter) -> Unit,
    onTypeFilter: (AccountType?) -> Unit,
    onSort: (SortOption) -> Unit,
) {
    var sortOpen by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpaceXs)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatusFilter.entries.forEach { filter ->
                FilterChip(
                    selected = state.statusFilter == filter,
                    onClick = { onStatusFilter(filter) },
                    label = {
                        Text(
                            text = stringResource(
                                when (filter) {
                                    StatusFilter.ALL -> R.string.accounts_filter_all
                                    StatusFilter.ACTIVE -> R.string.accounts_filter_active
                                    StatusFilter.ARCHIVED -> R.string.accounts_filter_archived
                                },
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                )
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceXs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TypeFilterChip(state.typeFilter, onTypeFilter)
            IconButton(onClick = { sortOpen = true }) {
                Icon(
                    imageVector = Icons.Outlined.Sort,
                    contentDescription = stringResource(R.string.accounts_sort),
                )
            }
            DropdownMenu(expanded = sortOpen, onDismissRequest = { sortOpen = false }) {
                SortOptionItem(R.string.accounts_sort_name_asc, SortOption(SortField.NAME, true), onSort) { sortOpen = false }
                SortOptionItem(R.string.accounts_sort_name_desc, SortOption(SortField.NAME, false), onSort) { sortOpen = false }
                SortOptionItem(R.string.accounts_sort_balance_desc, SortOption(SortField.BALANCE, false), onSort) { sortOpen = false }
                SortOptionItem(R.string.accounts_sort_balance_asc, SortOption(SortField.BALANCE, true), onSort) { sortOpen = false }
                SortOptionItem(R.string.accounts_sort_created_desc, SortOption(SortField.CREATED, false), onSort) { sortOpen = false }
                SortOptionItem(R.string.accounts_sort_created_asc, SortOption(SortField.CREATED, true), onSort) { sortOpen = false }
            }
        }
    }
}

@Composable
private fun SortOptionItem(
    labelRes: Int,
    option: SortOption,
    onSort: (SortOption) -> Unit,
    onChosen: () -> Unit,
) {
    DropdownMenuItem(
        text = { Text(text = stringResource(labelRes)) },
        onClick = {
            onSort(option)
            onChosen()
        },
    )
}

@Composable
private fun TypeFilterChip(
    selected: AccountType?,
    onTypeFilter: (AccountType?) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    FilterChip(
        selected = selected != null,
        onClick = { open = true },
        label = {
            Text(
                text = selected?.let { br.com.minhasfinancas.accounts.ui.accountTypeLabel(it) }
                    ?: stringResource(R.string.account_type),
            )
        },
    )
    DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
        DropdownMenuItem(
            text = { Text(text = stringResource(R.string.accounts_filter_all)) },
            onClick = {
                onTypeFilter(null)
                open = false
            },
        )
        AccountType.entries.forEach { type ->
            DropdownMenuItem(
                text = { Text(text = br.com.minhasfinancas.accounts.ui.accountTypeLabel(type)) },
                onClick = {
                    onTypeFilter(type)
                    open = false
                },
            )
        }
    }
}
