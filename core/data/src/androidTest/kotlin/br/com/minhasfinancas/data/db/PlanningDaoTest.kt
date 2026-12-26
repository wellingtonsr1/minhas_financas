package br.com.minhasfinancas.data.db

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlanningDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: PlanningDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        ).allowMainThreadQueries().build()
        dao = database.planningDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    private suspend fun insertAccount(name: String, status: String = "ACTIVE", initial: Long = 0L): Long =
        database.accountDao().insert(
            AccountEntity(
                name = name,
                type = "CHECKING",
                institution = null,
                initialBalanceCents = initial,
                initialBalanceEpochDay = 20_788L,
                colorArgb = 0xFF000000,
                iconKey = "bank",
                description = null,
                status = status,
                createdAt = 1L,
                archivedAt = null,
            ),
        )

    private suspend fun insertEntry(
        accountId: Long,
        kind: String,
        amountCents: Long,
        status: String = "SETTLED",
        day: Long = 20_795L,
        categoryId: Long? = null,
    ) {
        database.transactionDao().insertEntry(
            LedgerEntryEntity(
                accountId = accountId,
                kind = kind,
                amountCents = amountCents,
                occurredOnEpochDay = day,
                description = "Teste",
                transferId = null,
                createdAt = 1L,
                categoryId = categoryId,
                status = status,
                updatedAt = 1L,
            ),
        )
    }

    @Test
    fun saldoConsideraSomenteContasAtivasESettled() = runTest {
        val active = insertAccount("Ativa", initial = 100_000L)
        val archived = insertAccount("Arquivada", status = "ARCHIVED", initial = 900_000L)
        insertEntry(active, "EXPENSE", -20_000L)
        insertEntry(active, "PENDING", -50_000L, status = "PENDING")
        insertEntry(active, "EXPENSE", -10_000L, status = "CANCELLED")
        insertEntry(active, "CARD_PAYMENT", -5_000L)
        insertEntry(archived, "INCOME", 100_000L)

        assertEquals(75_000L, dao.observeActiveAccountsBalance().first())
    }

    @Test
    fun pendentesSomamSomenteReceitasEDespesasNoIntervalo() = runTest {
        val account = insertAccount("Ativa", initial = 0L)
        insertEntry(account, "INCOME", 200_000L, status = "PENDING", day = 20_790L)
        insertEntry(account, "EXPENSE", -30_000L, status = "PENDING", day = 20_795L)
        insertEntry(account, "EXPENSE", -99_000L, status = "SETTLED", day = 20_795L)
        insertEntry(account, "EXPENSE", -99_000L, status = "CANCELLED", day = 20_795L)
        insertEntry(account, "INCOME", 99_000L, status = "PENDING", day = 20_700L)

        val totals = dao.observePendingTotals(20_788L, 20_818L).first()
        assertEquals(200_000L, totals.pendingIncomeCents)
        assertEquals(30_000L, totals.pendingExpenseCents)
    }

    @Test
    fun faturasPendentesUsamSaldoDevedorNoVencimentoDoMes() = runTest {
        val cardId = database.cardDao().insertCard(
            CreditCardEntity(
                name = "Cartão",
                institution = "Banco",
                brand = "OTHER",
                totalLimitCents = 500_000L,
                closingDay = 10,
                dueDay = 17,
                colorArgb = 0xFF000000,
                iconKey = "card",
                description = null,
                status = "ACTIVE",
                createdAt = 1L,
            ),
        )
        // Fatura 1: vence no mês, total 100.000, pago 30.000 -> devedor 70.000
        val invoice1 = database.cardDao().insertInvoice(
            CardInvoiceEntity(
                cardId = cardId,
                referenceYearMonth = "2026-12",
                closingEpochDay = 20_795L,
                dueEpochDay = 20_800L,
                status = "PARTIALLY_PAID",
                paidCents = 30_000L,
                createdAt = 1L,
            ),
        )
        insertInstallment(invoice1, 100_000L)
        // Fatura 2: paga, deve ser ignorada
        val invoice2 = database.cardDao().insertInvoice(
            CardInvoiceEntity(
                cardId = cardId,
                referenceYearMonth = "2026-11",
                closingEpochDay = 20_765L,
                dueEpochDay = 20_780L,
                status = "PAID",
                paidCents = 50_000L,
                createdAt = 1L,
            ),
        )
        insertInstallment(invoice2, 50_000L)
        // Fatura 3: vence no próximo mês, fora do intervalo
        val invoice3 = database.cardDao().insertInvoice(
            CardInvoiceEntity(
                cardId = cardId,
                referenceYearMonth = "2027-01",
                closingEpochDay = 20_825L,
                dueEpochDay = 20_830L,
                status = "OPEN",
                paidCents = 0L,
                createdAt = 1L,
            ),
        )
        insertInstallment(invoice3, 80_000L)

        assertEquals(70_000L, dao.observePendingInvoicesUnpaid(20_788L, 20_818L).first())
    }

    private suspend fun insertInstallment(invoiceId: Long, amountCents: Long) {
        // Usa purchase fictício + parcela, pois a parcela só existe com compra
        val cardId = database.cardDao().getInvoiceById(invoiceId)!!.cardId
        val categoryId = database.categoryDao().insert(
            CategoryEntity(
                name = "Cat $invoiceId",
                type = "EXPENSE",
                parentId = null,
                colorArgb = 0xFF000000,
                iconKey = "category",
                status = "ACTIVE",
                sortOrder = 0,
                createdAt = 1L,
                archivedAt = null,
            ),
        )
        val purchaseId = database.cardDao().insertPurchase(
            CardPurchaseEntity(
                cardId = cardId,
                categoryId = categoryId,
                description = "Compra",
                merchant = null,
                totalAmountCents = amountCents,
                installmentsCount = 1,
                purchaseEpochDay = 20_790L,
                notes = null,
                status = "ACTIVE",
                createdAt = 1L,
            ),
        )
        database.cardDao().insertInstallment(
            CardInstallmentEntity(
                purchaseId = purchaseId,
                invoiceId = invoiceId,
                installmentNumber = 1,
                totalInstallments = 1,
                amountCents = amountCents,
                status = "ACTIVE",
            ),
        )
    }

    @Test
    fun reservaMensalESeparadaPorMes() = runTest {
        assertEquals(null, dao.observeMonthlyReserve("2026-12").first())
        dao.upsertMonthlyReserve(MonthlyReserveEntity(yearMonth = "2026-12", reserveCents = 150_000L))
        assertEquals(150_000L, dao.observeMonthlyReserve("2026-12").first())
        assertEquals(150_000L, dao.getMonthlyReserve("2026-12"))
        assertEquals(null, dao.observeMonthlyReserve("2027-01").first())
        dao.upsertMonthlyReserve(MonthlyReserveEntity(yearMonth = "2026-12", reserveCents = 50_000L))
        dao.upsertMonthlyReserve(MonthlyReserveEntity(yearMonth = "2027-01", reserveCents = 20_000L))
        assertEquals(50_000L, dao.observeMonthlyReserve("2026-12").first())
        assertEquals(20_000L, dao.observeMonthlyReserve("2027-01").first())
    }
}
