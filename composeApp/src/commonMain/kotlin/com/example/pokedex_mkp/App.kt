package com.example.pokedex_mkp

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import androidx.navigation.toRoute
import com.example.pokedex_mkp.navigation.PokemonDetailRoute
import com.example.pokedex_mkp.repository.AppContainer
import com.example.pokedex_mkp.ui.*
import com.example.pokedex_mkp.viewmodel.PokedexViewModel
import com.example.pokedex_mkp.viewmodel.PokemonDetailViewModel
import com.example.pokedex_mkp.viewmodel.TeamViewModel

@Composable
fun App() {
    remember {
        AppContainer.initialize()
        Unit
    }

    val navController = rememberNavController()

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
                val viewModel = viewModel<PokedexViewModel>()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

                PokedexGridScreen(
                    uiState = uiState,
                    searchQuery = searchQuery,
                    onSearchChange = viewModel::onSearchChange,
                    onLoadMoreClick = viewModel::loadNextPage,
                    onPokemonClick = { id ->
                        navController.navigate(PokemonDetailRoute(id))
                    }
                )
            }

            // DETAIL
            composable<PokemonDetailRoute> { backStackEntry ->
                val id = backStackEntry.toRoute<PokemonDetailRoute>().pokemonId
                val viewModel = viewModel<PokemonDetailViewModel>()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val captureLocation by viewModel.captureLocation.collectAsStateWithLifecycle()
                val message by viewModel.message.collectAsStateWithLifecycle()

                LaunchedEffect(id) {
                    viewModel.loadPokemon(id)
                }

                PokemonDetailScreen(
                    uiState = uiState,
                    captureLocation = captureLocation,
                    message = message,
                    onCaptureLocationChange = viewModel::onCaptureLocationChange,
                    onAddToTeamClick = viewModel::addCurrentPokemonToTeam
                )
            }

            // TEAM
            composable("team") {
                val viewModel = viewModel<TeamViewModel>()
                val team by viewModel.team.collectAsStateWithLifecycle()

                TeamScreen(
                    team = team,
                    onRemoveClick = viewModel::removePokemon
                )
            }
        }
    }
}
