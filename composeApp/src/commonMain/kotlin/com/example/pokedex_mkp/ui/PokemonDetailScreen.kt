package com.example.pokedex_mkp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.pokedex_mkp.data.Pokemon
import com.example.pokedex_mkp.state.UiState

@Composable
fun PokemonDetailScreen(
    uiState: UiState<Pokemon>,
    captureLocation: String,
    message: String?,
    onCaptureLocationChange: (String) -> Unit,
    onAddToTeamClick: () -> Unit
) {
    when (uiState) {
        UiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize()) {
                CircularProgressIndicator(modifier = Modifier.padding(24.dp))
            }
        }

        is UiState.Error -> {
            Text(
                text = uiState.message,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(16.dp)
            )
        }

        is UiState.Success -> {
            PokemonDetailContent(
                pokemon = uiState.data,
                captureLocation = captureLocation,
                message = message,
                onCaptureLocationChange = onCaptureLocationChange,
                onAddToTeamClick = onAddToTeamClick
            )
        }
    }
}

@Composable
private fun PokemonDetailContent(
    pokemon: Pokemon,
    captureLocation: String,
    message: String?,
    onCaptureLocationChange: (String) -> Unit,
    onAddToTeamClick: () -> Unit
) {
    Column(modifier = Modifier.padding(16.dp)) {

        AsyncImage(
            model = pokemon.imageUrl,
            contentDescription = pokemon.name,
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(pokemon.name, style = MaterialTheme.typography.headlineMedium)

        Text("Tipos: ${pokemon.types.joinToString()}")

        Text("Altura: ${pokemon.height}")
        Text("Peso: ${pokemon.weight}")

        Spacer(modifier = Modifier.height(10.dp))

        Text(pokemon.description)

        Spacer(modifier = Modifier.height(10.dp))

        Text("Stats")

        pokemon.stats.forEach {
            Text(it.name)
            LinearProgressIndicator(progress = { it.value / 100f })
            Spacer(modifier = Modifier.height(6.dp))
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = captureLocation,
            onValueChange = onCaptureLocationChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Local de captura") }
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(onClick = onAddToTeamClick) {
            Text("Adicionar ao Time")
        }

        if (message != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(message)
        }
    }
}
