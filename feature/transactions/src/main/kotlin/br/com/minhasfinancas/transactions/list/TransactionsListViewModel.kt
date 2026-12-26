package br.com.minhasfinancas.transactions.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.minhasfinancas.domain.model.Account
import br.com.minhasfinancas.domain.model.Category
import br.com.minhasfinancas.domain.model.LedgerEntry
import br.com.minhasfinancas.domain.model.LedgerEntryKind
import br.com.minhasfinancas.domain.model.TransactionStatus
import br.com.minhasfinancas.domain.repository.AccountRepository
import br.com.minhasfinancas.domain.repository.CategoryRepository
import br.com.minhasfinancas.domain.repository.TransactionFilter
import br.com.minhasfinancas.domain.repository.TransactionSortOrder
import br.com.minhasfinancas.domain.usecase.GetTransactionsFiltered
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import javax.inject.Inject

data class TransactionsListUiState(
    val filter: TransactionFilter = TransactionFilter(),
    val groupedEntries: Map<LocalDate, List<LedgerEntry>> = emptyMap(),
    val accountsById: Map<Long, Account> = emptyMap(),
    val categoriesById: Map<Long, Category> = emptyMap(),
    val totalIncomeCents: Long = 0L,
    val totalExpenseCents: Long = 0L,
    val netCents: Long = 0L,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TransactionsListViewModel @Inject constructor(
    private val getTransactionsFiltered: GetTransactionsFiltered,
    accountRepository: AccountRepository,
    categoryRepository: CategoryRepository,
) : ViewModel() {

    private val filterState = MutableStateFlow(TransactionFilter())

    private val entriesFlow = filterState.flatMapLatest { filter ->
        getTransactionsFiltered(filter)
    }

    val uiState: StateFlow<TransactionsListUiState> = combine(
        filterState,
        entriesFlow,
        accountRepository.observeSummaries(),
        categoryRepository.observeAll(),
    ) { filter, entries, accountSummaries, categories ->
        val activeEntries = entries.filter { it.status == TransactionStatus.SETTLED }
        val income = activeEntries.filter { it.kind == LedgerEntryKind.INCOME }.sumOf { it.amountCents }
        val expense = activeEntries.filter { it.kind == LedgerEntryKind.EXPENSE }.sumOf { -it.amountCents }

        TransactionsListUiState(
            filter = filter,
            groupedEntries = entries.groupBy { it.date },
            accountsById = accountSummaries.associate { it.account.id to it.account },
            categoriesById = categories.associateBy { it.id },
            totalIncomeCents = income,
            totalExpenseCents = expense,
            netCents = income - expense,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TransactionsListUiState(),
    )

    fun setKindFilter(kind: LedgerEntryKind?) {
        filterState.update { it.copy(kind = kind) }
    }

    fun setQuery(query: String) {
        filterState.update { it.copy(query = query) }
    }

    fun toggleIncludeCancelled() {
        filterState.update { it.copy(includeCancelled = !it.includeCancelled) }
    }

    fun setSortOrder(order: TransactionSortOrder) {
        filterState.update { it.copy(sortOrder = order) }
    }

    fun clearFilters() {
        filterState.value = TransactionFilter()
    }
}
