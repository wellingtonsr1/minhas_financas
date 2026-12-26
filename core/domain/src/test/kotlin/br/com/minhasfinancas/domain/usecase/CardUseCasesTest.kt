package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.model.Account
import br.com.minhasfinancas.domain.model.AccountDraft
import br.com.minhasfinancas.domain.model.AccountStatus
import br.com.minhasfinancas.domain.model.AccountSummary
import br.com.minhasfinancas.domain.model.AccountType
import br.com.minhasfinancas.domain.model.CardBrand
import br.com.minhasfinancas.domain.model.CardInstallment
import br.com.minhasfinancas.domain.model.CardInvoice
import br.com.minhasfinancas.domain.model.CardPayment
import br.com.minhasfinancas.domain.model.CardPurchase
import br.com.minhasfinancas.domain.model.CardStatus
import br.com.minhasfinancas.domain.model.CardSummary
import br.com.minhasfinancas.domain.model.Category
import br.com.minhasfinancas.domain.model.CategoryStatus
import br.com.minhasfinancas.domain.model.CategoryType
import br.com.minhasfinancas.domain.model.CreditCard
import br.com.minhasfinancas.domain.repository.AccountRepository
import br.com.minhasfinancas.domain.repository.CardDraft
import br.com.minhasfinancas.domain.repository.CardPurchaseDraft
import br.com.minhasfinancas.domain.repository.CardRepository
import br.com.minhasfinancas.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CardUseCasesTest {

    private val activeCard = CreditCard(
        id = 1L,
        name = "Nubank",
        institution = "Nu",
        brand = CardBrand.MASTERCARD,
        totalLimitCents = 500000L,
        closingDay = 10,
        dueDay = 17,
        colorArgb = 0xFF8A05BE,
        iconKey = "credit_card",
        description = null,
        status = CardStatus.ACTIVE,
        createdAt = 1L,
    )

    private val archivedCard = activeCard.copy(id = 2L, status = CardStatus.ARCHIVED)

    private val activeAccount = Account(
        id = 1L,
        name = "Conta",
        type = AccountType.CHECKING,
        institution = "Banco",
        initialBalanceCents = 100000L,
        initialBalanceDate = LocalDate.now(),
        colorArgb = 0xFF000000,
        iconKey = "bank",
        description = null,
        status = AccountStatus.ACTIVE,
        createdAt = 1L,
        archivedAt = null,
    )

    private val archivedAccount = activeAccount.copy(id = 2L, status = AccountStatus.ARCHIVED)

    private val expenseCategory = Category(
        id = 10L,
        name = "Compras",
        type = CategoryType.EXPENSE,
        parentId = null,
        colorArgb = 0xFFFF0000.toInt(),
        iconKey = "cart",
        status = CategoryStatus.ACTIVE,
        sortOrder = 0,
        createdAt = 1L,
        archivedAt = null,
    )

    private val incomeCategory = expenseCategory.copy(id = 11L, type = CategoryType.INCOME)

    private val fakeCardRepo = object : CardRepository {
        override fun observeCardSummaries(): Flow<List<CardSummary>> = flowOf(emptyList())
        override fun observeCardById(cardId: Long): Flow<CardSummary?> = flowOf(null)
        override suspend fun getCardById(cardId: Long): CreditCard? = when (cardId) {
            1L -> activeCard
            2L -> archivedCard
            else -> null
        }
        override suspend fun createCard(draft: CardDraft): Long = 1L
        override suspend fun updateCard(cardId: Long, draft: CardDraft) {}
        override suspend fun archiveCard(cardId: Long) {}
        override suspend fun reactivateCard(cardId: Long) {}
        override fun observeInvoices(cardId: Long): Flow<List<CardInvoice>> = flowOf(emptyList())
        override fun observeInvoiceById(invoiceId: Long): Flow<CardInvoice?> = flowOf(null)
        override fun observeInvoiceInstallments(invoiceId: Long): Flow<List<CardInstallment>> = flowOf(emptyList())
        override fun observeInvoicePayments(invoiceId: Long): Flow<List<CardPayment>> = flowOf(emptyList())
        override fun observePurchases(cardId: Long): Flow<List<CardPurchase>> = flowOf(emptyList())
        override suspend fun registerPurchase(draft: CardPurchaseDraft): Long = 10L
        override suspend fun cancelPurchase(purchaseId: Long) {}
        override suspend fun payInvoice(invoiceId: Long, accountId: Long, amountCents: Long, paymentDate: LocalDate, notes: String?): Long = 20L
    }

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
            10L -> expenseCategory
            11L -> incomeCategory
            else -> null
        }
        override suspend fun create(category: Category): Long = 1L
        override suspend fun update(category: Category) {}
        override suspend fun archive(id: Long) {}
        override suspend fun reactivate(id: Long) {}
        override suspend fun existsDuplicate(name: String, type: CategoryType, parentId: Long?, excludeId: Long?): Boolean = false
        override suspend fun seedDefaultsIfEmpty() {}
    }

    @Test
    fun createCard_valid_succeeds() = runBlocking {
        val useCase = CreateCard(fakeCardRepo)
        val result = useCase(
            CardDraft("Nubank", "Nu", CardBrand.MASTERCARD, 500000L, 10, 17, 0xFF000000, "card", null),
        )
        assertTrue(result.isSuccess)
    }

    @Test
    fun registerPurchase_archivedCard_fails() = runBlocking {
        val useCase = RegisterCardPurchase(fakeCardRepo, fakeCategoryRepo)
        val result = useCase(
            CardPurchaseDraft(2L, 10L, "Teste", null, 10000L, 2, LocalDate.now(), null),
        )
        assertTrue(result.isFailure)
    }

    @Test
    fun registerPurchase_incomeCategory_fails() = runBlocking {
        val useCase = RegisterCardPurchase(fakeCardRepo, fakeCategoryRepo)
        val result = useCase(
            CardPurchaseDraft(1L, 11L, "Teste", null, 10000L, 2, LocalDate.now(), null),
        )
        assertTrue(result.isFailure)
    }

    @Test
    fun payInvoice_archivedAccount_fails() = runBlocking {
        val useCase = PayCardInvoice(fakeCardRepo, fakeAccountRepo)
        val result = useCase(1L, 2L, 10000L, LocalDate.now(), null)
        assertTrue(result.isFailure)
    }

    @Test
    fun payInvoice_valid_succeeds() = runBlocking {
        val useCase = PayCardInvoice(fakeCardRepo, fakeAccountRepo)
        val result = useCase(1L, 1L, 10000L, LocalDate.now(), null)
        assertTrue(result.isSuccess)
    }
}
