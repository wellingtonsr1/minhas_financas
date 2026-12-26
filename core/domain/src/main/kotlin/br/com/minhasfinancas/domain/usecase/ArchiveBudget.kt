package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.repository.BudgetRepository

class ArchiveBudget(private val repo: BudgetRepository) {
    suspend operator fun invoke(id: Long, archivedAt: Long = System.currentTimeMillis()) = repo.archive(id, archivedAt)
}