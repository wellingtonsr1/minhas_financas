package br.com.minhasfinancas.accounts.history

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.minhasfinancas.domain.error.DomainError
import br.com.minhasfinancas.domain.model.LedgerEntry
import br.com.minhasfinancas.domain.model.LedgerEntryKind
import br.com.minhasfinancas.domain.repository.AccountRepository
import br.com.minhasfinancas.domain.repository.LedgerRepository
import br.com.minhasfinancas.domain.repository.TransferRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class HistoryKindFilter { ALL, IN, OUT }

enum class HistoryPeriod { ALL, LAST_30_DAYS, THIS_MONTH }

data class LedgerEntryDetail(
    val entry: LedgerEntry,
    val relatedAccountName: String? = null,
)

data class AccountHistoryUiState(
    val loading: Boolean = true,
    val entries: List<LedgerEntry> = emptyList(),
    val kindFilter: HistoryKindFilter = HistoryKindFilter.ALL,
    val period: HistoryPeriod = HistoryPeriod.ALL,
    val error: DomainError? = null,
    val detail: LedgerEntryDetail? = null,
)

@HiltViewModel
class AccountHistoryViewModel @Inject constructor(
    private val ledgerRepository: LedgerRepository,
    private val transferRepository: TransferRepository,
    private val accountRepository: AccountRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val accountId: Long = savedStateHandle.get<Long>(ARG_ID) ?: 0L
    private val kindFilter = MutableStateFlow(HistoryKindFilter.ALL)
    private val period = MutableStateFlow(HistoryPeriod.ALL)
    private val error = MutableStateFlow<DomainError?>(null)
    private val detail = MutableStateFlow<LedgerEntryDetail?>(null)

    val state: StateFlow<AccountHistoryUiState> = combine(
        ledgerRepository.observeEntries(accountId).catch { cause ->
            error.value = DomainError.Storage(cause)
            emit(emptyList())
        },
        combine(kindFilter, period, detail) { kind, selectedPeriod, detailValue ->
            Triple(kind, selectedPeriod, detailValue)
        },
        error,
    ) { entries, filters, currentError ->
        val (kind, selectedPeriod, detailValue) = filters
        val filtered = entries
            .filter { matchesKind(it, kind) }
            .filter { inPeriod(it, selectedPeriod) }
        AccountHistoryUiState(
            loading = false,
            entries = filtered,
            kindFilter = kind,
            period = selectedPeriod,
            error = currentError,
            detail = detailValue,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AccountHistoryUiState(),
    )

    fun onKindFilter(value: HistoryKindFilter) {
        kindFilter.value = value
    }

    fun onPeriod(value: HistoryPeriod) {
        period.value = value
    }

    fun onEntrySelected(entry: LedgerEntry) {
        detail.value = LedgerEntryDetail(entry)
        val transferId = entry.transferId ?: return
        viewModelScope.launch {
            val transfer = transferRepository.get(transferId) ?: return@launch
            val otherId = if (entry.kind == LedgerEntryKind.TRANSFER_OUT) {
                transfer.toAccountId
            } else {
                transfer.fromAccountId
            }
            val other = accountRepository.get(otherId)
            detail.value = LedgerEntryDetail(entry, other?.name)
        }
    }

    fun dismissDetail() {
        detail.value = null
    }

    private fun matchesKind(entry: LedgerEntry, filter: HistoryKindFilter): Boolean = when (filter) {
        HistoryKindFilter.ALL -> true
        HistoryKindFilter.IN -> entry.kind == LedgerEntryKind.INCOME || entry.kind == LedgerEntryKind.TRANSFER_IN
        HistoryKindFilter.OUT -> entry.kind == LedgerEntryKind.EXPENSE || entry.kind == LedgerEntryKind.TRANSFER_OUT
    }

    private fun inPeriod(entry: LedgerEntry, selected: HistoryPeriod): Boolean {
        val today = LocalDate.now()
        return when (selected) {
            HistoryPeriod.ALL -> true
            HistoryPeriod.LAST_30_DAYS -> !entry.date.isBefore(today.minusDays(30))
            HistoryPeriod.THIS_MONTH -> entry.date.year == today.year && entry.date.month == today.month
        }
    }

    companion object {
        const val ARG_ID = "id"
    }
}
