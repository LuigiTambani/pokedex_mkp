package com.example.pokedex_mkp.ui

import com.example.pokedex_mkp.data.Pokemon

sealed interface PokedexUiState {
    data object Loading : PokedexUiState
    data class Success(val pokemons: List<Pokemon>) : PokedexUiState
    data class Error(val message: String) : PokedexUiState
}
