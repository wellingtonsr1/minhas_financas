package br.com.minhasfinancas.feature

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import br.com.minhasfinancas.R
import br.com.minhasfinancas.ui.component.AppCard
import br.com.minhasfinancas.ui.component.EmptyState
import br.com.minhasfinancas.ui.component.ScreenScaffold
import br.com.minhasfinancas.ui.theme.Dimens

@Composable
fun PainelScreen() {
    FoundationScreen(
        title = stringResource(R.string.nav_painel),
        message = stringResource(R.string.painel_description),
    )
}

@Composable
fun MovimentacoesScreen() {
    FoundationScreen(
        title = stringResource(R.string.nav_movimentacoes),
        message = stringResource(R.string.movimentacoes_description),
    )
}

@Composable
fun ContasScreen() {
    FoundationScreen(
        title = stringResource(R.string.nav_contas),
        message = stringResource(R.string.contas_description),
    )
}

@Composable
fun PlanejamentoScreen() {
    FoundationScreen(
        title = stringResource(R.string.nav_planejamento),
        message = stringResource(R.string.planejamento_description),
    )
}

@Composable
fun MaisScreen() {
    ScreenScaffold(title = stringResource(R.string.nav_mais)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(Dimens.SpaceMd),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm),
        ) {
            FutureModuleCard(title = stringResource(R.string.mais_configuracoes))
            FutureModuleCard(title = stringResource(R.string.mais_seguranca))
            Text(
                text = stringResource(R.string.mais_description),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = Dimens.SpaceSm),
            )
        }
    }
}

@Composable
private fun FutureModuleCard(title: String) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        Text(
            text = stringResource(R.string.mais_disponivel_em_breve),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun FoundationScreen(title: String, message: String) {
    ScreenScaffold(title = title) {
        EmptyState(message = message)
    }
}
