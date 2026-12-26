package br.com.minhasfinancas.budgets.capacity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.minhasfinancas.domain.model.CreditCard
import br.com.minhasfinancas.domain.model.SpendingCapacity
import br.com.minhasfinancas.domain.repository.CardRepository
import br.com.minhasfinancas.domain.usecase.GetSpendingCapacity
import br.com.minhasfinancas.domain.usecase.SetMonthlyReserve
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SpendingCapacityUiState(
    val capacity: SpendingCapacity? = null,
    val cards: List<CreditCard> = emptyList(),
    val errorMessage: String? = null,
    val reserveSaved: Boolean = false,
)

@HiltViewModel
class SpendingCapacityViewModel @Inject constructor(
    getSpendingCapacity: GetSpendingCapacity,
    private val setMonthlyReserve: SetMonthlyReserve,
    cardRepository: CardRepository,
) : ViewModel() {

    private data class ActionState(
        val errorMessage: String? = null,
        val reserveSaved: Boolean = false,
    )

    private val actionState = MutableStateFlow(ActionState())

    private val cardsFlow: StateFlow<List<CreditCard>> = cardRepository.observeCardSummaries()
        .map { summaries ->
            summaries
                .map { it.card }
                .filter { it.status == br.com.minhasfinancas.domain.model.CardStatus.ACTIVE }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val uiState: StateFlow<SpendingCapacityUiState> = combine(
        getSpendingCapacity(),
        cardsFlow,
        actionState,
    ) { capacity, cards, action ->
        SpendingCapacityUiState(
            capacity = capacity,
            cards = cards,
            errorMessage = action.errorMessage,
            reserveSaved = action.reserveSaved,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SpendingCapacityUiState(),
    )

    fun saveReserve(text: String, yearMonth: YearMonth) {
        val cents = parseCents(text)
        if (cents == null || cents < 0L) {
            actionState.value = ActionState(errorMessage = "Informe um valor de reserva válido.")
            return
        }
        viewModelScope.launch {
            setMonthlyReserve(cents, yearMonth).fold(
                onSuccess = { actionState.value = ActionState(reserveSaved = true) },
                onFailure = { e ->
                    actionState.value = ActionState(errorMessage = e.message ?: "Erro ao salvar a reserva.")
                },
            )
        }
    }

    fun dismissMessage() {
        actionState.value = ActionState()
    }

    private fun parseCents(input: String): Long? {
        val normalized = input.trim().replace(".", "").replace(",", ".")
        val value = normalized.toBigDecimalOrNull() ?: return null
        return value.movePointRight(2).toLong()
    }
}
