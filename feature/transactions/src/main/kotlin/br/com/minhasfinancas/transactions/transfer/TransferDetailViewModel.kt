package br.com.minhasfinancas.transactions.transfer

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.minhasfinancas.domain.model.Account
import br.com.minhasfinancas.domain.model.Transfer
import br.com.minhasfinancas.domain.repository.AccountRepository
import br.com.minhasfinancas.domain.repository.TransactionRepository
import br.com.minhasfinancas.domain.usecase.CancelTransfer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TransferDetailUiState(
    val transfer: Transfer? = null,
    val fromAccount: Account? = null,
    val toAccount: Account? = null,
    val cancelledDone: Boolean = false,
    val errorMessage: String? = null,
)

@HiltViewModel
class TransferDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    transactionRepository: TransactionRepository,
    accountRepository: AccountRepository,
    private val cancelTransfer: CancelTransfer,
) : ViewModel() {

    private val transferId: Long = savedStateHandle.get<Long>("transferId") ?: 0L
    private val actionState = MutableStateFlow<Pair<Boolean, String?>>(false to null)

    val uiState: StateFlow<TransferDetailUiState> = combine(
        transactionRepository.observeTransferById(transferId),
        accountRepository.observeSummaries(),
        actionState,
    ) { transfer, accounts, (done, error) ->
        TransferDetailUiState(
            transfer = transfer,
            fromAccount = transfer?.let { t -> accounts.firstOrNull { it.account.id == t.fromAccountId }?.account },
            toAccount = transfer?.let { t -> accounts.firstOrNull { it.account.id == t.toAccountId }?.account },
            cancelledDone = done,
            errorMessage = error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TransferDetailUiState(),
    )

    fun cancel() {
        viewModelScope.launch {
            cancelTransfer(transferId).fold(
                onSuccess = { actionState.value = true to null },
                onFailure = { e -> actionState.value = false to (e.message ?: "Erro ao estornar.") },
            )
        }
    }
}
