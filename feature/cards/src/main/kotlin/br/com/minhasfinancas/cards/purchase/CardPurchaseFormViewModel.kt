package br.com.minhasfinancas.cards.purchase

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.minhasfinancas.domain.model.Category
import br.com.minhasfinancas.domain.model.CategoryStatus
import br.com.minhasfinancas.domain.model.CategoryType
import br.com.minhasfinancas.domain.repository.CardPurchaseDraft
import br.com.minhasfinancas.domain.repository.CategoryRepository
import br.com.minhasfinancas.domain.usecase.RegisterCardPurchase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class CardPurchaseFormUiState(
    val description: String = "",
    val amountText: String = "",
    val installmentsText: String = "1",
    val merchant: String = "",
    val selectedCategoryId: Long? = null,
    val categories: List<Category> = emptyList(),
    val errorMessage: String? = null,
    val isSaving: Boolean = false,
    val savedSuccess: Boolean = false,
)

@HiltViewModel
class CardPurchaseFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    categoryRepository: CategoryRepository,
    private val registerCardPurchase: RegisterCardPurchase,
) : ViewModel() {

    private val cardId: Long = savedStateHandle.get<Long>("cardId") ?: 0L
    private val formState = MutableStateFlow(CardPurchaseFormUiState())

    init {
        viewModelScope.launch { runCatching { categoryRepository.seedDefaultsIfEmpty() } }
    }

    val uiState: StateFlow<CardPurchaseFormUiState> = combine(
        formState,
        categoryRepository.observeAll(type = CategoryType.EXPENSE, status = CategoryStatus.ACTIVE),
    ) { form, categories ->
        form.copy(categories = categories)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CardPurchaseFormUiState(),
    )

    fun setDescription(v: String) = formState.update { it.copy(description = v, errorMessage = null) }
    fun setAmountText(v: String) = formState.update { it.copy(amountText = v, errorMessage = null) }
    fun setInstallmentsText(v: String) = formState.update { it.copy(installmentsText = v, errorMessage = null) }
    fun setMerchant(v: String) = formState.update { it.copy(merchant = v, errorMessage = null) }
    fun selectCategory(id: Long) = formState.update { it.copy(selectedCategoryId = id, errorMessage = null) }

    fun save() {
        val s = uiState.value
        val cents = s.amountText.trim().replace(".", "").replace(",", ".").toBigDecimalOrNull()?.movePointRight(2)?.toLong()
        if (cents == null || cents <= 0) {
            formState.update { it.copy(errorMessage = "Informe um valor válido.") }
            return
        }
        val categoryId = s.selectedCategoryId
        if (categoryId == null) {
            formState.update { it.copy(errorMessage = "Selecione uma categoria.") }
            return
        }
        val installments = s.installmentsText.toIntOrNull() ?: 1

        viewModelScope.launch {
            formState.update { it.copy(isSaving = true, errorMessage = null) }
            registerCardPurchase(
                CardPurchaseDraft(
                    cardId = cardId,
                    categoryId = categoryId,
                    description = s.description,
                    merchant = s.merchant,
                    totalAmountCents = cents,
                    installmentsCount = installments,
                    purchaseDate = LocalDate.now(),
                    notes = null,
                ),
            ).fold(
                onSuccess = { formState.update { it.copy(isSaving = false, savedSuccess = true) } },
                onFailure = { e -> formState.update { it.copy(isSaving = false, errorMessage = e.message) } },
            )
        }
    }
}
