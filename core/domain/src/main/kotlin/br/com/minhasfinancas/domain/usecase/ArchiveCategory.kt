package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.repository.CategoryRepository

class ArchiveCategory(private val repo: CategoryRepository) {
    suspend operator fun invoke(id: Long) = repo.archive(id)
}

class ReactivateCategory(private val repo: CategoryRepository) {
    suspend operator fun invoke(id: Long) = repo.reactivate(id)
}