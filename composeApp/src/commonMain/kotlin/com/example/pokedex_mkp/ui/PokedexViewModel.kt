package com.example.pokedex_mkp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokedex_mkp.data.PokemonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PokedexViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<PokedexUiState>(PokedexUiState.Loading)
    val uiState: StateFlow<PokedexUiState> = _uiState.asStateFlow()

    init {
        loadPokemons()
    }

    fun loadPokemons() {
        viewModelScope.launch {
            _uiState.value = PokedexUiState.Loading

            try {
                val pokemons = PokemonRepository.getPokemons()
                _uiState.value = PokedexUiState.Success(pokemons)
            } catch (_: Exception) {
                _uiState.value = PokedexUiState.Error(
                    message = "Nao foi possivel carregar os Pokemon. Verifique sua internet."
                )
            }
        }
    }
}
