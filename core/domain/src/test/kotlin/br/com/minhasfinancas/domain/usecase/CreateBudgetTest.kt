package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.model.Budget
import br.com.minhasfinancas.domain.model.BudgetCategoryLimit
import br.com.minhasfinancas.domain.model.BudgetCategoryLimitDraft
import br.com.minhasfinancas.domain.model.BudgetDraft
import br.com.minhasfinancas.domain.model.BudgetExecutionSummary
import br.com.minhasfinancas.domain.model.BudgetPeriodType
import br.com.minhasfinancas.domain.model.BudgetStatus
import br.com.minhasfinancas.domain.model.Category
import br.com.minhasfinancas.domain.model.CategoryStatus
import br.com.minhasfinancas.domain.model.CategoryType
import br.com.minhasfinancas.domain.repository.BudgetRepository
import br.com.minhasfinancas.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CreateBudgetTest {

    private var createdDraft: BudgetDraft? = null
    private var updatedDraft: BudgetDraft? = null
    private var updatedId: Long? = null
    private var archivedId: Long? = null
    private var archivedAtValue: Long? = null

    private val expenseCategory = Category(
        id = 10L,
        name = "Alimentação",
        type = CategoryType.EXPENSE,
        parentId = null,
        colorArgb = 0xFF6750A4.toInt(),
        iconKey = "category",
        status = CategoryStatus.ACTIVE,
        sortOrder = 0,
        createdAt = 1L,
        archivedAt = null,
    )

    private val incomeCategory = expenseCategory.copy(id = 11L, name = "Salário", type = CategoryType.INCOME)

    private val fakeRepo = object : BudgetRepository {
        override fun observeAll(status: BudgetStatus?): Flow<List<Budget>> = flowOf(emptyList())
        override fun observeById(id: Long): Flow<Budget?> = flowOf(null)
        override suspend fun get(id: Long): Budget? = null
        override suspend fun create(draft: BudgetDraft): Long {
            createdDraft = draft
            return 7L
        }
        override suspend fun update(id: Long, draft: BudgetDraft) {
            updatedId = id
            updatedDraft = draft
        }
        override suspend fun archive(id: Long, archivedAt: Long) {
            archivedId = id
            archivedAtValue = archivedAt
        }
        override suspend fun duplicate(sourceId: Long, newStartEpochDay: Long, newEndEpochDay: Long): Long = 8L
        override fun observeExecution(budgetId: Long): Flow<BudgetExecutionSummary> = flowOf(null as BudgetExecutionSummary)
        override suspend fun getLimits(budgetId: Long): List<BudgetCategoryLimit> = emptyList()
    }

    private val fakeCategoryRepo = object : CategoryRepository {
        override fun observeAll(type: CategoryType?, status: CategoryStatus?): Flow<List<Category>> = flowOf(emptyList())
        override fun observeById(id: Long): Flow<Category?> = flowOf(null)
        override fun observeChildren(parentId: Long): Flow<List<Category>> = flowOf(emptyList())
        override suspend fun get(id: Long): Category? = when (id) {
            10L -> expenseCategory
            11L -> incomeCategory
            else -> null
        }
        override suspend fun create(category: Category): Long = 0L
        override suspend fun update(category: Category) = Unit
        override suspend fun archive(id: Long) = Unit
        override suspend fun reactivate(id: Long) = Unit
        override suspend fun existsDuplicate(name: String, type: CategoryType, parentId: Long?, excludeId: Long?): Boolean = false
        override suspend fun seedDefaultsIfEmpty() = Unit
    }

    private fun draft(
        name: String = "Orçamento mensal",
        limits: List<BudgetCategoryLimitDraft> = listOf(BudgetCategoryLimitDraft(categoryId = 10L, limitCents = 50_000L)),
    ) = BudgetDraft(
        name = name,
        periodType = BudgetPeriodType.MONTHLY,
        startEpochDay = 20_000L,
        endEpochDay = 20_030L,
        totalLimitCents = 200_000L,
        notes = "Notas",
        limits = limits,
    )

    @Test
    fun create_returnsRepositoryIdAndForwardsDraft() = runBlocking {
        val useCase = CreateBudget(fakeRepo, fakeCategoryRepo)
        val input = draft()
        val id = useCase(input)
        assertEquals(7L, id)
        assertEquals(input, createdDraft)
    }

    @Test
    fun create_incomeCategoryLimit_fails() = runBlocking {
        val useCase = CreateBudget(fakeRepo, fakeCategoryRepo)
        val result = runCatching {
            useCase(draft(limits = listOf(BudgetCategoryLimitDraft(categoryId = 11L, limitCents = 10_000L))))
        }
        assertTrue(result.isFailure)
        assertNull(createdDraft)
    }

    @Test
    fun create_unknownCategoryLimit_fails() = runBlocking {
        val useCase = CreateBudget(fakeRepo, fakeCategoryRepo)
        val result = runCatching {
            useCase(draft(limits = listOf(BudgetCategoryLimitDraft(categoryId = 99L, limitCents = 10_000L))))
        }
        assertTrue(result.isFailure)
    }

    @Test
    fun create_withoutLimits_succeeds() = runBlocking {
        val useCase = CreateBudget(fakeRepo, fakeCategoryRepo)
        assertEquals(7L, useCase(draft(limits = emptyList())))
    }

    @Test
    fun update_forwardsIdAndDraft() = runBlocking {
        val useCase = UpdateBudget(fakeRepo, fakeCategoryRepo)
        val input = draft("Atualizado")
        useCase(3L, input)
        assertEquals(3L, updatedId)
        assertEquals(input, updatedDraft)
    }

    @Test
    fun update_incomeCategoryLimit_fails() = runBlocking {
        val useCase = UpdateBudget(fakeRepo, fakeCategoryRepo)
        val result = runCatching {
            useCase(3L, draft(limits = listOf(BudgetCategoryLimitDraft(categoryId = 11L, limitCents = 10_000L))))
        }
        assertTrue(result.isFailure)
        assertNull(updatedDraft)
    }

    @Test
    fun archive_forwardsIdAndTimestamp() = runBlocking {
        val useCase = ArchiveBudget(fakeRepo)
        useCase(4L, 123_456L)
        assertEquals(4L, archivedId)
        assertEquals(123_456L, archivedAtValue)
        assertNull(createdDraft)
    }
}
