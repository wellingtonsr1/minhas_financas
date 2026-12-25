package br.com.minhasfinancas.data.db

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AccountsDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: AccountDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        ).allowMainThreadQueries().build()
        dao = database.accountDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun entity(name: String, status: String = "ACTIVE", balance: Long = 10_000) = AccountEntity(
        name = name,
        type = "CASH",
        institution = "Banco",
        initialBalanceCents = balance,
        initialBalanceEpochDay = LocalDate.of(2026, 1, 1).toEpochDay(),
        colorArgb = 0xFF6750A4,
        iconKey = "wallet",
        description = null,
        status = status,
        createdAt = 1,
        archivedAt = null,
    )

    @Test
    fun insereEConsultaContas() = runTest {
        dao.insert(entity("Carteira"))
        dao.insert(entity("Banco"))
        val rows = dao.observeSummaries().first()
        assertEquals(2, rows.size)
        assertEquals(10_000, rows.first().balanceCents)
    }

    @Test
    fun arquivaEReativa() = runTest {
        val id = dao.insert(entity("Carteira"))
        dao.archive(id, 99)
        assertEquals("ARCHIVED", dao.getById(id)?.status)
        dao.reactivate(id)
        assertEquals("ACTIVE", dao.getById(id)?.status)
    }

    @Test
    fun detectaNomeDuplicado() = runTest {
        dao.insert(entity("Carteira"))
        assertTrue(dao.countDuplicate("carteira", "Banco", null) > 0)
        assertEquals(0, dao.countDuplicate("Outra", null, null))
    }

    @Test
    fun cemContasSaoGravadas() = runTest {
        repeat(100) { index -> dao.insert(entity("Conta $index")) }
        assertEquals(100, dao.observeSummaries().first().size)
    }
}
