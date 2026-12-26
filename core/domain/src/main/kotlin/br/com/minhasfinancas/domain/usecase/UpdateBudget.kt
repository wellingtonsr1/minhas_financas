package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.model.BudgetDraft
import br.com.minhasfinancas.domain.repository.BudgetRepository
import br.com.minhasfinancas.domain.repository.CategoryRepository

class UpdateBudget(
    private val repo: BudgetRepository,
    private val categoryRepo: CategoryRepository,
) {
    suspend operator fun invoke(id: Long, draft: BudgetDraft) {
        validateLimitCategories(categoryRepo, draft)
        repo.update(id, draft)
    }
}
