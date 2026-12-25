package br.com.minhasfinancas.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.com.minhasfinancas.feature.ContasScreen
import br.com.minhasfinancas.feature.MaisScreen
import br.com.minhasfinancas.feature.MovimentacoesScreen
import br.com.minhasfinancas.feature.PainelScreen
import br.com.minhasfinancas.feature.PlanejamentoScreen

@Composable
fun AppNavHost(
    widthSizeClass: WindowWidthSizeClass,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    appViewModel: AppViewModel = viewModel(),
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppDestination.PAINEL.route
    val isCompact = widthSizeClass == WindowWidthSizeClass.Compact
    val savedRoute by appViewModel.currentRoute.collectAsStateWithLifecycle()
    val isTopLevel = AppDestination.entries.any { it.route == currentRoute }

    BackHandler(enabled = isTopLevel && currentRoute != AppDestination.PAINEL.route) {
        navController.navigate(AppDestination.PAINEL.route) {
            popUpTo(navController.graph.startDestinationId) { inclusive = false }
            launchSingleTop = true
        }
    }

    LaunchedEffect(savedRoute, currentRoute) {
        if (isTopLevel && savedRoute != currentRoute) {
            appViewModel.onRouteSelected(currentRoute)
        }
    }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (isCompact) {
                AdaptiveNavigation(
                    currentRoute = currentRoute,
                    onNavigate = { navigateTo(navController, it) },
                    widthSizeClass = widthSizeClass,
                )
            }
        },
    ) { paddingValues ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            if (!isCompact) {
                AdaptiveNavigation(
                    currentRoute = currentRoute,
                    onNavigate = { navigateTo(navController, it) },
                    widthSizeClass = widthSizeClass,
                )
            }
            NavHost(
                navController = navController,
                startDestination = AppDestination.PAINEL.route,
                modifier = Modifier.weight(1f),
                enterTransition = { fadeIn(animationSpec = tween(150)) },
                exitTransition = { fadeOut(animationSpec = tween(150)) },
                popEnterTransition = { fadeIn(animationSpec = tween(150)) },
                popExitTransition = { fadeOut(animationSpec = tween(150)) },
            ) {
                composable(AppDestination.PAINEL.route) { PainelScreen() }
                composable(AppDestination.MOVIMENTACOES.route) { MovimentacoesScreen() }
                composable(AppDestination.CONTAS.route) { ContasScreen() }
                composable(AppDestination.PLANEJAMENTO.route) { PlanejamentoScreen() }
                composable(AppDestination.MAIS.route) { MaisScreen() }
            }
        }
    }
}

private fun navigateTo(navController: NavHostController, destination: AppDestination) {
    navController.navigate(destination.route) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
