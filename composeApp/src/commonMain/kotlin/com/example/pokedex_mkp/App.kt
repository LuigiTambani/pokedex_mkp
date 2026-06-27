package com.example.pokedex_mkp

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.navigation.compose.*
import com.example.pokedex_mkp.ui.*
import com.example.pokedex_mkp.data.PokemonMock
import com.example.pokedex_mkp.data.TeamManager

@Composable
fun App() {

    val navController = rememberNavController()
    val pokemons = PokemonMock.pokedex

    MaterialTheme {

        NavHost(
            navController = navController,
            startDestination = "home"
        ) {

            // HOME
            composable("home") {
                HomeScreen(
                    onPokedexClick = {
                        navController.navigate("pokedex")
                    },
                    onTeamClick = {
                        navController.navigate("team")
                    }
                )
            }

            // POKEDEX
            composable("pokedex") {
                PokedexGridScreen(
                    pokemons = pokemons,
                    onPokemonClick = { id ->
                        navController.navigate("detail/$id")
                    }
                )
            }

            // DETAIL
            composable("detail/{id}") { backStackEntry ->

                val id = backStackEntry.arguments?.getString("id")?.toInt()

                val pokemon = pokemons.find { it.id == id }

                if (pokemon != null) {
                    PokemonDetailScreen(pokemon = pokemon)
                }
            }

            // TEAM
            composable("team") {
                TeamScreen(
                    onPokemonClick = { id ->
                        navController.navigate("teamDetail/$id")
                    }
                )
            }

            // TEAM DETAIL
            composable("teamDetail/{id}") { backStackEntry ->

                val id = backStackEntry.arguments?.getString("id")?.toInt()
                val capturedPokemon = id?.let { TeamManager.findByPokemonId(it) }

                if (capturedPokemon != null) {
                    TeamDetailScreen(capturedPokemon = capturedPokemon)
                }
            }
        }
    }
}
