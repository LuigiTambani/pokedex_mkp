package com.example.pokedex_mkp.data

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

data class PokemonStat(
    val name: String,
    val value: Int
)