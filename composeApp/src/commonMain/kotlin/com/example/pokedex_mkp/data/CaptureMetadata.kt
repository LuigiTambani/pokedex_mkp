package com.example.pokedex_mkp.data

data class CaptureMetadata(
    val latitude: Double,
    val longitude: Double,
    val photoPath: String
)

data class CapturedPokemon(
    val pokemon: Pokemon,
    val capture: CaptureMetadata
)
