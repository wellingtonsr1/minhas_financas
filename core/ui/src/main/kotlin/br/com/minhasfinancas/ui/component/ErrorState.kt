package br.com.minhasfinancas.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import br.com.minhasfinancas.domain.error.DomainError
import br.com.minhasfinancas.ui.R
import br.com.minhasfinancas.ui.state.asUserMessage
import br.com.minhasfinancas.ui.theme.Dimens

@Composable
fun ErrorState(
    modifier: Modifier = Modifier,
    error: DomainError? = null,
    message: String? = null,
    onRetry: (() -> Unit)? = null,
) {
    val text = message ?: error?.asUserMessage() ?: stringResource(R.string.error_unknown)
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Dimens.SpaceLg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(imageVector = Icons.Outlined.ErrorOutline, contentDescription = null)
        Text(
            text = stringResource(R.string.state_error_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = Dimens.SpaceMd),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = Dimens.SpaceSm),
        )
        if (onRetry != null) {
            AppButton(
                text = stringResource(R.string.action_retry),
                onClick = onRetry,
                modifier = Modifier.padding(top = Dimens.SpaceMd),
            )
        }
    }
}
