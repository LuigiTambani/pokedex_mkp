package com.example.pokedex_mkp.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pokedex_mkp.data.Pokemon

@Composable
fun PokedexGridScreen(
    pokemons: List<Pokemon>,
    onPokemonClick: (Int) -> Unit
) {
    LazyVerticalGrid(columns = GridCells.Fixed(2)) {

        items(pokemons) { pokemon ->

            Card(
                modifier = Modifier
                    .padding(8.dp)
                    .clickable { onPokemonClick(pokemon.id) }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {

                    Text(pokemon.name)
                    Text("#${pokemon.id}")
                    Text(pokemon.types.joinToString())
                }
            }
        }
    }
}