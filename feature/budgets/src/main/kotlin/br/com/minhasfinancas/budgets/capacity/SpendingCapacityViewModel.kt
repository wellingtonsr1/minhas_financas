package br.com.minhasfinancas.budgets.capacity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.minhasfinancas.domain.model.SpendingCapacity
import br.com.minhasfinancas.domain.usecase.GetSpendingCapacity
import br.com.minhasfinancas.domain.usecase.SetMonthlyReserve
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SpendingCapacityUiState(
    val capacity: SpendingCapacity? = null,
    val errorMessage: String? = null,
    val reserveSaved: Boolean = false,
)

@HiltViewModel
class SpendingCapacityViewModel @Inject constructor(
    getSpendingCapacity: GetSpendingCapacity,
    private val setMonthlyReserve: SetMonthlyReserve,
) : ViewModel() {

    private data class ActionState(
        val errorMessage: String? = null,
        val reserveSaved: Boolean = false,
    )

    private val actionState = MutableStateFlow(ActionState())

    val uiState: StateFlow<SpendingCapacityUiState> = combine(
        getSpendingCapacity(),
        actionState,
    ) { capacity, action ->
        SpendingCapacityUiState(
            capacity = capacity,
            errorMessage = action.errorMessage,
            reserveSaved = action.reserveSaved,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SpendingCapacityUiState(),
    )

    fun saveReserve(text: String) {
        val cents = parseCents(text)
        if (cents == null || cents < 0L) {
            actionState.value = ActionState(errorMessage = "Informe um valor de reserva válido.")
            return
        }
        viewModelScope.launch {
            setMonthlyReserve(cents).fold(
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
