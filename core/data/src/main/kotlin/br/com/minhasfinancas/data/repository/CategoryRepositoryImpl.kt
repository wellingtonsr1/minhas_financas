package br.com.minhasfinancas.data.repository

import br.com.minhasfinancas.data.db.CategoryDao
import br.com.minhasfinancas.data.db.toDomain
import br.com.minhasfinancas.data.db.toEntity
import br.com.minhasfinancas.domain.model.Category
import br.com.minhasfinancas.domain.model.CategoryStatus
import br.com.minhasfinancas.domain.model.CategoryType
import br.com.minhasfinancas.domain.repository.CategoryRepository
import javax.inject.Inject
import br.com.minhasfinancas.data.db.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class CategoryRepositoryImpl @Inject constructor(
    private val dao: CategoryDao,
) : CategoryRepository {

    override fun observeAll(type: CategoryType?, status: CategoryStatus?): Flow<List<Category>> =
        dao.observeAll(type?.name, status?.name).map { list -> list.map { it.toDomain() } }

    override fun observeById(id: Long): Flow<Category?> =
        dao.observeById(id).map { it?.toDomain() }

    override fun observeChildren(parentId: Long): Flow<List<Category>> =
        dao.observeChildren(parentId).map { list -> list.map { it.toDomain() } }

    override suspend fun get(id: Long): Category? = dao.getById(id)?.toDomain()

    override suspend fun create(category: Category): Long = dao.insert(category.toEntity())

    override suspend fun update(category: Category) {
        dao.update(category.toEntity())
    }

    override suspend fun archive(id: Long) {
        dao.archive(id, System.currentTimeMillis())
    }

    override suspend fun reactivate(id: Long) {
        dao.reactivate(id)
    }

    override suspend fun existsDuplicate(
        name: String,
        type: CategoryType,
        parentId: Long?,
        excludeId: Long?,
    ): Boolean = dao.countDuplicate(name, type.name, parentId, excludeId) > 0

    override suspend fun seedDefaultsIfEmpty() {
        if (dao.observeAll(null, null).first().isNotEmpty()) return
        val defaults = listOf(
            "Alimentação" to CategoryType.EXPENSE,
            "Transporte" to CategoryType.EXPENSE,
            "Moradia" to CategoryType.EXPENSE,
            "Saúde" to CategoryType.EXPENSE,
            "Lazer" to CategoryType.EXPENSE,
            "Salário" to CategoryType.INCOME,
            "Investimentos" to CategoryType.INCOME,
        )
        defaults.forEachIndexed { index, (name, type) ->
            dao.insert(
                br.com.minhasfinancas.domain.model.Category(
                    name = name,
                    type = type,
                    colorArgb = 0xFF6750A4.toInt(),
                    iconKey = "category",
                    sortOrder = index,
                ).toEntity(),
            )
        }
    }
}