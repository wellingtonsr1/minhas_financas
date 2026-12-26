package br.com.minhasfinancas.budgets.comparison

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.minhasfinancas.domain.model.Budget
import br.com.minhasfinancas.domain.model.BudgetExecutionSummary
import br.com.minhasfinancas.domain.repository.BudgetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BudgetComparisonItem(
    val budget: Budget,
    val execution: BudgetExecutionSummary?,
)

@HiltViewModel
class BudgetComparisonViewModel @Inject constructor(
    private val budgetRepository: BudgetRepository,
) : ViewModel() {

    private val _items = MutableStateFlow<List<BudgetComparisonItem>>(emptyList())
    val items: StateFlow<List<BudgetComparisonItem>> = _items

    init {
        viewModelScope.launch {
            budgetRepository.observeAll(null).collectLatest { budgets ->
                val computed = budgets.map { b ->
                    BudgetComparisonItem(b, fetchExecution(budgetRepository, b.id))
                }
                _items.value = computed
            }
        }
    }
}

private suspend fun fetchExecution(repo: BudgetRepository, budgetId: Long): BudgetExecutionSummary? =
    runCatching {
        var result: BudgetExecutionSummary? = null
        repo.observeExecution(budgetId).collect { result = it }
        result
    }.getOrNull()