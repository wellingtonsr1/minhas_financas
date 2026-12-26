package br.com.minhasfinancas.data.db

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BudgetDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: BudgetDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        ).allowMainThreadQueries().build()
        dao = database.budgetDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun budget(name: String = "Orçamento mensal", status: String = "ACTIVE") = BudgetEntity(
        name = name,
        periodType = "MONTHLY",
        startEpochDay = 20_000L,
        endEpochDay = 20_030L,
        totalLimitCents = 200_000L,
        notes = null,
        status = status,
        createdAt = 1L,
        archivedAt = null,
    )

    private suspend fun insertCategory(name: String = "Alimentação"): Long =
        database.categoryDao().insert(
            CategoryEntity(
                name = name,
                type = "EXPENSE",
                parentId = null,
                colorArgb = 0xFF6750A4L,
                iconKey = "category",
                status = "ACTIVE",
                sortOrder = 0,
                createdAt = 1L,
                archivedAt = null,
            ),
        )

    @Test
    fun insereEConsultaOrcamentos() = runTest {
        dao.insertBudget(budget("Mensal"))
        dao.insertBudget(budget("Semanal"))
        assertEquals(2, dao.observeAll(null).first().size)
        assertEquals(2, dao.observeAll("ACTIVE").first().size)
    }

    @Test
    fun substituiLimitesPorCategoria() = runTest {
        val budgetId = dao.insertBudget(budget())
        val catA = insertCategory("Alimentação")
        val catB = insertCategory("Transporte")

        dao.replaceLimits(budgetId, listOf(BudgetCategoryLimitEntity(budgetId = budgetId, categoryId = catA, limitCents = 50_000L)))
        assertEquals(1, dao.getLimitsByBudget(budgetId).size)

        dao.replaceLimits(
            budgetId,
            listOf(
                BudgetCategoryLimitEntity(budgetId = budgetId, categoryId = catA, limitCents = 60_000L),
                BudgetCategoryLimitEntity(budgetId = budgetId, categoryId = catB, limitCents = 20_000L),
            ),
        )
        val limits = dao.getLimitsByBudget(budgetId)
        assertEquals(2, limits.size)
        assertEquals(60_000L, limits.first { it.categoryId == catA }.limitCents)
    }

    @Test
    fun arquivaOrcamento() = runTest {
        val id = dao.insertBudget(budget())
        dao.archive(id, 99L)
        val row = dao.getById(id)
        assertEquals("ARCHIVED", row?.status)
        assertEquals(99L, row?.archivedAt)
    }

    @Test
    fun filtraPorStatus() = runTest {
        val activeId = dao.insertBudget(budget("Ativo"))
        val archivedId = dao.insertBudget(budget("Arquivado"))
        dao.archive(archivedId, 99L)
        assertEquals(listOf(activeId), dao.observeAll("ACTIVE").first().map { it.id })
        assertEquals(listOf(archivedId), dao.observeAll("ARCHIVED").first().map { it.id })
    }

    @Test
    fun orcamentoInexistenteRetornaNulo() = runTest {
        assertNull(dao.getById(999L))
        assertTrue(dao.observeAll("ACTIVE").first().isEmpty())
    }
}
