package br.com.minhasfinancas.ui.state

sealed interface FeedbackState {
    data object Success : FeedbackState
    data class Unavailable(val message: String? = null) : FeedbackState
}
