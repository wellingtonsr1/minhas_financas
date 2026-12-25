package br.com.minhasfinancas.accounts.form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.minhasfinancas.accounts.format.DateFormat
import br.com.minhasfinancas.accounts.format.MoneyFormat
import br.com.minhasfinancas.accounts.ui.AccountColors
import br.com.minhasfinancas.accounts.ui.AccountIcons
import br.com.minhasfinancas.domain.error.DomainError
import br.com.minhasfinancas.domain.error.DomainFailure
import br.com.minhasfinancas.domain.model.AccountDraft
import br.com.minhasfinancas.domain.model.AccountStatus
import br.com.minhasfinancas.domain.model.AccountType
import br.com.minhasfinancas.domain.repository.AccountRepository
import br.com.minhasfinancas.domain.usecase.CreateAccount
import br.com.minhasfinancas.domain.usecase.UpdateAccount
import br.com.minhasfinancas.domain.validation.ValidationError
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class FormField { NAME, INSTITUTION, DESCRIPTION, BALANCE, DATE }

data class AccountFormUiState(
    val editing: Boolean = false,
    val loading: Boolean = false,
    val name: String = "",
    val institution: String = "",
    val balanceText: String = "",
    val dateText: String = DateFormat.format(LocalDate.now()),
    val description: String = "",
    val type: AccountType = AccountType.CHECKING,
    val colorArgb: Long = AccountColors.values.first(),
    val iconKey: String = AccountIcons.WALLET,
    val errors: Set<FormField> = emptySet(),
    val duplicateWarning: Boolean = false,
    val saving: Boolean = false,
    val saved: Boolean = false,
    val archived: Boolean = false,
    val dirty: Boolean = false,
    val error: DomainError? = null,
)

@HiltViewModel
class AccountFormViewModel @Inject constructor(
    private val repository: AccountRepository,
    private val createAccount: CreateAccount,
    private val updateAccount: UpdateAccount,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val accountId: Long? = savedStateHandle.get<Long>(ARG_ID)?.takeIf { it > 0 }

    private val _state = MutableStateFlow(AccountFormUiState(editing = accountId != null))
    val state: StateFlow<AccountFormUiState> = _state.asStateFlow()

    init {
        if (accountId != null) load(accountId)
    }

    private fun load(id: Long) {
        viewModelScope.launch {
            _state.update { it.copy(loading = true) }
            val account = repository.get(id)
            if (account == null) {
                _state.update { it.copy(loading = false, error = DomainError.NotFound) }
                return@launch
            }
            _state.update {
                it.copy(
                    loading = false,
                    name = account.name,
                    institution = account.institution.orEmpty(),
                    balanceText = MoneyFormat.format(account.initialBalanceCents).replace("R$ ", ""),
                    dateText = DateFormat.format(account.initialBalanceDate),
                    description = account.description.orEmpty(),
                    type = account.type,
                    colorArgb = account.colorArgb,
                    iconKey = account.iconKey,
                    archived = account.status == AccountStatus.ARCHIVED,
                    dirty = false,
                )
            }
        }
    }

    fun onNameChange(value: String) = update { it.copy(name = value, duplicateWarning = false) }
    fun onInstitutionChange(value: String) = update { it.copy(institution = value, duplicateWarning = false) }
    fun onBalanceChange(value: String) = update { it.copy(balanceText = value) }
    fun onDateChange(value: String) = update { it.copy(dateText = value) }
    fun onDescriptionChange(value: String) = update { it.copy(description = value) }
    fun onTypeChange(value: AccountType) = update { it.copy(type = value) }
    fun onColorChange(value: Long) = update { it.copy(colorArgb = value) }
    fun onIconChange(value: String) = update { it.copy(iconKey = value) }

    fun save() {
        val current = _state.value
        if (current.saving || current.archived) return
        val errors = mutableSetOf<FormField>()
        val date = DateFormat.parse(current.dateText)
        if (date == null) errors += FormField.DATE
        if (date != null && date.isAfter(LocalDate.now())) errors += FormField.DATE
        val balance = MoneyFormat.parseCents(current.balanceText)
        if (balance == null) errors += FormField.BALANCE

        val draft = AccountDraft(
            name = current.name.trim(),
            type = current.type,
            institution = current.institution.trim().ifEmpty { null },
            initialBalanceCents = balance ?: 0,
            initialBalanceDate = date ?: LocalDate.now(),
            colorArgb = current.colorArgb,
            iconKey = current.iconKey,
            description = current.description.trim().ifEmpty { null },
        )

        viewModelScope.launch {
            _state.update { it.copy(saving = true, errors = errors, error = null) }
            if (errors.isNotEmpty()) {
                _state.update { it.copy(saving = false) }
                return@launch
            }
            val duplicate = repository.existsDuplicate(draft.name, draft.institution, accountId)
            if (duplicate) {
                _state.update { it.copy(duplicateWarning = true) }
            }
            val result = if (accountId == null) {
                createAccount(draft).map { }
            } else {
                updateAccount(accountId, draft)
            }
            result.fold(
                onSuccess = { _state.update { it.copy(saving = false, saved = true) } },
                onFailure = { failure ->
                    val domain = (failure as? DomainFailure)?.error ?: DomainError.Storage(failure)
                    _state.update {
                        it.copy(
                            saving = false,
                            errors = mapErrors(domain),
                            error = domain,
                        )
                    }
                },
            )
        }
    }

    private fun mapErrors(error: DomainError): Set<FormField> {
        if (error !is DomainError.Validation) return emptySet()
        return error.errors.mapNotNullTo(mutableSetOf()) { validation ->
            when (validation) {
                ValidationError.NAME_REQUIRED, ValidationError.NAME_TOO_LONG -> FormField.NAME
                ValidationError.INSTITUTION_TOO_LONG -> FormField.INSTITUTION
                ValidationError.DESCRIPTION_TOO_LONG -> FormField.DESCRIPTION
                ValidationError.INITIAL_DATE_FUTURE -> FormField.DATE
                else -> null
            }
        }
    }

    private fun update(block: (AccountFormUiState) -> AccountFormUiState) {
        _state.update { block(it).copy(dirty = true) }
    }

    companion object {
        const val ARG_ID = "id"
    }
}
