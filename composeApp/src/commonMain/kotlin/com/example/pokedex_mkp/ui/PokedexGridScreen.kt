package com.example.pokedex_mkp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.pokedex_mkp.data.Pokemon

@Composable
fun PokedexGridScreen(
    uiState: PokedexUiState,
    onRetryClick: () -> Unit,
    onPokemonClick: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7FB))
            .padding(16.dp)
    ) {
        Text(
            text = "Pokedex",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = when (uiState) {
                is PokedexUiState.Success -> "${uiState.pokemons.size} Pokemon carregados pela API"
                PokedexUiState.Loading -> "Carregando Pokemon..."
                is PokedexUiState.Error -> "Erro ao carregar Pokemon"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF64748B)
        )

        Spacer(modifier = Modifier.height(16.dp))

        when (uiState) {
            PokedexUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is PokedexUiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = uiState.message,
                            color = Color(0xFF64748B)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(onClick = onRetryClick) {
                            Text("Tentar novamente")
                        }
                    }
                }
            }

            is PokedexUiState.Success -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 160.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.pokemons) { pokemon ->
                        PokemonCard(
                            pokemon = pokemon,
                            onClick = { onPokemonClick(pokemon.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PokemonCard(
    pokemon: Pokemon,
    onClick: () -> Unit
) {
    val mainColor = typeColor(pokemon.types.firstOrNull())
    val shape = RoundedCornerShape(18.dp)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clickable(onClick = onClick),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(mainColor.copy(alpha = 0.20f), Color.White)
                    )
                )
                .padding(14.dp)
        ) {
            Text(
                text = pokemon.id.formatPokemonNumber(),
                modifier = Modifier.align(Alignment.TopEnd),
                color = Color(0xFF94A3B8),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )

            AsyncImage(
                model = pokemon.imageUrl,
                contentDescription = pokemon.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .size(112.dp)
            )

            Column(
                modifier = Modifier.align(Alignment.BottomStart)
            ) {
                Text(
                    text = pokemon.name.capitalizePokemonName(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    pokemon.types.forEach { type ->
                        Text(
                            text = type.capitalizePokemonName(),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(typeColor(type).copy(alpha = 0.18f))
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            color = typeColor(type),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

private fun typeColor(type: String?): Color {
    return when (type) {
        "grass" -> Color(0xFF22C55E)
        "fire" -> Color(0xFFF97316)
        "water" -> Color(0xFF0EA5E9)
        "electric" -> Color(0xFFEAB308)
        "poison" -> Color(0xFFA855F7)
        "ghost" -> Color(0xFF6366F1)
        "psychic" -> Color(0xFFEC4899)
        "fairy" -> Color(0xFFF472B6)
        else -> Color(0xFF64748B)
    }
}
