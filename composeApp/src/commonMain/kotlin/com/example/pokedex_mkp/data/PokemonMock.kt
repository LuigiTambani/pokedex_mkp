package com.example.pokedex_mkp.data

object PokemonMock {

    val pokedex = listOf(
        Pokemon(
            id = 1,
            name = "bulbasaur",
            imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/1.png",
            types = listOf("grass", "poison"),
            height = 7,
            weight = 69,
            stats = listOf(
                PokemonStat("attack", 49),
                PokemonStat("defense", 49),
                PokemonStat("speed", 45)
            ),
            description = "Um Pokemon inicial do tipo planta."
        ),

        Pokemon(
            id = 4,
            name = "charmander",
            imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/4.png",
            types = listOf("fire"),
            height = 6,
            weight = 85,
            stats = listOf(
                PokemonStat("attack", 52),
                PokemonStat("defense", 43),
                PokemonStat("speed", 65)
            ),
            description = "A chama em sua cauda mostra sua energia."
        ),

        Pokemon(
            id = 7,
            name = "squirtle",
            imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/7.png",
            types = listOf("water"),
            height = 5,
            weight = 90,
            stats = listOf(
                PokemonStat("attack", 48),
                PokemonStat("defense", 65),
                PokemonStat("speed", 43)
            ),
            description = "Usa seu casco para se proteger."
        ),

        Pokemon(
            id = 25,
            name = "pikachu",
            imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/25.png",
            types = listOf("electric"),
            height = 4,
            weight = 60,
            stats = listOf(
                PokemonStat("attack", 55),
                PokemonStat("defense", 40),
                PokemonStat("speed", 90)
            ),
            description = "Um Pokemon eletrico muito agil."
        ),

        Pokemon(
            id = 39,
            name = "jigglypuff",
            imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/39.png",
            types = listOf("normal", "fairy"),
            height = 5,
            weight = 55,
            stats = listOf(
                PokemonStat("attack", 45),
                PokemonStat("defense", 20),
                PokemonStat("speed", 20)
            ),
            description = "Canta uma melodia que faz os outros dormirem."
        ),

        Pokemon(
            id = 52,
            name = "meowth",
            imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/52.png",
            types = listOf("normal"),
            height = 4,
            weight = 42,
            stats = listOf(
                PokemonStat("attack", 45),
                PokemonStat("defense", 35),
                PokemonStat("speed", 90)
            ),
            description = "Gosta de objetos brilhantes."
        ),

        Pokemon(
            id = 94,
            name = "gengar",
            imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/94.png",
            types = listOf("ghost", "poison"),
            height = 15,
            weight = 405,
            stats = listOf(
                PokemonStat("attack", 65),
                PokemonStat("defense", 60),
                PokemonStat("speed", 110)
            ),
            description = "Esconde-se nas sombras para surpreender."
        ),

        Pokemon(
            id = 133,
            name = "eevee",
            imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/133.png",
            types = listOf("normal"),
            height = 3,
            weight = 65,
            stats = listOf(
                PokemonStat("attack", 55),
                PokemonStat("defense", 50),
                PokemonStat("speed", 55)
            ),
            description = "Possui potencial evolutivo instavel."
        ),

        Pokemon(
            id = 143,
            name = "snorlax",
            imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/143.png",
            types = listOf("normal"),
            height = 21,
            weight = 4600,
            stats = listOf(
                PokemonStat("attack", 110),
                PokemonStat("defense", 65),
                PokemonStat("speed", 30)
            ),
            description = "Passa boa parte do dia dormindo."
        ),

        Pokemon(
            id = 150,
            name = "mewtwo",
            imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/150.png",
            types = listOf("psychic"),
            height = 20,
            weight = 1220,
            stats = listOf(
                PokemonStat("attack", 110),
                PokemonStat("defense", 90),
                PokemonStat("speed", 130)
            ),
            description = "Um Pokemon psiquico muito poderoso."
        )
    )
}
