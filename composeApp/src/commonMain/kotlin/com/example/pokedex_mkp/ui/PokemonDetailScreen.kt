package com.example.pokedex_mkp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.pokedex_mkp.data.Pokemon
import com.example.pokedex_mkp.data.TeamManager
import com.example.pokedex_mkp.hardware.HardwareCaptureResult
import com.example.pokedex_mkp.hardware.rememberCaptureHardware
import kotlinx.coroutines.launch

@Composable
fun PokemonDetailScreen(pokemon: Pokemon) {

    val captureHardware = rememberCaptureHardware()
    val scope = rememberCoroutineScope()
    var message by remember { mutableStateOf<String?>(null) }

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

        Button(onClick = {
            scope.launch {
                message = "Abrindo camera e buscando localizacao..."

                when (val result = captureHardware.capture()) {
                    is HardwareCaptureResult.Success -> {
                        val added = TeamManager.add(pokemon, result.metadata)
                        message = if (added) {
                            "Pokemon capturado com foto e GPS."
                        } else {
                            "Este Pokemon ja esta no time ou o time esta cheio."
                        }
                    }

                    is HardwareCaptureResult.PermissionDenied -> {
                        message = result.message
                    }

                    is HardwareCaptureResult.Error -> {
                        message = result.message
                    }
                }
            }
        }) {
            Text("Capturar para o Time")
        }

        message?.let {
            Spacer(modifier = Modifier.height(12.dp))
            Text(it, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
