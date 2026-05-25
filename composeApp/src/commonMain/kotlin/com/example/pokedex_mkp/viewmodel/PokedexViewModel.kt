package com.example.pokedex_mkp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokedex_mkp.data.Pokemon
import com.example.pokedex_mkp.repository.AppContainer
import com.example.pokedex_mkp.repository.PokemonRepository
import com.example.pokedex_mkp.state.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PokedexViewModel(
    private val repository: PokemonRepository = AppContainer.pokemonRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow<UiState<List<Pokemon>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<Pokemon>>> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private var currentOffset = 0
    private var isLoadingMore = false
    private var searchJob: Job? = null

    init {
        loadInitialPage()
    }

    fun onSearchChange(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _uiState.value = UiState.Loading
            val result = repository.searchByName(query, SEARCH_BASE_LIMIT)
            _uiState.value = UiState.Success(result)
        }
    }

    fun loadNextPage() {
        if (isLoadingMore || _searchQuery.value.isNotBlank()) return

        viewModelScope.launch {
            isLoadingMore = true
            val currentItems = (_uiState.value as? UiState.Success)?.data.orEmpty()
            _uiState.update {
                if (currentItems.isEmpty()) UiState.Loading else UiState.Success(currentItems)
            }

            val result = repository.loadPage(limit = PAGE_SIZE, offset = currentOffset)
            currentOffset = result.size
            _uiState.value = UiState.Success(result)
            isLoadingMore = false
        }
    }

    private fun loadInitialPage() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            runCatching {
                repository.loadPage(limit = PAGE_SIZE, offset = currentOffset)
            }.onSuccess { pokemons ->
                currentOffset = pokemons.size
                _uiState.value = UiState.Success(pokemons)
            }.onFailure {
                _uiState.value = UiState.Error("Nao foi possivel carregar a Pokedex.")
            }
        }
    }

    private companion object {
        const val PAGE_SIZE = 20
        const val SEARCH_BASE_LIMIT = 151
    }
}
