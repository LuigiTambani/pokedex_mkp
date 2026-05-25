package com.example.pokedex_mkp.data

import kotlinx.serialization.Serializable

@Serializable
data class Pokemon(
    val id: Int,
    val name: String,
    val imageUrl: String,
    val types: List<String>,
    val height: Int,
    val weight: Int,
    val stats: List<PokemonStat>,
    val description: String
)

@Serializable
data class PokemonStat(
    val name: String,
    val value: Int
)

@Serializable
data class TeamPokemon(
    val pokemon: Pokemon,
    val captureLocation: String
)
