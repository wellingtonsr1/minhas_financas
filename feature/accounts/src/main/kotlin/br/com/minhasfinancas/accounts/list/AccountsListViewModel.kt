package br.com.minhasfinancas.accounts.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.minhasfinancas.domain.error.DomainError
import br.com.minhasfinancas.domain.model.AccountStatus
import br.com.minhasfinancas.domain.model.AccountSummary
import br.com.minhasfinancas.domain.model.AccountType
import br.com.minhasfinancas.domain.repository.AccountRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.Normalizer
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

enum class StatusFilter { ALL, ACTIVE, ARCHIVED }

enum class SortField { NAME, BALANCE, CREATED }

data class SortOption(
    val field: SortField = SortField.NAME,
    val ascending: Boolean = true,
)

data class AccountsListUiState(
    val loading: Boolean = true,
    val accounts: List<AccountSummary> = emptyList(),
    val totalCents: Long = 0,
    val query: String = "",
    val statusFilter: StatusFilter = StatusFilter.ACTIVE,
    val typeFilter: AccountType? = null,
    val sort: SortOption = SortOption(),
    val error: DomainError? = null,
)

@HiltViewModel
class AccountsListViewModel @Inject constructor(
    repository: AccountRepository,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val status = MutableStateFlow(StatusFilter.ACTIVE)
    private val type = MutableStateFlow<AccountType?>(null)
    private val sort = MutableStateFlow(SortOption())
    private val error = MutableStateFlow<DomainError?>(null)

    private data class Filters(
        val query: String,
        val status: StatusFilter,
        val type: AccountType?,
        val sort: SortOption,
    )

    val uiState: StateFlow<AccountsListUiState> = combine(
        repository.observeSummaries().catch { cause ->
            error.value = DomainError.Storage(cause)
            emit(emptyList())
        },
        combine(query, status, type, sort) { q, s, t, o -> Filters(q, s, t, o) },
        error,
    ) { summaries, filters, currentError ->
        val visible = summaries
            .filter { matchesStatus(it, filters.status) }
            .filter { filters.type == null || it.account.type == filters.type }
            .filter { matchesQuery(it, filters.query) }
            .let { sorted(it, filters.sort) }
        AccountsListUiState(
            loading = false,
            accounts = visible,
            totalCents = visible.sumOf { it.balanceCents },
            query = filters.query,
            statusFilter = filters.status,
            typeFilter = filters.type,
            sort = filters.sort,
            error = currentError,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AccountsListUiState(),
    )

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun onStatusFilter(value: StatusFilter) {
        status.value = value
    }

    fun onTypeFilter(value: AccountType?) {
        type.value = value
    }

    fun onSort(value: SortOption) {
        sort.value = value
    }

    fun clearError() {
        error.value = null
    }

    private fun matchesStatus(summary: AccountSummary, filter: StatusFilter): Boolean = when (filter) {
        StatusFilter.ALL -> true
        StatusFilter.ACTIVE -> summary.account.status == AccountStatus.ACTIVE
        StatusFilter.ARCHIVED -> summary.account.status == AccountStatus.ARCHIVED
    }

    private fun matchesQuery(summary: AccountSummary, query: String): Boolean {
        if (query.isBlank()) return true
        val term = normalize(query)
        return normalize(summary.account.name).contains(term) ||
            normalize(summary.account.institution.orEmpty()).contains(term)
    }

    private fun sorted(list: List<AccountSummary>, option: SortOption): List<AccountSummary> {
        val comparator = when (option.field) {
            SortField.NAME -> compareBy<AccountSummary> { normalize(it.account.name) }
            SortField.BALANCE -> compareBy { it.balanceCents }
            SortField.CREATED -> compareBy { it.account.createdAt }
        }
        return if (option.ascending) list.sortedWith(comparator) else list.sortedWith(comparator.reversed())
    }

    private fun normalize(text: String): String =
        Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .trim()
}
