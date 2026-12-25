package br.com.minhasfinancas.ui.state

import br.com.minhasfinancas.domain.error.DomainError

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Content<T>(val data: T) : UiState<T>
    data object Empty : UiState<Nothing>
    data class Error(val error: DomainError) : UiState<Nothing>
}
