package com.example.pokedex_mkp.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pokedex_mkp.data.Pokemon
import com.example.pokedex_mkp.state.UiState

@Composable
fun PokedexGridScreen(
    uiState: UiState<List<Pokemon>>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onLoadMoreClick: () -> Unit,
    onPokemonClick: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Buscar Pokemon") }
        )

        Spacer(modifier = Modifier.height(12.dp))

        when (uiState) {
            UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    CircularProgressIndicator(modifier = Modifier.padding(24.dp))
                }
            }

            is UiState.Error -> {
                Text(uiState.message, color = MaterialTheme.colorScheme.error)
            }

            is UiState.Success -> {
                LazyVerticalGrid(columns = GridCells.Fixed(2)) {
                    items(uiState.data) { pokemon ->
                        PokemonCard(
                            pokemon = pokemon,
                            onPokemonClick = onPokemonClick
                        )
                    }

                    if (searchQuery.isBlank()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Button(
                                onClick = onLoadMoreClick,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp)
                            ) {
                                Text("Carregar mais")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PokemonCard(
    pokemon: Pokemon,
    onPokemonClick: (Int) -> Unit
) {
    Card(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth()
            .clickable { onPokemonClick(pokemon.id) }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(pokemon.name, style = MaterialTheme.typography.titleMedium)
            Text("#${pokemon.id.toString().padStart(3, '0')}")
            Text(pokemon.types.joinToString())
        }
    }
}
