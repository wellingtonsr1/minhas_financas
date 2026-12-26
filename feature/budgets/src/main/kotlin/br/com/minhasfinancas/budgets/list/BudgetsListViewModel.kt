package br.com.minhasfinancas.budgets.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.minhasfinancas.domain.model.Budget
import br.com.minhasfinancas.domain.model.BudgetAlertLevel
import br.com.minhasfinancas.domain.model.BudgetStatus
import br.com.minhasfinancas.domain.model.SpendingCapacity
import br.com.minhasfinancas.domain.repository.BudgetRepository
import br.com.minhasfinancas.domain.usecase.GetSpendingCapacity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class BudgetListItem(
    val budget: Budget,
    val consumedPercent: Double,
    val alertLevel: BudgetAlertLevel,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class BudgetsListViewModel @Inject constructor(
    budgetRepository: BudgetRepository,
    getSpendingCapacity: GetSpendingCapacity,
) : ViewModel() {

    val capacity: StateFlow<SpendingCapacity?> = getSpendingCapacity()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null,
        )

    val items: StateFlow<List<BudgetListItem>> = budgetRepository.observeAll(BudgetStatus.ACTIVE)
        .flatMapLatest { budgets ->
            if (budgets.isEmpty()) {
                flowOf(emptyList())
            } else {
                combine(
                    budgets.map { budget ->
                        budgetRepository.observeExecution(budget.id).map { ex ->
                            BudgetListItem(budget, ex.consumedPercent, ex.alertLevel)
                        }
                    },
                ) { it.toList() }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )
}
