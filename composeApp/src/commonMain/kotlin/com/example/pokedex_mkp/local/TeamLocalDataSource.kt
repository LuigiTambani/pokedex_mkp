package com.example.pokedex_mkp.local

import com.example.pokedex_mkp.data.Pokemon
import com.example.pokedex_mkp.data.PokemonStat
import com.example.pokedex_mkp.data.TeamPokemon
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

class TeamLocalDataSource(
    private val dao: FavoritePokemonDao
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val pokemonStatListSerializer = ListSerializer(PokemonStat.serializer())
    private val stringListSerializer = ListSerializer(String.serializer())

    fun observeTeam(): Flow<List<TeamPokemon>> =
        dao.observeAll().map { entities ->
            entities.map { it.toTeamPokemon() }
        }

    suspend fun count(): Int = dao.count()

    suspend fun exists(id: Int): Boolean = dao.exists(id)

    suspend fun saveFavorite(teamPokemon: TeamPokemon) {
        dao.upsert(teamPokemon.toEntity())
    }

    suspend fun removeFavorite(id: Int) {
        dao.deleteById(id)
    }

    private fun TeamPokemon.toEntity(): FavoritePokemonEntity =
        FavoritePokemonEntity(
            id = pokemon.id,
            name = pokemon.name,
            imageUrl = pokemon.imageUrl,
            typesJson = json.encodeToString(stringListSerializer, pokemon.types),
            height = pokemon.height,
            weight = pokemon.weight,
            statsJson = json.encodeToString(pokemonStatListSerializer, pokemon.stats),
            description = pokemon.description,
            captureLocation = captureLocation
        )

    private fun FavoritePokemonEntity.toTeamPokemon(): TeamPokemon =
        TeamPokemon(
            pokemon = Pokemon(
                id = id,
                name = name,
                imageUrl = imageUrl,
                types = json.decodeFromString(stringListSerializer, typesJson),
                height = height,
                weight = weight,
                stats = json.decodeFromString(pokemonStatListSerializer, statsJson),
                description = description
            ),
            captureLocation = captureLocation
        )
}
