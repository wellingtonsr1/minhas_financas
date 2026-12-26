package br.com.minhasfinancas.categories.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.minhasfinancas.domain.model.Category
import br.com.minhasfinancas.domain.model.CategoryStatus
import br.com.minhasfinancas.domain.model.CategoryType
import br.com.minhasfinancas.domain.repository.CategoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class CategoryStatusFilter { ALL, ACTIVE, ARCHIVED }

data class CategoriesListUiState(
    val loading: Boolean = true,
    val categories: List<Category> = emptyList(),
    val query: String = "",
    val statusFilter: CategoryStatusFilter = CategoryStatusFilter.ACTIVE,
    val typeFilter: CategoryType? = null,
    val sortByName: Boolean = true,
)

@HiltViewModel
class CategoriesListViewModel @Inject constructor(
    private val repository: CategoryRepository,
) : ViewModel() {

    init {
        viewModelScope.launch { repository.seedDefaultsIfEmpty() }
    }

    fun archive(id: Long) {
        viewModelScope.launch { repository.archive(id) }
    }

    fun reactivate(id: Long) {
        viewModelScope.launch { repository.reactivate(id) }
    }

    private val query = MutableStateFlow("")
    private val status = MutableStateFlow(CategoryStatusFilter.ACTIVE)
    private val type = MutableStateFlow<CategoryType?>(null)
    private val sortByName = MutableStateFlow(true)

    val uiState: StateFlow<CategoriesListUiState> = combine(
        repository.observeAll(),
        query,
        status,
        type,
        sortByName,
    ) { all, q, s, t, sort ->
        val visible = all
            .filter { c ->
                when (s) {
                    CategoryStatusFilter.ALL -> true
                    CategoryStatusFilter.ACTIVE -> c.status == CategoryStatus.ACTIVE
                    CategoryStatusFilter.ARCHIVED -> c.status == CategoryStatus.ARCHIVED
                }
            }
            .filter { t == null || it.type == t }
            .filter { q.isBlank() || it.name.contains(q, ignoreCase = true) }
            .sortedWith(compareBy<Category> { if (sort) it.name.lowercase() else it.sortOrder.toString() })
        CategoriesListUiState(
            loading = false,
            categories = visible,
            query = q,
            statusFilter = s,
            typeFilter = t,
            sortByName = sort,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CategoriesListUiState())

    fun onQueryChange(value: String) { query.value = value }
    fun onStatusChange(value: CategoryStatusFilter) { status.value = value }
    fun onTypeChange(value: CategoryType?) { type.value = value }
    fun onSortChange(value: Boolean) { sortByName.value = value }
}