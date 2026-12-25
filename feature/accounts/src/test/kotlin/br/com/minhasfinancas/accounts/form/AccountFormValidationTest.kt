package br.com.minhasfinancas.accounts.form

import androidx.lifecycle.SavedStateHandle
import br.com.minhasfinancas.domain.model.Account
import br.com.minhasfinancas.domain.model.AccountDraft
import br.com.minhasfinancas.domain.model.AccountStatus
import br.com.minhasfinancas.domain.model.AccountSummary
import br.com.minhasfinancas.domain.model.AccountType
import br.com.minhasfinancas.domain.repository.AccountRepository
import br.com.minhasfinancas.domain.usecase.CreateAccount
import br.com.minhasfinancas.domain.usecase.UpdateAccount
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AccountFormValidationTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `nome vazio mostra erro e nao grava`() = runTest(dispatcher) {
        val repository = FakeAccountRepository()
        val viewModel = viewModel(repository)
        viewModel.onNameChange("")
        viewModel.onBalanceChange("10,00")
        viewModel.save()
        advanceUntilIdle()
        assertTrue(FormField.NAME in viewModel.state.value.errors)
        assertEquals(0, repository.created)
    }

    @Test
    fun `valor invalido mostra erro`() = runTest(dispatcher) {
        val viewModel = viewModel(FakeAccountRepository())
        viewModel.onNameChange("Carteira")
        viewModel.onBalanceChange("abc")
        viewModel.save()
        advanceUntilIdle()
        assertTrue(FormField.BALANCE in viewModel.state.value.errors)
    }

    @Test
    fun `data futura mostra erro`() = runTest(dispatcher) {
        val viewModel = viewModel(FakeAccountRepository())
        viewModel.onNameChange("Carteira")
        viewModel.onBalanceChange("10,00")
        viewModel.onDateChange("01/01/2099")
        viewModel.save()
        advanceUntilIdle()
        assertTrue(FormField.DATE in viewModel.state.value.errors)
    }

    @Test
    fun `conta valida e gravada`() = runTest(dispatcher) {
        val repository = FakeAccountRepository()
        val viewModel = viewModel(repository)
        viewModel.onNameChange("Carteira")
        viewModel.onBalanceChange("123,45")
        viewModel.save()
        advanceUntilIdle()
        assertEquals(1, repository.created)
        assertEquals(12_345L, repository.lastDraft?.initialBalanceCents)
        assertTrue(viewModel.state.value.saved)
    }

    @Test
    fun `nome duplicado mostra aviso e permite salvar`() = runTest(dispatcher) {
        val repository = FakeAccountRepository(duplicate = true)
        val viewModel = viewModel(repository)
        viewModel.onNameChange("Carteira")
        viewModel.onBalanceChange("10,00")
        viewModel.save()
        advanceUntilIdle()
        assertTrue(viewModel.state.value.duplicateWarning)
        assertEquals(1, repository.created)
    }

    private fun viewModel(repository: AccountRepository) = AccountFormViewModel(
        repository = repository,
        createAccount = CreateAccount(repository),
        updateAccount = UpdateAccount(repository),
        savedStateHandle = SavedStateHandle(),
    )
}

private class FakeAccountRepository(
    private val duplicate: Boolean = false,
) : AccountRepository {
    var created = 0
    var lastDraft: AccountDraft? = null

    override fun observeSummaries(): Flow<List<AccountSummary>> = flowOf(emptyList())
    override fun observeAccount(id: Long): Flow<Account?> = flowOf(null)
    override suspend fun get(id: Long): Account? = null
    override suspend fun create(draft: AccountDraft): Long {
        created++
        lastDraft = draft
        return created.toLong()
    }
    override suspend fun update(id: Long, draft: AccountDraft) = Unit
    override suspend fun archive(id: Long) = Unit
    override suspend fun reactivate(id: Long) = Unit
    override suspend fun existsDuplicate(name: String, institution: String?, excludeId: Long?): Boolean =
        duplicate
}

internal fun sampleAccount(id: Long = 1, status: AccountStatus = AccountStatus.ACTIVE) = Account(
    id = id,
    name = "Carteira",
    type = AccountType.CASH,
    institution = null,
    initialBalanceCents = 10_000,
    initialBalanceDate = LocalDate.of(2026, 1, 1),
    colorArgb = 0xFF6750A4,
    iconKey = "wallet",
    description = null,
    status = status,
    createdAt = 0,
    archivedAt = null,
)
