package br.com.minhasfinancas.budgets.form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.minhasfinancas.domain.model.Budget
import br.com.minhasfinancas.domain.model.BudgetCategoryLimitDraft
import br.com.minhasfinancas.domain.model.BudgetDraft
import br.com.minhasfinancas.domain.model.BudgetPeriodType
import br.com.minhasfinancas.domain.model.Category
import br.com.minhasfinancas.domain.model.CategoryStatus
import br.com.minhasfinancas.domain.model.CategoryType
import br.com.minhasfinancas.domain.repository.BudgetRepository
import br.com.minhasfinancas.domain.repository.CategoryRepository
import br.com.minhasfinancas.domain.usecase.CreateBudget
import br.com.minhasfinancas.domain.usecase.UpdateBudget
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class BudgetFormUiState(
    val isEditing: Boolean = false,
    val name: String = "",
    val periodType: BudgetPeriodType = BudgetPeriodType.MONTHLY,
    val startDateText: String = "",
    val endDateText: String = "",
    val totalLimitText: String = "",
    val notes: String = "",
    val categories: List<Category> = emptyList(),
    val limits: Map<Long, String> = emptyMap(),
    val errorMessage: String? = null,
    val isSaving: Boolean = false,
    val savedSuccess: Boolean = false,
)

@HiltViewModel
class BudgetFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val budgetRepository: BudgetRepository,
    categoryRepository: CategoryRepository,
    private val createBudget: CreateBudget,
    private val updateBudget: UpdateBudget,
) : ViewModel() {

    private val budgetId: Long? = savedStateHandle.get<Long>("budgetId")?.takeIf { it > 0 }

    private val formState = MutableStateFlow(BudgetFormUiState(isEditing = budgetId != null))

    val uiState: StateFlow<BudgetFormUiState> = combine(
        formState,
        categoryRepository.observeAll(type = CategoryType.EXPENSE, status = CategoryStatus.ACTIVE),
    ) { form, categories ->
        form.copy(categories = categories)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BudgetFormUiState(),
    )

    init {
        if (budgetId != null) {
            viewModelScope.launch {
                budgetRepository.get(budgetId)?.let { b ->
                    val limits = budgetRepository.getLimits(budgetId)
                    val limitMap = limits.associate { it.categoryId to (it.limitCents / 100.0).toString().replace('.', ',') }
                    val fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy")
                    formState.update {
                        it.copy(
                            name = b.name,
                            periodType = b.periodType,
                            startDateText = LocalDate.ofEpochDay(b.startEpochDay).format(fmt),
                            endDateText = LocalDate.ofEpochDay(b.endEpochDay).format(fmt),
                            totalLimitText = (b.totalLimitCents / 100.0).toString().replace('.', ','),
                            notes = b.notes.orEmpty(),
                            limits = limitMap,
                        )
                    }
                }
            }
        } else {
            // default dates for monthly
            applyPeriodDefaults(BudgetPeriodType.MONTHLY)
        }
    }

    fun setName(v: String) = formState.update { it.copy(name = v, errorMessage = null) }
    fun setPeriodType(v: BudgetPeriodType) {
        formState.update { it.copy(periodType = v, errorMessage = null) }
        applyPeriodDefaults(v)
    }
    fun setStartDate(v: String) = formState.update { it.copy(startDateText = v, errorMessage = null) }
    fun setEndDate(v: String) = formState.update { it.copy(endDateText = v, errorMessage = null) }
    fun setTotalLimit(v: String) = formState.update { it.copy(totalLimitText = v, errorMessage = null) }
    fun setNotes(v: String) = formState.update { it.copy(notes = v, errorMessage = null) }
    fun setLimit(categoryId: Long, v: String) = formState.update { it.copy(limits = it.limits + (categoryId to v), errorMessage = null) }

    private fun applyPeriodDefaults(type: BudgetPeriodType) {
        val today = LocalDate.now()
        val fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val (start, end) = when (type) {
            BudgetPeriodType.MONTHLY -> {
                val s = today.withDayOfMonth(1)
                val e = today.withDayOfMonth(today.lengthOfMonth())
                s to e
            }
            BudgetPeriodType.WEEKLY -> {
                val s = today.minusDays((today.dayOfWeek.value - 1).toLong())
                val e = s.plusDays(6)
                s to e
            }
            BudgetPeriodType.CUSTOM -> today to today
        }
        formState.update { it.copy(startDateText = start.format(fmt), endDateText = end.format(fmt)) }
    }

    private fun parseDate(text: String): LocalDate? = runCatching {
        LocalDate.parse(text, DateTimeFormatter.ofPattern("dd/MM/yyyy"))
    }.getOrNull()

    private fun parseCents(text: String): Long? {
        val normalized = text.trim().replace(".", "").replace(",", ".")
        val value = normalized.toBigDecimalOrNull() ?: return null
        return value.movePointRight(2).toLong()
    }

    fun save() {
        val s = uiState.value
        val name = s.name.trim()
        if (name.isBlank()) {
            formState.update { it.copy(errorMessage = "Informe o nome do orçamento.") }
            return
        }
        val start = parseDate(s.startDateText)
        val end = parseDate(s.endDateText)
        if (start == null || end == null || start.isAfter(end)) {
            formState.update { it.copy(errorMessage = "Informe um período válido (início <= fim).") }
            return
        }
        val total = parseCents(s.totalLimitText)
        if (total == null || total <= 0) {
            formState.update { it.copy(errorMessage = "Informe um valor total válido maior que zero.") }
            return
        }

        val limits = s.limits.mapNotNull { (catId, text) ->
            val cents = parseCents(text) ?: return@mapNotNull null
            if (cents <= 0) return@mapNotNull null
            BudgetCategoryLimitDraft(categoryId = catId, limitCents = cents)
        }

        val draft = BudgetDraft(
            name = name,
            periodType = s.periodType,
            startEpochDay = start.toEpochDay(),
            endEpochDay = end.toEpochDay(),
            totalLimitCents = total,
            notes = s.notes.ifBlank { null },
            limits = limits,
        )

        viewModelScope.launch {
            formState.update { it.copy(isSaving = true, errorMessage = null) }
            runCatching {
                if (budgetId != null) updateBudget(budgetId, draft) else createBudget(draft)
            }.onSuccess {
                formState.update { it.copy(isSaving = false, savedSuccess = true) }
            }.onFailure { e ->
                formState.update { it.copy(isSaving = false, errorMessage = e.message ?: "Erro ao salvar.") }
            }
        }
    }
}