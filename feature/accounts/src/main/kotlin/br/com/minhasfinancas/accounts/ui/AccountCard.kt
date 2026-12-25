package br.com.minhasfinancas.accounts.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.com.minhasfinancas.accounts.R
import br.com.minhasfinancas.accounts.format.MoneyFormat
import br.com.minhasfinancas.domain.model.AccountStatus
import br.com.minhasfinancas.domain.model.AccountSummary
import br.com.minhasfinancas.ui.component.AppCard
import br.com.minhasfinancas.ui.theme.Dimens

@Composable
fun AccountCard(
    summary: AccountSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val account = summary.account
    AppCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("account_card_${account.id}")
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceMd),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(account.colorArgb), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = AccountIcons.icon(account.iconKey),
                    contentDescription = null,
                    tint = Color.White,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = account.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = buildString {
                        append(accountTypeLabel(account.type))
                        account.institution?.takeIf { it.isNotBlank() }?.let {
                            append(" · ")
                            append(it)
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (account.status == AccountStatus.ARCHIVED) {
                    Text(
                        text = stringResource(R.string.accounts_archived_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            Text(
                text = MoneyFormat.format(summary.balanceCents),
                style = MaterialTheme.typography.titleMedium,
                color = if (summary.balanceCents < 0) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )
        }
    }
}
