package br.com.minhasfinancas.cards.form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.minhasfinancas.domain.model.CardBrand
import br.com.minhasfinancas.domain.repository.CardDraft
import br.com.minhasfinancas.domain.repository.CardRepository
import br.com.minhasfinancas.domain.usecase.CreateCard
import br.com.minhasfinancas.domain.usecase.UpdateCard
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CardFormUiState(
    val isEditing: Boolean = false,
    val name: String = "",
    val institution: String = "",
    val brand: CardBrand = CardBrand.VISA,
    val limitText: String = "",
    val closingDayText: String = "10",
    val dueDayText: String = "17",
    val description: String = "",
    val errorMessage: String? = null,
    val isSaving: Boolean = false,
    val savedSuccess: Boolean = false,
)

@HiltViewModel
class CardFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val cardRepository: CardRepository,
    private val createCard: CreateCard,
    private val updateCard: UpdateCard,
) : ViewModel() {

    private val cardId: Long? = savedStateHandle.get<Long>("cardId")?.takeIf { it > 0 }
    private val _uiState = MutableStateFlow(CardFormUiState(isEditing = cardId != null))
    val uiState: StateFlow<CardFormUiState> = _uiState

    init {
        if (cardId != null) {
            viewModelScope.launch {
                cardRepository.getCardById(cardId)?.let { card ->
                    _uiState.update {
                        it.copy(
                            name = card.name,
                            institution = card.institution,
                            brand = card.brand,
                            limitText = (card.totalLimitCents / 100.0).toString().replace('.', ','),
                            closingDayText = card.closingDay.toString(),
                            dueDayText = card.dueDay.toString(),
                            description = card.description.orEmpty(),
                        )
                    }
                }
            }
        }
    }

    fun setName(v: String) = _uiState.update { it.copy(name = v, errorMessage = null) }
    fun setInstitution(v: String) = _uiState.update { it.copy(institution = v, errorMessage = null) }
    fun setBrand(b: CardBrand) = _uiState.update { it.copy(brand = b, errorMessage = null) }
    fun setLimitText(v: String) = _uiState.update { it.copy(limitText = v, errorMessage = null) }
    fun setClosingDayText(v: String) = _uiState.update { it.copy(closingDayText = v, errorMessage = null) }
    fun setDueDayText(v: String) = _uiState.update { it.copy(dueDayText = v, errorMessage = null) }
    fun setDescription(v: String) = _uiState.update { it.copy(description = v, errorMessage = null) }

    fun save() {
        val s = _uiState.value
        val limitCents = s.limitText.trim().replace(".", "").replace(",", ".").toBigDecimalOrNull()?.movePointRight(2)?.toLong()
        if (limitCents == null || limitCents <= 0) {
            _uiState.update { it.copy(errorMessage = "Informe um limite válido.") }
            return
        }
        val closingDay = s.closingDayText.toIntOrNull() ?: 0
        val dueDay = s.dueDayText.toIntOrNull() ?: 0

        val draft = CardDraft(
            name = s.name,
            institution = s.institution,
            brand = s.brand,
            totalLimitCents = limitCents,
            closingDay = closingDay,
            dueDay = dueDay,
            colorArgb = 0xFF1565C0,
            iconKey = "credit_card",
            description = s.description,
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val result = if (cardId != null) updateCard(cardId, draft) else createCard(draft).map { Unit }
            result.fold(
                onSuccess = { _uiState.update { it.copy(isSaving = false, savedSuccess = true) } },
                onFailure = { e -> _uiState.update { it.copy(isSaving = false, errorMessage = e.message) } },
            )
        }
    }
}
