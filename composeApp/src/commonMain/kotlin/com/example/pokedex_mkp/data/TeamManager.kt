package com.example.pokedex_mkp.data

import androidx.compose.runtime.mutableStateListOf

object TeamManager {

    private val _team = mutableStateListOf<Pokemon>()
    val team: List<Pokemon> get() = _team

    fun add(p: Pokemon) {
        if (_team.size < 6 && _team.none { it.id == p.id }) {
            _team.add(p)
        }
    }

    fun remove(p: Pokemon) {
        _team.remove(p)
    }
}