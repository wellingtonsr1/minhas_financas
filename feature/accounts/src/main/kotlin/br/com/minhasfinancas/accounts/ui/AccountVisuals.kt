package br.com.minhasfinancas.accounts.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Wallet
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import br.com.minhasfinancas.accounts.R
import br.com.minhasfinancas.domain.model.AccountType

object AccountIcons {
    const val WALLET = "wallet"
    const val SAVINGS = "savings"
    const val BANK = "bank"
    const val DIGITAL = "digital"
    const val INVESTMENT = "investment"
    const val CARD = "card"

    val keys = listOf(WALLET, SAVINGS, BANK, DIGITAL, INVESTMENT, CARD)

    fun icon(key: String): ImageVector = when (key) {
        SAVINGS -> Icons.Outlined.Savings
        BANK -> Icons.Outlined.AccountBalance
        DIGITAL -> Icons.Outlined.Payments
        INVESTMENT -> Icons.Outlined.TrendingUp
        CARD -> Icons.Outlined.CreditCard
        else -> Icons.Outlined.Wallet
    }
}

object AccountColors {
    val values = listOf(
        0xFF6750A4,
        0xFF00696D,
        0xFF8B5000,
        0xFF984061,
        0xFF386A20,
        0xFF625B71,
    )
}

@Composable
fun accountTypeLabel(type: AccountType): String = stringResource(
    when (type) {
        AccountType.CHECKING -> R.string.account_type_checking
        AccountType.SAVINGS -> R.string.account_type_savings
        AccountType.CASH -> R.string.account_type_cash
        AccountType.DIGITAL_PAYMENT -> R.string.account_type_digital
        AccountType.INVESTMENT -> R.string.account_type_investment
        AccountType.OTHER -> R.string.account_type_other
    },
)
