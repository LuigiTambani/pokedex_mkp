package com.example.pokedex_mkp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokedex_mkp.data.Pokemon
import com.example.pokedex_mkp.repository.AppContainer
import com.example.pokedex_mkp.repository.PokemonRepository
import com.example.pokedex_mkp.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PokemonDetailViewModel(
    private val repository: PokemonRepository = AppContainer.pokemonRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow<UiState<Pokemon>>(UiState.Loading)
    val uiState: StateFlow<UiState<Pokemon>> = _uiState.asStateFlow()

    private val _captureLocation = MutableStateFlow("")
    val captureLocation: StateFlow<String> = _captureLocation.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private var loadedPokemonId: Int? = null

    fun loadPokemon(id: Int) {
        if (loadedPokemonId == id && _uiState.value is UiState.Success) return
        loadedPokemonId = id

        viewModelScope.launch {
            _uiState.value = UiState.Loading
            runCatching { repository.getPokemonDetail(id) }
                .onSuccess { pokemon -> _uiState.value = UiState.Success(pokemon) }
                .onFailure { _uiState.value = UiState.Error("Nao foi possivel carregar os detalhes.") }
        }
    }

    fun onCaptureLocationChange(value: String) {
        _captureLocation.value = value
        _message.value = null
    }

    fun addCurrentPokemonToTeam() {
        val pokemon = (_uiState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val result = repository.addToTeam(pokemon, _captureLocation.value)
            _message.value = result.fold(
                onSuccess = { "Pokemon salvo no time." },
                onFailure = { it.message ?: "Nao foi possivel salvar o Pokemon." }
            )
        }
    }
}
