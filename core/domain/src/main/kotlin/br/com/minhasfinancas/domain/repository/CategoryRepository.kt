package br.com.minhasfinancas.domain.repository

import br.com.minhasfinancas.domain.model.Category
import br.com.minhasfinancas.domain.model.CategoryStatus
import br.com.minhasfinancas.domain.model.CategoryType
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun observeAll(type: CategoryType? = null, status: CategoryStatus? = CategoryStatus.ACTIVE): Flow<List<Category>>
    fun observeById(id: Long): Flow<Category?>
    fun observeChildren(parentId: Long): Flow<List<Category>>
    suspend fun get(id: Long): Category?
    suspend fun create(category: Category): Long
    suspend fun update(category: Category)
    suspend fun archive(id: Long)
    suspend fun reactivate(id: Long)
    suspend fun existsDuplicate(name: String, type: CategoryType, parentId: Long?, excludeId: Long?): Boolean
    suspend fun seedDefaultsIfEmpty()
}