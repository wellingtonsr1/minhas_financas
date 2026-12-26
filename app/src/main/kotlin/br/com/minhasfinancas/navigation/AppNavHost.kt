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
import br.com.minhasfinancas.accounts.detail.AccountDetailRoute
import br.com.minhasfinancas.accounts.form.AccountFormRoute
import br.com.minhasfinancas.accounts.history.AccountHistoryRoute
import br.com.minhasfinancas.accounts.list.AccountsListRoute
import br.com.minhasfinancas.accounts.navigation.AccountsRoutes
import br.com.minhasfinancas.accounts.transfer.TransferRoute
import br.com.minhasfinancas.cards.detail.CardDetailScreen
import br.com.minhasfinancas.cards.form.CardFormScreen
import br.com.minhasfinancas.cards.invoice.CardInvoiceDetailScreen
import br.com.minhasfinancas.cards.list.CardsListScreen
import br.com.minhasfinancas.cards.navigation.CardsRoutes
import br.com.minhasfinancas.cards.purchase.CardPurchaseFormScreen
import br.com.minhasfinancas.categories.form.CategoryFormScreen
import br.com.minhasfinancas.categories.list.CategoriesListScreen
import br.com.minhasfinancas.categories.navigation.CategoriesRoutes
import br.com.minhasfinancas.feature.MaisScreen
import br.com.minhasfinancas.feature.PainelScreen
import br.com.minhasfinancas.budgets.capacity.SpendingCapacityScreen
import br.com.minhasfinancas.budgets.comparison.BudgetComparisonScreen
import br.com.minhasfinancas.budgets.detail.BudgetDetailScreen
import br.com.minhasfinancas.budgets.form.BudgetFormScreen
import br.com.minhasfinancas.budgets.list.BudgetsListScreen
import br.com.minhasfinancas.budgets.navigation.BudgetsRoutes
import br.com.minhasfinancas.transactions.detail.TransactionDetailScreen
import br.com.minhasfinancas.transactions.form.TransactionFormScreen
import br.com.minhasfinancas.transactions.list.TransactionsListScreen
import br.com.minhasfinancas.transactions.navigation.TransactionsRoutes
import br.com.minhasfinancas.transactions.transfer.TransferDetailScreen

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
                composable(AppDestination.MOVIMENTACOES.route) {
                    TransactionsListScreen(
                        onNewTransaction = { navController.navigate(TransactionsRoutes.NEW) },
                        onOpenTransaction = { id -> navController.navigate(TransactionsRoutes.detail(id)) },
                        onOpenTransfer = { transferId -> navController.navigate(TransactionsRoutes.transferDetail(transferId)) },
                    )
                }
                composable(TransactionsRoutes.NEW) {
                    TransactionFormScreen(
                        onDone = { navController.popBackStack() },
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(
                    route = TransactionsRoutes.EDIT,
                    arguments = listOf(navArgument("transactionId") { type = NavType.LongType }),
                ) {
                    TransactionFormScreen(
                        onDone = { navController.popBackStack() },
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(
                    route = TransactionsRoutes.DUPLICATE,
                    arguments = listOf(navArgument("duplicateFromId") { type = NavType.LongType }),
                ) {
                    TransactionFormScreen(
                        onDone = { navController.popBackStack() },
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(
                    route = TransactionsRoutes.DETAIL,
                    arguments = listOf(navArgument("transactionId") { type = NavType.LongType }),
                ) {
                    TransactionDetailScreen(
                        onBack = { navController.popBackStack() },
                        onEdit = { id -> navController.navigate(TransactionsRoutes.edit(id)) },
                        onDuplicate = { id -> navController.navigate(TransactionsRoutes.duplicate(id)) },
                    )
                }
                composable(
                    route = TransactionsRoutes.TRANSFER_DETAIL,
                    arguments = listOf(navArgument("transferId") { type = NavType.LongType }),
                ) {
                    TransferDetailScreen(
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(CardsRoutes.LIST) {
                    CardsListScreen(
                        onBack = { navController.popBackStack() },
                        onNewCard = { navController.navigate(CardsRoutes.NEW) },
                        onOpenCard = { cardId -> navController.navigate(CardsRoutes.detail(cardId)) },
                    )
                }
                composable(CardsRoutes.NEW) {
                    CardFormScreen(
                        onDone = { navController.popBackStack() },
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(
                    route = CardsRoutes.EDIT,
                    arguments = listOf(navArgument("cardId") { type = NavType.LongType }),
                ) {
                    CardFormScreen(
                        onDone = { navController.popBackStack() },
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(
                    route = CardsRoutes.DETAIL,
                    arguments = listOf(navArgument("cardId") { type = NavType.LongType }),
                ) {
                    CardDetailScreen(
                        onBack = { navController.popBackStack() },
                        onEditCard = { cardId -> navController.navigate(CardsRoutes.edit(cardId)) },
                        onNewPurchase = { cardId -> navController.navigate(CardsRoutes.purchaseNew(cardId)) },
                        onOpenInvoice = { invoiceId -> navController.navigate(CardsRoutes.invoiceDetail(invoiceId)) },
                    )
                }
                composable(
                    route = CardsRoutes.PURCHASE_NEW,
                    arguments = listOf(navArgument("cardId") { type = NavType.LongType }),
                ) {
                    CardPurchaseFormScreen(
                        onDone = { navController.popBackStack() },
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(
                    route = CardsRoutes.INVOICE_DETAIL,
                    arguments = listOf(navArgument("invoiceId") { type = NavType.LongType }),
                ) {
                    CardInvoiceDetailScreen(
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(AccountsRoutes.LIST) {
                    AccountsListRoute(
                        onCreate = { navController.navigate(AccountsRoutes.NEW) },
                        onOpen = { id -> navController.navigate(AccountsRoutes.detail(id)) },
                    )
                }
                composable(AccountsRoutes.NEW) {
                    AccountFormRoute(
                        onDone = { navController.popBackStack() },
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(
                    route = AccountsRoutes.DETAIL,
                    arguments = listOf(navArgument(AccountsRoutes.ARG_ID) { type = NavType.LongType }),
                ) {
                    AccountDetailRoute(
                        onBack = { navController.popBackStack() },
                        onEdit = { id -> navController.navigate(AccountsRoutes.edit(id)) },
                        onHistory = { id -> navController.navigate(AccountsRoutes.history(id)) },
                        onTransfer = { id -> navController.navigate(AccountsRoutes.transfer(id)) },
                    )
                }
                composable(
                    route = AccountsRoutes.EDIT,
                    arguments = listOf(navArgument(AccountsRoutes.ARG_ID) { type = NavType.LongType }),
                ) {
                    AccountFormRoute(
                        onDone = { navController.popBackStack() },
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(
                    route = AccountsRoutes.HISTORY,
                    arguments = listOf(navArgument(AccountsRoutes.ARG_ID) { type = NavType.LongType }),
                ) {
                    AccountHistoryRoute(onBack = { navController.popBackStack() })
                }
                composable(
                    route = AccountsRoutes.TRANSFER,
                    arguments = listOf(navArgument(AccountsRoutes.ARG_ID) { type = NavType.LongType }),
                ) {
                    TransferRoute(
                        onBack = { navController.popBackStack() },
                        onDone = { navController.popBackStack() },
                    )
                }
                composable(CategoriesRoutes.LIST) {
                    CategoriesListScreen(
                        onCreate = { navController.navigate(CategoriesRoutes.NEW) },
                    )
                }
                composable(CategoriesRoutes.NEW) {
                    CategoryFormScreen(
                        onDone = { navController.popBackStack() },
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(AppDestination.PLANEJAMENTO.route) {
                    BudgetsListScreen(
                        onNewBudget = { navController.navigate(BudgetsRoutes.NEW) },
                        onOpenBudget = { id -> navController.navigate(BudgetsRoutes.detail(id)) },
                        onOpenComparison = { navController.navigate(BudgetsRoutes.COMPARISON) },
                        onOpenCapacity = { navController.navigate(BudgetsRoutes.CAPACITY) },
                    )
                }
                composable(BudgetsRoutes.NEW) {
                    BudgetFormScreen(
                        onDone = { navController.popBackStack() },
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(
                    route = "budgets/edit/{budgetId}",
                    arguments = listOf(navArgument("budgetId") { type = NavType.LongType }),
                ) {
                    BudgetFormScreen(
                        onDone = { navController.popBackStack() },
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(
                    route = "budgets/detail/{budgetId}",
                    arguments = listOf(navArgument("budgetId") { type = NavType.LongType }),
                ) {
                    BudgetDetailScreen(
                        onBack = { navController.popBackStack() },
                        onDuplicate = { newId -> navController.navigate(BudgetsRoutes.detail(newId)) },
                    )
                }
                composable(BudgetsRoutes.COMPARISON) {
                    BudgetComparisonScreen(onBack = { navController.popBackStack() })
                }
                composable(BudgetsRoutes.CAPACITY) {
                    SpendingCapacityScreen(onBack = { navController.popBackStack() })
                }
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
