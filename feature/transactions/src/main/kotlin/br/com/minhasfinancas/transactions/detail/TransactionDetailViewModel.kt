package br.com.minhasfinancas.transactions.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.minhasfinancas.domain.model.Account
import br.com.minhasfinancas.domain.model.Category
import br.com.minhasfinancas.domain.model.LedgerEntry
import br.com.minhasfinancas.domain.repository.AccountRepository
import br.com.minhasfinancas.domain.repository.CategoryRepository
import br.com.minhasfinancas.domain.usecase.CancelTransaction
import br.com.minhasfinancas.domain.usecase.GetTransactionDetail
import br.com.minhasfinancas.domain.usecase.SettleTransaction
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TransactionDetailUiState(
    val entry: LedgerEntry? = null,
    val account: Account? = null,
    val category: Category? = null,
    val cancelledDone: Boolean = false,
    val errorMessage: String? = null,
)

@HiltViewModel
class TransactionDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getTransactionDetail: GetTransactionDetail,
    accountRepository: AccountRepository,
    categoryRepository: CategoryRepository,
    private val cancelTransaction: CancelTransaction,
    private val settleTransaction: SettleTransaction,
) : ViewModel() {

    private val transactionId: Long = savedStateHandle.get<Long>("transactionId") ?: 0L
    private val actionState = MutableStateFlow<Pair<Boolean, String?>>(false to null)

    val uiState: StateFlow<TransactionDetailUiState> = combine(
        getTransactionDetail(transactionId),
        accountRepository.observeSummaries(),
        categoryRepository.observeAll(),
        actionState,
    ) { entry, accounts, categories, (done, error) ->
        TransactionDetailUiState(
            entry = entry,
            account = entry?.let { e -> accounts.firstOrNull { it.account.id == e.accountId }?.account },
            category = entry?.categoryId?.let { catId -> categories.firstOrNull { it.id == catId } },
            cancelledDone = done,
            errorMessage = error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TransactionDetailUiState(),
    )

    fun cancel() {
        viewModelScope.launch {
            cancelTransaction(transactionId).fold(
                onSuccess = { actionState.value = true to null },
                onFailure = { e -> actionState.value = false to (e.message ?: "Erro ao cancelar.") },
            )
        }
    }

    fun settle() {
        viewModelScope.launch {
            settleTransaction(transactionId).fold(
                onSuccess = { actionState.value = false to null },
                onFailure = { e -> actionState.value = false to (e.message ?: "Erro ao efetivar.") },
            )
        }
    }
}
