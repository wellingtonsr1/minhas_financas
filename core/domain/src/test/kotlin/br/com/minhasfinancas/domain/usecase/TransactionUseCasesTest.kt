package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.model.Account
import br.com.minhasfinancas.domain.model.AccountDraft
import br.com.minhasfinancas.domain.model.AccountStatus
import br.com.minhasfinancas.domain.model.AccountSummary
import br.com.minhasfinancas.domain.model.AccountType
import br.com.minhasfinancas.domain.model.Category
import br.com.minhasfinancas.domain.model.CategoryStatus
import br.com.minhasfinancas.domain.model.CategoryType
import br.com.minhasfinancas.domain.model.LedgerEntry
import br.com.minhasfinancas.domain.model.LedgerEntryKind
import br.com.minhasfinancas.domain.model.TransactionStatus
import br.com.minhasfinancas.domain.model.Transfer
import br.com.minhasfinancas.domain.repository.AccountRepository
import br.com.minhasfinancas.domain.repository.CategoryRepository
import br.com.minhasfinancas.domain.repository.TransactionDraft
import br.com.minhasfinancas.domain.repository.TransactionFilter
import br.com.minhasfinancas.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class TransactionUseCasesTest {

    private val activeAccount = Account(
        id = 1L,
        name = "Carteira",
        type = AccountType.CASH,
        institution = null,
        initialBalanceCents = 0L,
        initialBalanceDate = LocalDate.now(),
        colorArgb = 0xFF000000,
        iconKey = "wallet",
        description = null,
        status = AccountStatus.ACTIVE,
        createdAt = 1L,
        archivedAt = null,
    )

    private val archivedAccount = activeAccount.copy(id = 2L, status = AccountStatus.ARCHIVED)

    private val incomeCategory = Category(
        id = 10L,
        name = "Salário",
        type = CategoryType.INCOME,
        parentId = null,
        colorArgb = 0xFF00FF00.toInt(),
        iconKey = "work",
        status = CategoryStatus.ACTIVE,
        sortOrder = 0,
        createdAt = 1L,
        archivedAt = null,
    )

    private val expenseCategory = incomeCategory.copy(
        id = 11L,
        name = "Alimentação",
        type = CategoryType.EXPENSE,
    )

    private val fakeAccountRepo = object : AccountRepository {
        override fun observeSummaries(): Flow<List<AccountSummary>> = flowOf(emptyList())
        override fun observeAccount(id: Long): Flow<Account?> = flowOf(null)
        override suspend fun get(id: Long): Account? = when (id) {
            1L -> activeAccount
            2L -> archivedAccount
            else -> null
        }
        override suspend fun create(draft: AccountDraft): Long = 1L
        override suspend fun update(id: Long, draft: AccountDraft) {}
        override suspend fun archive(id: Long) {}
        override suspend fun reactivate(id: Long) {}
        override suspend fun existsDuplicate(name: String, institution: String?, excludeId: Long?): Boolean = false
    }

    private val fakeCategoryRepo = object : CategoryRepository {
        override fun observeAll(type: CategoryType?, status: CategoryStatus?): Flow<List<Category>> = flowOf(emptyList())
        override fun observeById(id: Long): Flow<Category?> = flowOf(null)
        override fun observeChildren(parentId: Long): Flow<List<Category>> = flowOf(emptyList())
        override suspend fun get(id: Long): Category? = when (id) {
            10L -> incomeCategory
            11L -> expenseCategory
            else -> null
        }
        override suspend fun create(category: Category): Long = 1L
        override suspend fun update(category: Category) {}
        override suspend fun archive(id: Long) {}
        override suspend fun reactivate(id: Long) {}
        override suspend fun existsDuplicate(name: String, type: CategoryType, parentId: Long?, excludeId: Long?): Boolean = false
        override suspend fun seedDefaultsIfEmpty() {}
    }

    private val cancelledEntry = LedgerEntry(
        id = 99L,
        accountId = 1L,
        kind = LedgerEntryKind.EXPENSE,
        amountCents = -5000L,
        date = LocalDate.now(),
        description = "Cancelada",
        transferId = null,
        createdAt = 1L,
        categoryId = 11L,
        status = TransactionStatus.CANCELLED,
    )

    private val fakeTxRepo = object : TransactionRepository {
        override fun observeTransactions(filter: TransactionFilter): Flow<List<LedgerEntry>> = flowOf(emptyList())
        override fun observeTransactionById(id: Long): Flow<LedgerEntry?> = flowOf(null)
        override suspend fun getTransactionById(id: Long): LedgerEntry? = if (id == 99L) cancelledEntry else null
        override suspend fun createTransaction(draft: TransactionDraft): Long = 100L
        override suspend fun updateTransaction(id: Long, draft: TransactionDraft) {}
        override suspend fun cancelTransaction(id: Long) {}
        override fun observeTransferById(transferId: Long): Flow<Transfer?> = flowOf(null)
        override suspend fun updateTransfer(
            transferId: Long,
            fromAccountId: Long,
            toAccountId: Long,
            amountCents: Long,
            date: LocalDate,
            description: String?,
            notes: String?,
        ) {}
        override suspend fun cancelTransfer(transferId: Long) {}
    }

    @Test
    fun createTransaction_validIncome_succeeds() = runBlocking {
        val useCase = CreateTransaction(fakeTxRepo, fakeAccountRepo, fakeCategoryRepo)
        val result = useCase(
            TransactionDraft(
                kind = LedgerEntryKind.INCOME,
                description = "Salário",
                amountCents = 500000L,
                accountId = 1L,
                categoryId = 10L,
                date = LocalDate.now(),
            ),
        )
        assertTrue(result.isSuccess)
    }

    @Test
    fun createTransaction_incompatibleCategory_fails() = runBlocking {
        val useCase = CreateTransaction(fakeTxRepo, fakeAccountRepo, fakeCategoryRepo)
        val result = useCase(
            TransactionDraft(
                kind = LedgerEntryKind.EXPENSE,
                description = "Almoço",
                amountCents = 3500L,
                accountId = 1L,
                categoryId = 10L, // INCOME category for EXPENSE
                date = LocalDate.now(),
            ),
        )
        assertTrue(result.isFailure)
    }

    @Test
    fun createTransaction_archivedAccount_fails() = runBlocking {
        val useCase = CreateTransaction(fakeTxRepo, fakeAccountRepo, fakeCategoryRepo)
        val result = useCase(
            TransactionDraft(
                kind = LedgerEntryKind.EXPENSE,
                description = "Café",
                amountCents = 800L,
                accountId = 2L,
                categoryId = 11L,
                date = LocalDate.now(),
            ),
        )
        assertTrue(result.isFailure)
    }

    @Test
    fun updateTransaction_cancelledEntry_fails() = runBlocking {
        val useCase = UpdateTransaction(fakeTxRepo, fakeAccountRepo, fakeCategoryRepo)
        val result = useCase(
            99L,
            TransactionDraft(
                kind = LedgerEntryKind.EXPENSE,
                description = "Editada",
                amountCents = 1000L,
                accountId = 1L,
                categoryId = 11L,
                date = LocalDate.now(),
            ),
        )
        assertTrue(result.isFailure)
    }

    @Test
    fun cancelTransaction_alreadyCancelled_fails() = runBlocking {
        val useCase = CancelTransaction(fakeTxRepo)
        val result = useCase(99L)
        assertTrue(result.isFailure)
    }

    @Test
    fun updateTransfer_sameAccount_fails() = runBlocking {
        val useCase = UpdateTransfer(fakeTxRepo, fakeAccountRepo)
        val result = useCase(
            transferId = 1L,
            fromAccountId = 1L,
            toAccountId = 1L,
            amountCents = 1000L,
            date = LocalDate.now(),
            description = "Teste",
            notes = null,
        )
        assertTrue(result.isFailure)
    }
}
