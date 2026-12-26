package br.com.minhasfinancas.cards.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.minhasfinancas.domain.model.CardInvoice
import br.com.minhasfinancas.domain.model.CardPurchase
import br.com.minhasfinancas.domain.model.CardSummary
import br.com.minhasfinancas.domain.repository.CardRepository
import br.com.minhasfinancas.domain.usecase.CancelCardPurchase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CardDetailUiState(
    val summary: CardSummary? = null,
    val invoices: List<CardInvoice> = emptyList(),
    val purchases: List<CardPurchase> = emptyList(),
)

@HiltViewModel
class CardDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    cardRepository: CardRepository,
    private val cancelCardPurchase: CancelCardPurchase,
) : ViewModel() {

    private val cardId: Long = savedStateHandle.get<Long>("cardId") ?: 0L

    val uiState: StateFlow<CardDetailUiState> = combine(
        cardRepository.observeCardById(cardId),
        cardRepository.observeInvoices(cardId),
        cardRepository.observePurchases(cardId),
    ) { summary, invoices, purchases ->
        CardDetailUiState(
            summary = summary,
            invoices = invoices,
            purchases = purchases,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CardDetailUiState(),
    )

    fun cancelPurchase(purchaseId: Long) {
        viewModelScope.launch {
            cancelCardPurchase(purchaseId)
        }
    }
}
