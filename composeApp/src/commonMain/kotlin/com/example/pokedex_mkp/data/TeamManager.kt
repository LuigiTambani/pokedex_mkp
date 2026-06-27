package com.example.pokedex_mkp.data

import androidx.compose.runtime.mutableStateListOf

object TeamManager {

    private val _team = mutableStateListOf<CapturedPokemon>()
    val team: List<CapturedPokemon> get() = _team

    fun add(pokemon: Pokemon, capture: CaptureMetadata): Boolean {
        if (_team.size >= 6 || _team.any { it.pokemon.id == pokemon.id }) {
            return false
        }

        val capturedPokemon = CapturedPokemon(pokemon, capture)
        _team.add(capturedPokemon)
        LocalCaptureDatabase.save(capturedPokemon)
        return true
    }

    fun remove(capturedPokemon: CapturedPokemon) {
        _team.remove(capturedPokemon)
        LocalCaptureDatabase.delete(capturedPokemon.pokemon.id)
    }

    fun findByPokemonId(id: Int): CapturedPokemon? {
        return _team.find { it.pokemon.id == id }
    }
}
