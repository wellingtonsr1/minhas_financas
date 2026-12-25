package br.com.minhasfinancas.data.db

import androidx.room.Room
import androidx.room.withTransaction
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
class ScalePerformanceTest {

    private lateinit var database: AppDatabase

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        ).allowMainThreadQueries().build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun milContasECemMilLancamentos() = runTest {
        val accountDao = database.accountDao()
        val ledgerDao = database.ledgerEntryDao()
        val day = LocalDate.of(2026, 1, 1).toEpochDay()
        val ids = LongArray(ACCOUNTS)

        database.withTransaction {
            repeat(ACCOUNTS) { index ->
                ids[index] = accountDao.insert(
                    AccountEntity(
                        name = "Conta $index",
                        type = "CASH",
                        institution = null,
                        initialBalanceCents = 100_000,
                        initialBalanceEpochDay = day,
                        colorArgb = 0,
                        iconKey = "wallet",
                        description = null,
                        status = "ACTIVE",
                        createdAt = index.toLong(),
                        archivedAt = null,
                    ),
                )
            }
        }

        val insertStart = System.currentTimeMillis()
        database.withTransaction {
            repeat(ENTRIES) { index ->
                val isIncome = index % 2 == 0
                ledgerDao.insert(
                    LedgerEntryEntity(
                        accountId = ids[index % ACCOUNTS],
                        kind = if (isIncome) "INCOME" else "EXPENSE",
                        amountCents = if (isIncome) 100 else -50,
                        occurredOnEpochDay = day + (index % 300),
                        description = null,
                        transferId = null,
                        createdAt = index.toLong(),
                    ),
                )
            }
        }
        val insertMs = System.currentTimeMillis() - insertStart

        val summaryStart = System.nanoTime()
        val rows = accountDao.observeSummaries().first()
        val summaryMs = (System.nanoTime() - summaryStart) / 1_000_000

        val balanceStart = System.nanoTime()
        ledgerDao.observeTotals(ids[0]).first()
        val balanceMs = (System.nanoTime() - balanceStart) / 1_000_000

        println("PERF contas=${rows.size} lancamentos=$ENTRIES insercaoMs=$insertMs listaMs=$summaryMs saldoMs=$balanceMs")

        assertEquals(ACCOUNTS, rows.size)
        assertTrue(summaryMs < 10_000)
        assertTrue(balanceMs < 5_000)
    }

    companion object {
        private const val ACCOUNTS = 1_000
        private const val ENTRIES = 100_000
    }
}
