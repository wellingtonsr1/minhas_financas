package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.model.BudgetDraft
import br.com.minhasfinancas.domain.model.CategoryType
import br.com.minhasfinancas.domain.repository.BudgetRepository
import br.com.minhasfinancas.domain.repository.CategoryRepository

class CreateBudget(
    private val repo: BudgetRepository,
    private val categoryRepo: CategoryRepository,
) {
    suspend operator fun invoke(draft: BudgetDraft): Long {
        validateLimitCategories(categoryRepo, draft)
        return repo.create(draft)
    }
}

internal suspend fun validateLimitCategories(
    categoryRepo: CategoryRepository,
    draft: BudgetDraft,
) {
    draft.limits.forEach { limit ->
        val category = categoryRepo.get(limit.categoryId)
        require(category != null && category.type == CategoryType.EXPENSE) {
            "Somente categorias de despesa podem ter limite."
        }
    }
}
