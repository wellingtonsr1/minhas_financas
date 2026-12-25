package br.com.minhasfinancas.accounts.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.minhasfinancas.domain.error.DomainError
import br.com.minhasfinancas.domain.error.DomainFailure
import br.com.minhasfinancas.domain.model.Account
import br.com.minhasfinancas.domain.model.AccountBalance
import br.com.minhasfinancas.domain.model.AccountStatus
import br.com.minhasfinancas.domain.repository.AccountRepository
import br.com.minhasfinancas.domain.repository.LedgerRepository
import br.com.minhasfinancas.domain.usecase.ArchiveAccount
import br.com.minhasfinancas.domain.usecase.ReactivateAccount
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AccountDetailUiState(
    val loading: Boolean = true,
    val account: Account? = null,
    val balance: AccountBalance? = null,
    val error: DomainError? = null,
    val actionDone: Boolean = false,
)

@HiltViewModel
class AccountDetailViewModel @Inject constructor(
    private val accountRepository: AccountRepository,
    ledgerRepository: LedgerRepository,
    private val archiveAccount: ArchiveAccount,
    private val reactivateAccount: ReactivateAccount,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val accountId: Long = savedStateHandle.get<Long>(ARG_ID) ?: 0L

    private val error = MutableStateFlow<DomainError?>(null)
    private val actionDone = MutableStateFlow(false)

    val state: StateFlow<AccountDetailUiState> = combine(
        accountRepository.observeAccount(accountId).catch { cause ->
            error.value = DomainError.Storage(cause)
            emit(null)
        },
        ledgerRepository.observeBalance(accountId).catch { emit(null) },
        error,
        actionDone,
    ) { account, balance, currentError, done ->
        AccountDetailUiState(
            loading = false,
            account = account,
            balance = balance,
            error = currentError ?: if (account == null) DomainError.NotFound else null,
            actionDone = done,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AccountDetailUiState(),
    )

    fun archive() {
        viewModelScope.launch {
            archiveAccount(accountId).fold(
                onSuccess = { actionDone.value = true },
                onFailure = { error.value = it.asDomainError() },
            )
        }
    }

    fun reactivate() {
        viewModelScope.launch {
            reactivateAccount(accountId).fold(
                onSuccess = { actionDone.value = true },
                onFailure = { error.value = it.asDomainError() },
            )
        }
    }

    fun isActive(account: Account): Boolean = account.status == AccountStatus.ACTIVE

    companion object {
        const val ARG_ID = "id"
    }
}

internal fun Throwable.asDomainError(): DomainError =
    (this as? DomainFailure)?.error ?: DomainError.Storage(this)
