package br.com.minhasfinancas.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.ui.graphics.vector.ImageVector
import br.com.minhasfinancas.R

enum class AppDestination(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector,
) {
    PAINEL("painel", R.string.nav_painel, Icons.Outlined.Dashboard),
    MOVIMENTACOES("movimentacoes", R.string.nav_movimentacoes, Icons.Outlined.SwapVert),
    CONTAS("contas", R.string.nav_contas, Icons.Outlined.AccountBalanceWallet),
    PLANEJAMENTO("planejamento", R.string.nav_planejamento, Icons.AutoMirrored.Outlined.EventNote),
    MAIS("mais", R.string.nav_mais, Icons.Outlined.MoreHoriz),
}
