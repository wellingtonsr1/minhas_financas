package br.com.minhasfinancas.domain.repository

import br.com.minhasfinancas.domain.model.Budget
import br.com.minhasfinancas.domain.model.BudgetCategoryLimit
import br.com.minhasfinancas.domain.model.BudgetDraft
import br.com.minhasfinancas.domain.model.BudgetExecutionSummary
import br.com.minhasfinancas.domain.model.BudgetStatus
import kotlinx.coroutines.flow.Flow

interface BudgetRepository {
    fun observeAll(status: BudgetStatus? = null): Flow<List<Budget>>
    fun observeById(id: Long): Flow<Budget?>
    suspend fun get(id: Long): Budget?
    suspend fun create(draft: BudgetDraft): Long
    suspend fun update(id: Long, draft: BudgetDraft)
    suspend fun archive(id: Long, archivedAt: Long)
    suspend fun duplicate(sourceId: Long, newStartEpochDay: Long, newEndEpochDay: Long): Long
    fun observeExecution(budgetId: Long): Flow<BudgetExecutionSummary>
    suspend fun getLimits(budgetId: Long): List<BudgetCategoryLimit>
}