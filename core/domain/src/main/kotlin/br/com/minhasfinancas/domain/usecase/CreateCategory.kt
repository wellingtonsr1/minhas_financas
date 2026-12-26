package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.model.Category
import br.com.minhasfinancas.domain.repository.CategoryRepository

class CreateCategory(private val repo: CategoryRepository) {
    suspend operator fun invoke(category: Category): Long = repo.create(category)
}