package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.model.BudgetExecutionSummary
import br.com.minhasfinancas.domain.repository.BudgetRepository
import kotlinx.coroutines.flow.Flow

class GetBudgetExecution(private val repo: BudgetRepository) {
    operator fun invoke(budgetId: Long): Flow<BudgetExecutionSummary> = repo.observeExecution(budgetId)
}