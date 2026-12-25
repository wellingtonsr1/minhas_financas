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
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TransferIdempotencyTest {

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

    @Test
    fun mesmaSolicitacaoNaoDuplica() = runTest {
        val from = insertAccount("Origem")
        val to = insertAccount("Destino")
        val request = TransferRequest(from, to, 1_000, LocalDate.of(2026, 12, 20), null, "req-dup")
        val first = repository.create(request)
        val second = repository.create(request)
        assertEquals(first, second)
        assertEquals(2, database.ledgerEntryDao().getByTransferId(first).size)
    }

    private suspend fun insertAccount(name: String): Long = database.accountDao().insert(
        AccountEntity(
            name = name,
            type = "CASH",
            institution = null,
            initialBalanceCents = 0,
            initialBalanceEpochDay = LocalDate.of(2026, 1, 1).toEpochDay(),
            colorArgb = 0,
            iconKey = "wallet",
            description = null,
            status = "ACTIVE",
            createdAt = 1,
            archivedAt = null,
        ),
    )
}
