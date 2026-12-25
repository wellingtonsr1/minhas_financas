package br.com.minhasfinancas.navigation

import androidx.lifecycle.SavedStateHandle
import org.junit.Assert.assertEquals
import org.junit.Test

class AppViewModelTest {

    @Test
    fun `rota inicial e o Painel`() {
        val viewModel = AppViewModel(SavedStateHandle())
        assertEquals(AppDestination.PAINEL.route, viewModel.currentRoute.value)
    }

    @Test
    fun `selecionar destino atualiza a rota salva`() {
        val viewModel = AppViewModel(SavedStateHandle())
        viewModel.onRouteSelected(AppDestination.CONTAS.route)
        assertEquals(AppDestination.CONTAS.route, viewModel.currentRoute.value)
    }

    @Test
    fun `rota salva e restaurada`() {
        val savedState = SavedStateHandle(mapOf(AppViewModel.KEY_CURRENT_ROUTE to AppDestination.MAIS.route))
        val viewModel = AppViewModel(savedState)
        assertEquals(AppDestination.MAIS.route, viewModel.currentRoute.value)
    }
}
