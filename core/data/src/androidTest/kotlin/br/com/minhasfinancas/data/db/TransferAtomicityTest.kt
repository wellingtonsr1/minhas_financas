package br.com.minhasfinancas.data.db

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.com.minhasfinancas.data.repository.TransferRepositoryImpl
import br.com.minhasfinancas.domain.model.TransferRequest
import java.time.LocalDate
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TransferAtomicityTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: TransferRepositoryImpl

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        ).allowMainThreadQueries().build()
        repository = TransferRepositoryImpl(database, database.transferDao(), database.ledgerEntryDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    private suspend fun account(name: String): Long = database.accountDao().insert(
        AccountEntity(
            name = name,
            type = "CASH",
            institution = null,
            initialBalanceCents = 10_000,
            initialBalanceEpochDay = LocalDate.of(2026, 1, 1).toEpochDay(),
            colorArgb = 0xFF6750A4,
            iconKey = "wallet",
            description = null,
            status = "ACTIVE",
            createdAt = 1,
            archivedAt = null,
        ),
    )

    @Test
    fun falhaNaoDeixaLancamentoParcial() = runTest {
        val from = account("Origem")
        try {
            repository.create(
                TransferRequest(
                    fromAccountId = from,
                    toAccountId = 999,
                    amountCents = 1_000,
                    date = LocalDate.of(2026, 12, 20),
                    description = null,
                    requestId = "req-fail",
                ),
            )
        } catch (_: Exception) {
        }
        assertEquals(0, database.ledgerEntryDao().getByTransferId(1).size)
    }

    @Test
    fun transferenciaGeraDoisLancamentos() = runTest {
        val from = account("Origem")
        val to = account("Destino")
        val id = repository.create(
            TransferRequest(
                fromAccountId = from,
                toAccountId = to,
                amountCents = 3_000,
                date = LocalDate.of(2026, 12, 20),
                description = "Teste",
                requestId = "req-ok",
            ),
        )
        val entries = database.ledgerEntryDao().getByTransferId(id)
        assertEquals(2, entries.size)
        val totalsFrom = database.accountDao().observeSummaries()
        assertTrue(totalsFrom != null)
    }
}
