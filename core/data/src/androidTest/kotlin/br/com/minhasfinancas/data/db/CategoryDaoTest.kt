package br.com.minhasfinancas.data.db

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CategoryDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: CategoryDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        ).allowMainThreadQueries().build()
        dao = database.categoryDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun entity(name: String, type: String = "EXPENSE", status: String = "ACTIVE", parentId: Long? = null) = CategoryEntity(
        name = name,
        type = type,
        parentId = parentId,
        colorArgb = 0xFF6750A4,
        iconKey = "category",
        status = status,
        sortOrder = 0,
        createdAt = 1,
        archivedAt = null,
    )

    @Test
    fun insereEConsultaCategorias() = runTest {
        dao.insert(entity("Alimentação"))
        dao.insert(entity("Transporte"))
        val rows = dao.observeAll("EXPENSE", "ACTIVE").first()
        assertEquals(2, rows.size)
    }

    @Test
    fun arquivaEReativa() = runTest {
        val id = dao.insert(entity("Lazer"))
        dao.archive(id, 99)
        assertEquals("ARCHIVED", dao.getById(id)?.status)
        dao.reactivate(id)
        assertEquals("ACTIVE", dao.getById(id)?.status)
    }

    @Test
    fun detectaNomeDuplicado() = runTest {
        dao.insert(entity("Saúde"))
        assertTrue(dao.countDuplicate("saúde", "EXPENSE", null, null) > 0)
        assertEquals(0, dao.countDuplicate("Outra", "EXPENSE", null, null))
    }

    @Test
    fun subcategoriaVinculada() = runTest {
        val parentId = dao.insert(entity("Moradia"))
        dao.insert(entity("Aluguel", parentId = parentId))
        val children = dao.observeChildren(parentId).first()
        assertEquals(1, children.size)
        assertEquals(parentId, children.first().parentId)
    }

    @Test
    fun filtraPorTipo() = runTest {
        dao.insert(entity("Salário", type = "INCOME"))
        dao.insert(entity("Alimentação", type = "EXPENSE"))
        assertEquals(1, dao.observeAll("INCOME", "ACTIVE").first().size)
        assertEquals(1, dao.observeAll("EXPENSE", "ACTIVE").first().size)
    }
}