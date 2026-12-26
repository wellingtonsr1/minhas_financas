package br.com.minhasfinancas.transactions.form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.minhasfinancas.domain.model.Account
import br.com.minhasfinancas.domain.model.AccountStatus
import br.com.minhasfinancas.domain.model.Category
import br.com.minhasfinancas.domain.model.CategoryStatus
import br.com.minhasfinancas.domain.model.CategoryType
import br.com.minhasfinancas.domain.model.LedgerEntryKind
import br.com.minhasfinancas.domain.model.TransactionStatus
import br.com.minhasfinancas.domain.repository.AccountRepository
import br.com.minhasfinancas.domain.repository.CategoryRepository
import br.com.minhasfinancas.domain.repository.TransactionDraft
import br.com.minhasfinancas.domain.repository.TransactionRepository
import br.com.minhasfinancas.domain.usecase.CreateTransaction
import br.com.minhasfinancas.domain.usecase.UpdateTransaction
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject
import kotlin.math.abs

data class TransactionFormUiState(
    val isEditing: Boolean = false,
    val kind: LedgerEntryKind = LedgerEntryKind.EXPENSE,
    val description: String = "",
    val amountText: String = "",
    val selectedAccountId: Long? = null,
    val selectedCategoryId: Long? = null,
    val date: LocalDate = LocalDate.now(),
    val notes: String = "",
    val isPending: Boolean = false,
    val accounts: List<Account> = emptyList(),
    val categories: List<Category> = emptyList(),
    val errorMessage: String? = null,
    val isSaving: Boolean = false,
    val savedSuccess: Boolean = false,
    val needsFinancialConfirmation: Boolean = false,
)

@HiltViewModel
class TransactionFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val transactionRepository: TransactionRepository,
    private val createTransaction: CreateTransaction,
    private val updateTransaction: UpdateTransaction,
    accountRepository: AccountRepository,
    categoryRepository: CategoryRepository,
) : ViewModel() {

    private val transactionId: Long? = savedStateHandle.get<Long>("transactionId")?.takeIf { it > 0 }
    private val duplicateFromId: Long? = savedStateHandle.get<Long>("duplicateFromId")?.takeIf { it > 0 }

    private var originalAmountCents: Long? = null
    private var originalAccountId: Long? = null
    private var originalKind: LedgerEntryKind? = null
    private var originalStatus: TransactionStatus? = null

    private val formState = MutableStateFlow(TransactionFormUiState(isEditing = transactionId != null))

    val uiState: StateFlow<TransactionFormUiState> = combine(
        formState,
        accountRepository.observeSummaries(),
        categoryRepository.observeAll(),
    ) { form, accountSummaries, allCategories ->
        val activeAccounts = accountSummaries.map { it.account }.filter { it.status == AccountStatus.ACTIVE || it.id == form.selectedAccountId }
        val expectedCatType = if (form.kind == LedgerEntryKind.INCOME) CategoryType.INCOME else CategoryType.EXPENSE
        val validCategories = allCategories.filter {
            it.type == expectedCatType && (it.status == CategoryStatus.ACTIVE || it.id == form.selectedCategoryId)
        }
        form.copy(
            accounts = activeAccounts,
            categories = validCategories,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TransactionFormUiState(),
    )

    init {
        viewModelScope.launch { runCatching { categoryRepository.seedDefaultsIfEmpty() } }
        val sourceId = transactionId ?: duplicateFromId
        if (sourceId != null) {
            viewModelScope.launch {
                transactionRepository.getTransactionById(sourceId)?.let { entry ->
                    val positiveCents = abs(entry.amountCents)
                    if (transactionId != null) {
                        originalAmountCents = positiveCents
                        originalAccountId = entry.accountId
                        originalKind = entry.kind
                        originalStatus = entry.status
                    }
                    formState.update {
                        it.copy(
                            kind = entry.kind,
                            description = entry.description.orEmpty(),
                            amountText = (positiveCents / 100.0).toString().replace('.', ','),
                            selectedAccountId = entry.accountId,
                            selectedCategoryId = entry.categoryId,
                            date = if (transactionId != null) entry.date else LocalDate.now(),
                            notes = entry.notes.orEmpty(),
                            isPending = entry.status == TransactionStatus.PENDING,
                        )
                    }
                }
            }
        }
    }

    fun setKind(kind: LedgerEntryKind) {
        formState.update { it.copy(kind = kind, selectedCategoryId = null, errorMessage = null) }
    }

    fun setDescription(value: String) {
        formState.update { it.copy(description = value, errorMessage = null) }
    }

    fun setAmountText(value: String) {
        formState.update { it.copy(amountText = value, errorMessage = null) }
    }

    fun selectAccount(id: Long) {
        formState.update { it.copy(selectedAccountId = id, errorMessage = null) }
    }

    fun selectCategory(id: Long) {
        formState.update { it.copy(selectedCategoryId = id, errorMessage = null) }
    }

    fun setNotes(value: String) {
        formState.update { it.copy(notes = value, errorMessage = null) }
    }

    fun setPending(value: Boolean) {
        formState.update { it.copy(isPending = value, errorMessage = null) }
    }

    fun dismissConfirmation() {
        formState.update { it.copy(needsFinancialConfirmation = false) }
    }

    fun save(confirmed: Boolean = false) {
        val current = uiState.value
        val cents = parseAmountCents(current.amountText)
        if (cents == null || cents <= 0) {
            formState.update { it.copy(errorMessage = "Informe um valor válido maior que zero.") }
            return
        }
        val accountId = current.selectedAccountId
        if (accountId == null) {
            formState.update { it.copy(errorMessage = "Selecione uma conta.") }
            return
        }
        val categoryId = current.selectedCategoryId
        if (categoryId == null) {
            formState.update { it.copy(errorMessage = "Selecione uma categoria.") }
            return
        }

        val newStatus = if (current.isPending) TransactionStatus.PENDING else TransactionStatus.SETTLED
        if (transactionId != null && !confirmed) {
            val hasFinancialImpact = cents != originalAmountCents ||
                accountId != originalAccountId ||
                current.kind != originalKind ||
                newStatus != originalStatus
            if (hasFinancialImpact) {
                formState.update { it.copy(needsFinancialConfirmation = true) }
                return
            }
        }

        val draft = TransactionDraft(
            kind = current.kind,
            description = current.description,
            amountCents = cents,
            accountId = accountId,
            categoryId = categoryId,
            date = current.date,
            notes = current.notes,
            status = newStatus,
        )

        viewModelScope.launch {
            formState.update { it.copy(isSaving = true, needsFinancialConfirmation = false, errorMessage = null) }
            val result = if (transactionId != null) {
                updateTransaction(transactionId, draft)
            } else {
                createTransaction(draft).map { Unit }
            }
            result.fold(
                onSuccess = { formState.update { it.copy(isSaving = false, savedSuccess = true) } },
                onFailure = { e -> formState.update { it.copy(isSaving = false, errorMessage = e.message ?: "Erro ao salvar.") } },
            )
        }
    }

    private fun parseAmountCents(input: String): Long? {
        val normalized = input.trim().replace(".", "").replace(",", ".")
        val value = normalized.toBigDecimalOrNull() ?: return null
        return value.movePointRight(2).toLong()
    }
}
