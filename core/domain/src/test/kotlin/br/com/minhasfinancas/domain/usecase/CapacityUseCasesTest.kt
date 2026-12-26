package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.model.LedgerEntry
import br.com.minhasfinancas.domain.model.LedgerEntryKind
import br.com.minhasfinancas.domain.model.SpendingCapacity
import br.com.minhasfinancas.domain.model.TransactionStatus
import br.com.minhasfinancas.domain.model.Transfer
import br.com.minhasfinancas.domain.repository.PlanningRepository
import br.com.minhasfinancas.domain.repository.TransactionDraft
import br.com.minhasfinancas.domain.repository.TransactionFilter
import br.com.minhasfinancas.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.YearMonth

class CapacityUseCasesTest {

    private var savedReserve: Long? = null
    private var savedYearMonth: YearMonth? = null
    private var capacityRequestedFor: LocalDate? = null

    private val fakePlanningRepo = object : PlanningRepository {
        override fun observeMonthlyReserve(yearMonth: YearMonth): Flow<Long> = flowOf(100_000L)
        override suspend fun setMonthlyReserve(yearMonth: YearMonth, monthlyReserveCents: Long) {
            savedYearMonth = yearMonth
            savedReserve = monthlyReserveCents
        }
        override fun observeSpendingCapacity(today: LocalDate): Flow<SpendingCapacity> = flowOf(
            SpendingCapacity(
                monthStartEpochDay = 0L,
                monthEndEpochDay = 30L,
                referenceEpochDay = 10L,
                daysRemaining = 21,
                activeAccountsBalanceCents = 100_000L,
                monthlyReserveCents = 0L,
                pendingIncomeCents = 0L,
                pendingExpenseCents = 0L,
                pendingInvoicesCents = 0L,
                availableCents = 100_000L,
                dailyLimitCents = 4_761L,
                lastDayLimitCents = 4_800L,
                projectedEndBalanceCents = 100_000L,
            ),
        ).also { capacityRequestedFor = today }
    }

    private var settledId: Long? = null
    private var settledOn: LocalDate? = null
    private var entryStatus: TransactionStatus = TransactionStatus.PENDING

    private val fakeTransactionRepo = object : TransactionRepository {
        override fun observeTransactions(filter: TransactionFilter): Flow<List<LedgerEntry>> = flowOf(emptyList())
        override fun observeTransactionById(id: Long): Flow<LedgerEntry?> = flowOf(null)
        override suspend fun getTransactionById(id: Long): LedgerEntry? = LedgerEntry(
            id = id,
            accountId = 1L,
            kind = LedgerEntryKind.EXPENSE,
            amountCents = -10_000L,
            date = LocalDate.of(2026, 12, 20),
            description = "Previsto",
            transferId = null,
            createdAt = 1L,
            status = entryStatus,
        )
        override suspend fun createTransaction(draft: TransactionDraft): Long = 1L
        override suspend fun updateTransaction(id: Long, draft: TransactionDraft) = Unit
        override suspend fun cancelTransaction(id: Long) = Unit
        override suspend fun settleTransaction(id: Long, settledDate: LocalDate) {
            settledId = id
            settledOn = settledDate
        }
        override fun observeTransferById(transferId: Long): Flow<Transfer?> = flowOf(null)
        override suspend fun updateTransfer(
            transferId: Long,
            fromAccountId: Long,
            toAccountId: Long,
            amountCents: Long,
            date: LocalDate,
            description: String?,
            notes: String?,
        ) = Unit
        override suspend fun cancelTransfer(transferId: Long) = Unit
    }

    @Test
    fun setMonthlyReserve_negativeFails() = runBlocking {
        val useCase = SetMonthlyReserve(fakePlanningRepo)
        val result = useCase(-1L)
        assertTrue(result.isFailure)
        assertEquals(null, savedReserve)
    }

    @Test
    fun setMonthlyReserve_validSaves() = runBlocking {
        val useCase = SetMonthlyReserve(fakePlanningRepo)
        val result = useCase(50_000L)
        assertTrue(result.isSuccess)
        assertEquals(50_000L, savedReserve)
    }

    @Test
    fun settleTransaction_pendingSettles() = runBlocking {
        entryStatus = TransactionStatus.PENDING
        val useCase = SettleTransaction(fakeTransactionRepo)
        val result = useCase(9L, LocalDate.of(2026, 12, 26))
        assertTrue(result.isSuccess)
        assertEquals(9L, settledId)
        assertEquals(LocalDate.of(2026, 12, 26), settledOn)
    }

    @Test
    fun settleTransaction_settledFails() = runBlocking {
        entryStatus = TransactionStatus.SETTLED
        val useCase = SettleTransaction(fakeTransactionRepo)
        val result = useCase(9L)
        assertTrue(result.isFailure)
        assertEquals(null, settledId)
    }

    @Test
    fun getSpendingCapacity_returnsRepositoryCapacityForCurrentDate() = runBlocking {
        val useCase = GetSpendingCapacity(fakePlanningRepo)
        val clock = Clock.fixed(Instant.parse("2026-12-10T12:00:00Z"), ZoneOffset.UTC)
        val capacity = useCase(clock).first()
        assertEquals(100_000L, capacity.availableCents)
        assertEquals(4_761L, capacity.dailyLimitCents)
        assertEquals(LocalDate.of(2026, 12, 10), capacityRequestedFor)
    }

    @Test
    fun setMonthlyReserve_forwardsYearMonth() = runBlocking {
        val useCase = SetMonthlyReserve(fakePlanningRepo)
        val result = useCase(25_000L, YearMonth.of(2027, 1))
        assertTrue(result.isSuccess)
        assertEquals(25_000L, savedReserve)
        assertEquals(YearMonth.of(2027, 1), savedYearMonth)
    }
}
