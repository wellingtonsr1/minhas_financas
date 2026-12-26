package br.com.minhasfinancas.categories.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import br.com.minhasfinancas.domain.model.CategoryStatus

@Composable
fun CategoriesListScreen(
    onCreate: () -> Unit = {},
    onOpen: (Long) -> Unit = {},
    viewModel: CategoriesListViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = "Categorias")
        OutlinedTextField(
            value = state.query,
            onValueChange = viewModel::onQueryChange,
            label = { Text("Pesquisar") },
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = state.typeFilter == null,
                onClick = { viewModel.onTypeChange(null) },
                label = { Text("Todos") },
            )
            FilterChip(
                selected = state.typeFilter == br.com.minhasfinancas.domain.model.CategoryType.INCOME,
                onClick = { viewModel.onTypeChange(br.com.minhasfinancas.domain.model.CategoryType.INCOME) },
                label = { Text("Receita") },
            )
            FilterChip(
                selected = state.typeFilter == br.com.minhasfinancas.domain.model.CategoryType.EXPENSE,
                onClick = { viewModel.onTypeChange(br.com.minhasfinancas.domain.model.CategoryType.EXPENSE) },
                label = { Text("Despesa") },
            )
        }
        if (state.categories.isEmpty()) {
            Text(text = "Nenhuma categoria")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.categories, key = { it.id }) { category ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(text = category.name, modifier = Modifier.padding(8.dp))
                        if (category.status == CategoryStatus.ACTIVE) {
                            Button(onClick = { viewModel.archive(category.id) }) {
                                Text("Arquivar")
                            }
                        } else {
                            Button(onClick = { viewModel.reactivate(category.id) }) {
                                Text("Reativar")
                            }
                        }
                    }
                }
            }
        }
    }
}