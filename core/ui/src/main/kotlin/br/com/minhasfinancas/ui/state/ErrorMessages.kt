package br.com.minhasfinancas.ui.state

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import br.com.minhasfinancas.domain.error.DomainError
import br.com.minhasfinancas.ui.R

@Composable
fun DomainError.asUserMessage(): String = when (this) {
    DomainError.NotFound -> stringResource(R.string.error_not_found)
    is DomainError.Storage -> stringResource(R.string.error_storage)
    is DomainError.Validation -> stringResource(R.string.error_validation)
    DomainError.Unknown -> stringResource(R.string.error_unknown)
}
