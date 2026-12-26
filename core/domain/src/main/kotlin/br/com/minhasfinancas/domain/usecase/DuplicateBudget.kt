package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.repository.BudgetRepository

class DuplicateBudget(private val repo: BudgetRepository) {
    suspend operator fun invoke(sourceId: Long, newStartEpochDay: Long, newEndEpochDay: Long): Long =
        repo.duplicate(sourceId, newStartEpochDay, newEndEpochDay)
}