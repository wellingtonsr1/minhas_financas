package br.com.minhasfinancas.accounts.transfer

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.minhasfinancas.accounts.detail.asDomainError
import br.com.minhasfinancas.accounts.format.DateFormat
import br.com.minhasfinancas.accounts.format.MoneyFormat
import br.com.minhasfinancas.domain.error.DomainError
import br.com.minhasfinancas.domain.model.AccountStatus
import br.com.minhasfinancas.domain.model.AccountSummary
import br.com.minhasfinancas.domain.model.TransferRequest
import br.com.minhasfinancas.domain.repository.AccountRepository
import br.com.minhasfinancas.domain.usecase.CreateTransfer
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TransferUiState(
    val loading: Boolean = true,
    val accounts: List<AccountSummary> = emptyList(),
    val fromId: Long? = null,
    val toId: Long? = null,
    val amountText: String = "",
    val dateText: String = DateFormat.format(LocalDate.now()),
    val description: String = "",
    val sameAccountError: Boolean = false,
    val invalidAmountError: Boolean = false,
    val archivedError: Boolean = false,
    val invalidDateError: Boolean = false,
    val saving: Boolean = false,
    val saved: Boolean = false,
    val error: DomainError? = null,
)

@HiltViewModel
class TransferViewModel @Inject constructor(
    accountRepository: AccountRepository,
    private val createTransfer: CreateTransfer,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val fromId = MutableStateFlow(savedStateHandle.get<Long>(ARG_ID))
    private val toId = MutableStateFlow<Long?>(null)
    private val amountText = MutableStateFlow("")
    private val dateText = MutableStateFlow(DateFormat.format(LocalDate.now()))
    private val description = MutableStateFlow("")
    private val saving = MutableStateFlow(false)
    private val saved = MutableStateFlow(false)
    private val error = MutableStateFlow<DomainError?>(null)
    private val sameAccountError = MutableStateFlow(false)
    private val invalidAmountError = MutableStateFlow(false)
    private val archivedError = MutableStateFlow(false)
    private val invalidDateError = MutableStateFlow(false)

    private data class Fields(
        val fromId: Long?,
        val toId: Long?,
        val amountText: String,
        val dateText: String,
        val description: String,
        val saving: Boolean,
        val saved: Boolean,
        val error: DomainError?,
        val same: Boolean,
        val invalidAmount: Boolean,
        val archived: Boolean,
        val invalidDate: Boolean,
    )

    val state: StateFlow<TransferUiState> = combine(
        accountRepository.observeSummaries(),
        combine(fromId, toId, amountText) { from, to, amount -> Triple(from, to, amount) },
        combine(dateText, description, saving) { date, desc, isSaving -> Triple(date, desc, isSaving) },
        combine(saved, error, sameAccountError) { isSaved, err, same -> Triple(isSaved, err, same) },
        combine(invalidAmountError, archivedError, invalidDateError) { amount, archived, date ->
            Triple(amount, archived, date)
        },
    ) { summaries, basic, meta, status, validation ->
        val (from, to, amount) = basic
        val (date, desc, isSaving) = meta
        val (isSaved, err, same) = status
        val (invalidAmount, archived, invalidDate) = validation
        val active = summaries.filter { it.account.status == AccountStatus.ACTIVE }
        TransferUiState(
            loading = false,
            accounts = active,
            fromId = from,
            toId = to,
            amountText = amount,
            dateText = date,
            description = desc,
            sameAccountError = same,
            invalidAmountError = invalidAmount,
            archivedError = archived,
            invalidDateError = invalidDate,
            saving = isSaving,
            saved = isSaved,
            error = err,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TransferUiState(),
    )

    fun onFromChange(id: Long) {
        fromId.value = id
        sameAccountError.value = false
    }

    fun onToChange(id: Long) {
        toId.value = id
        sameAccountError.value = false
    }

    fun onAmountChange(value: String) {
        amountText.value = value
        invalidAmountError.value = false
    }

    fun onDateChange(value: String) {
        dateText.value = value
        invalidDateError.value = false
    }

    fun onDescriptionChange(value: String) {
        description.value = value
    }

    fun save() {
        val from = fromId.value
        val to = toId.value
        if (from == null || to == null || from == to) {
            sameAccountError.value = true
            return
        }
        val amount = MoneyFormat.parseCents(amountText.value)
        if (amount == null || amount <= 0) {
            invalidAmountError.value = true
            return
        }
        val date = DateFormat.parse(dateText.value)
        if (date == null) {
            invalidDateError.value = true
            return
        }
        viewModelScope.launch {
            saving.value = true
            error.value = null
            val request = TransferRequest(
                fromAccountId = from,
                toAccountId = to,
                amountCents = amount,
                date = date,
                description = description.value.trim().ifEmpty { null },
                requestId = UUID.randomUUID().toString(),
            )
            createTransfer(request).fold(
                onSuccess = {
                    saving.value = false
                    saved.value = true
                },
                onFailure = { failure ->
                    val domain = failure.asDomainError()
                    error.value = domain
                    saving.value = false
                    if (domain is DomainError.Validation) {
                        archivedError.value = domain.errors.any {
                            it == br.com.minhasfinancas.domain.validation.ValidationError.ARCHIVED_ACCOUNT
                        }
                    }
                },
            )
        }
    }

    companion object {
        const val ARG_ID = "id"
    }
}
