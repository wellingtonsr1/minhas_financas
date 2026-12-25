package br.com.minhasfinancas.navigation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.StateFlow

class AppViewModel(
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val currentRoute: StateFlow<String> =
        savedStateHandle.getStateFlow(KEY_CURRENT_ROUTE, AppDestination.PAINEL.route)

    fun onRouteSelected(route: String) {
        savedStateHandle[KEY_CURRENT_ROUTE] = route
    }

    companion object {
        const val KEY_CURRENT_ROUTE = "current_route"
    }
}
