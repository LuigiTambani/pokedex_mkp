package com.example.pokedex_mkp.data

object PokemonMock {

    val pokedex = listOf(

        Pokemon(
            id = 25,
            name = "Pikachu",
            imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/25.png",
            types = listOf("electric"),
            height = 4,
            weight = 60,
            stats = listOf(
                PokemonStat("attack", 55),
                PokemonStat("defense", 40),
                PokemonStat("speed", 90)
            ),
            description = "Um Pokémon elétrico muito ágil."
        ),

        Pokemon(
            id = 133,
            name = "Eevee",
            imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/133.png",
            types = listOf("normal"),
            height = 3,
            weight = 65,
            stats = listOf(
                PokemonStat("attack", 55),
                PokemonStat("defense", 50),
                PokemonStat("speed", 55)
            ),
            description = "Possui potencial evolutivo instável."
        )

    )
}