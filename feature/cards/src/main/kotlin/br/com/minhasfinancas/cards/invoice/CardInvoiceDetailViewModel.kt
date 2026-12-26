package br.com.minhasfinancas.cards.invoice

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.minhasfinancas.domain.model.Account
import br.com.minhasfinancas.domain.model.AccountStatus
import br.com.minhasfinancas.domain.model.CardInstallment
import br.com.minhasfinancas.domain.model.CardInvoice
import br.com.minhasfinancas.domain.model.CardPayment
import br.com.minhasfinancas.domain.repository.AccountRepository
import br.com.minhasfinancas.domain.repository.CardRepository
import br.com.minhasfinancas.domain.usecase.PayCardInvoice
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class CardInvoiceDetailUiState(
    val invoice: CardInvoice? = null,
    val installments: List<CardInstallment> = emptyList(),
    val payments: List<CardPayment> = emptyList(),
    val accounts: List<Account> = emptyList(),
    val errorMessage: String? = null,
)

@HiltViewModel
class CardInvoiceDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    cardRepository: CardRepository,
    accountRepository: AccountRepository,
    private val payCardInvoice: PayCardInvoice,
) : ViewModel() {

    private val invoiceId: Long = savedStateHandle.get<Long>("invoiceId") ?: 0L
    private val errorState = MutableStateFlow<String?>(null)

    val uiState: StateFlow<CardInvoiceDetailUiState> = combine(
        cardRepository.observeInvoiceById(invoiceId),
        cardRepository.observeInvoiceInstallments(invoiceId),
        cardRepository.observeInvoicePayments(invoiceId),
        accountRepository.observeSummaries(),
        errorState,
    ) { invoice, installments, payments, accountSummaries, error ->
        CardInvoiceDetailUiState(
            invoice = invoice,
            installments = installments,
            payments = payments,
            accounts = accountSummaries.map { it.account }.filter { it.status == AccountStatus.ACTIVE },
            errorMessage = error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CardInvoiceDetailUiState(),
    )

    fun pay(accountId: Long, amountCents: Long) {
        viewModelScope.launch {
            errorState.value = null
            payCardInvoice(
                invoiceId = invoiceId,
                accountId = accountId,
                amountCents = amountCents,
                paymentDate = LocalDate.now(),
                notes = null,
            ).onFailure { e ->
                errorState.value = e.message ?: "Erro ao registrar pagamento."
            }
        }
    }
}
