package com.example.pokedex_mkp.repository

import androidx.room.RoomDatabase
import com.example.pokedex_mkp.local.PokedexDatabase
import com.example.pokedex_mkp.local.TeamLocalDataSource
import com.example.pokedex_mkp.local.createPokedexDatabase
import com.example.pokedex_mkp.local.getDatabaseBuilder

object AppContainer {
    private var databaseBuilder: RoomDatabase.Builder<PokedexDatabase>? = null

    fun initialize(builder: RoomDatabase.Builder<PokedexDatabase> = getDatabaseBuilder()) {
        if (databaseBuilder == null) {
            databaseBuilder = builder
        }
    }

    private val database: PokedexDatabase by lazy {
        createPokedexDatabase(
            checkNotNull(databaseBuilder) {
                "AppContainer.initialize() precisa ser chamado antes de acessar o repository."
            }
        )
    }

    val pokemonRepository: PokemonRepository by lazy {
        PokemonRepository(
            localDataSource = TeamLocalDataSource(database.favoritePokemonDao())
        )
    }
}
