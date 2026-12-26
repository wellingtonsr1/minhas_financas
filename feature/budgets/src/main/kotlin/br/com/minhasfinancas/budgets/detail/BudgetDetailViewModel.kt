package br.com.minhasfinancas.budgets.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.minhasfinancas.domain.model.Budget
import br.com.minhasfinancas.domain.model.BudgetExecutionSummary
import br.com.minhasfinancas.domain.repository.BudgetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BudgetDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val budgetRepository: BudgetRepository,
) : ViewModel() {

    private val budgetId: Long = savedStateHandle.get<Long>("budgetId") ?: 0L

    val budget: StateFlow<Budget?> = budgetRepository.observeById(budgetId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val execution: StateFlow<BudgetExecutionSummary?> = budgetRepository.observeExecution(budgetId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun archive(onDone: () -> Unit) {
        viewModelScope.launch {
            budgetRepository.archive(budgetId, System.currentTimeMillis())
            onDone()
        }
    }

    fun duplicate(onResult: (Long) -> Unit) {
        viewModelScope.launch {
            val b = budgetRepository.get(budgetId) ?: return@launch
            val days = b.endEpochDay - b.startEpochDay
            val newStart = when (b.periodType) {
                br.com.minhasfinancas.domain.model.BudgetPeriodType.MONTHLY -> {
                    val d = java.time.LocalDate.ofEpochDay(b.startEpochDay).plusMonths(1)
                    d.withDayOfMonth(1).toEpochDay()
                }
                br.com.minhasfinancas.domain.model.BudgetPeriodType.WEEKLY -> b.startEpochDay + 7
                br.com.minhasfinancas.domain.model.BudgetPeriodType.CUSTOM -> b.startEpochDay + days + 1
            }
            val newEnd = newStart + days
            val newId = budgetRepository.duplicate(budgetId, newStart, newEnd)
            onResult(newId)
        }
    }
}