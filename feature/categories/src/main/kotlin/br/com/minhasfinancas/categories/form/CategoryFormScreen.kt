package br.com.minhasfinancas.categories.form

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.minhasfinancas.domain.model.CategoryType

@Composable
fun CategoryFormScreen(
    onDone: () -> Unit = {},
    onBack: () -> Unit = {},
    viewModel: CategoryFormViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    if (state.saved) {
        onDone()
    }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = "Nova categoria")
        OutlinedTextField(
            value = state.name,
            onValueChange = viewModel::onNameChange,
            label = { Text("Nome") },
        )
        Row {
            FilterChip(
                selected = state.type == CategoryType.INCOME,
                onClick = { viewModel.onTypeChange(CategoryType.INCOME) },
                label = { Text("Receita") },
            )
            FilterChip(
                selected = state.type == CategoryType.EXPENSE,
                onClick = { viewModel.onTypeChange(CategoryType.EXPENSE) },
                label = { Text("Despesa") },
            )
        }
        state.error?.let { Text(text = it) }
        Button(onClick = viewModel::save, enabled = !state.saving) {
            Text("Salvar")
        }
    }
}