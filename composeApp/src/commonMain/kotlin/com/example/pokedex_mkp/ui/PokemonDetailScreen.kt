package com.example.pokedex_mkp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.pokedex_mkp.data.Pokemon
import com.example.pokedex_mkp.data.TeamManager

@Composable
fun PokemonDetailScreen(pokemon: Pokemon) {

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
            TeamManager.add(pokemon)
        }) {
            Text("Adicionar ao Time")
        }
    }
}