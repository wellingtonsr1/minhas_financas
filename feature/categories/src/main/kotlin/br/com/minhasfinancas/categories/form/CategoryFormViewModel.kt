package br.com.minhasfinancas.categories.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.minhasfinancas.domain.model.Category
import br.com.minhasfinancas.domain.model.CategoryStatus
import br.com.minhasfinancas.domain.model.CategoryType
import br.com.minhasfinancas.domain.repository.CategoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CategoryFormUiState(
    val id: Long = 0L,
    val name: String = "",
    val type: CategoryType = CategoryType.EXPENSE,
    val colorArgb: Int = 0xFF6750A4.toInt(),
    val iconKey: String = "category",
    val parentId: Long? = null,
    val saving: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false,
)

@HiltViewModel
class CategoryFormViewModel @Inject constructor(
    private val repository: CategoryRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoryFormUiState())
    val uiState: StateFlow<CategoryFormUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) { _uiState.value = _uiState.value.copy(name = value) }
    fun onTypeChange(value: CategoryType) { _uiState.value = _uiState.value.copy(type = value) }
    fun onParentChange(value: Long?) { _uiState.value = _uiState.value.copy(parentId = value) }

    fun load(id: Long) {
        viewModelScope.launch {
            repository.get(id)?.let { c ->
                _uiState.value = CategoryFormUiState(
                    id = c.id,
                    name = c.name,
                    type = c.type,
                    colorArgb = c.colorArgb,
                    iconKey = c.iconKey,
                    parentId = c.parentId,
                )
            }
        }
    }

    fun save() {
        val state = _uiState.value
        if (state.name.isBlank() || state.name.length > 40) {
            _uiState.value = state.copy(error = "Nome inválido")
            return
        }
        viewModelScope.launch {
            if (state.parentId != null) {
                val parent = repository.get(state.parentId)
                if (parent == null || parent.type != state.type) {
                    _uiState.value = state.copy(error = "Categoria pai inválida")
                    return@launch
                }
            }
            _uiState.value = state.copy(saving = true, error = null)
            try {
                val category = Category(
                    id = state.id,
                    name = state.name.trim(),
                    type = state.type,
                    parentId = state.parentId,
                    colorArgb = state.colorArgb,
                    iconKey = state.iconKey,
                    status = CategoryStatus.ACTIVE,
                )
                if (state.id == 0L) repository.create(category) else repository.update(category)
                _uiState.value = _uiState.value.copy(saving = false, saved = true)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(saving = false, error = e.message)
            }
        }
    }
}