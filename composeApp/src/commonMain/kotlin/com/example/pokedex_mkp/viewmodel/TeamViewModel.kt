package com.example.pokedex_mkp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokedex_mkp.data.TeamPokemon
import com.example.pokedex_mkp.repository.AppContainer
import com.example.pokedex_mkp.repository.PokemonRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TeamViewModel(
    private val repository: PokemonRepository = AppContainer.pokemonRepository
) : ViewModel() {
    val team: StateFlow<List<TeamPokemon>> = repository.team

    fun removePokemon(id: Int) {
        viewModelScope.launch {
            repository.removeFromTeam(id)
        }
    }
}
