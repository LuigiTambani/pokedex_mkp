package com.example.pokedex.data 
 
object PokemonRepository { 
    fun getPokemonList() = listOf( 
        Pokemon(1, "Bulbasaur", "Grass"), 
        Pokemon(4, "Charmander", "Fire"), 
        Pokemon(7, "Squirtle", "Water"), 
        Pokemon(25, "Pikachu", "Electric"), 
        Pokemon(39, "Jigglypuff", "Fairy"), 
        Pokemon(52, "Meowth", "Normal"), 
        Pokemon(133, "Eevee", "Normal"), 
        Pokemon(150, "Mewtwo", "Psychic"), 
        Pokemon(143, "Snorlax", "Normal"), 
        Pokemon(94, "Gengar", "Ghost") 
    ) 
} 
