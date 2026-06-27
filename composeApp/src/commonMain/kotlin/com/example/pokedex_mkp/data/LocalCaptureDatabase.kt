package com.example.pokedex_mkp.data

expect object LocalCaptureDatabase {
    fun save(capturedPokemon: CapturedPokemon)
    fun delete(pokemonId: Int)
}
