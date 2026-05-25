package com.example.pokedex_mkp.repository

import com.example.pokedex_mkp.data.Pokemon
import com.example.pokedex_mkp.data.PokemonMock
import com.example.pokedex_mkp.data.TeamPokemon
import com.example.pokedex_mkp.local.TeamLocalDataSource
import com.example.pokedex_mkp.remote.PokeApiClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class PokemonRepository(
    private val api: PokeApiClient = PokeApiClient(),
    private val localDataSource: TeamLocalDataSource
) {
    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val loadedPokemons = mutableListOf<Pokemon>()
    private val _team = MutableStateFlow<List<TeamPokemon>>(emptyList())
    val team: StateFlow<List<TeamPokemon>> = _team.asStateFlow()

    init {
        repositoryScope.launch {
            localDataSource.observeTeam()
                .catch { _team.value = emptyList() }
                .collect { team -> _team.value = team }
        }
    }

    suspend fun loadPage(limit: Int, offset: Int): List<Pokemon> {
        val page = runCatching { api.getPokemonPage(limit, offset) }
            .getOrElse {
                PokemonMock.pokedex.drop(offset).take(limit)
            }

        page.forEach { pokemon ->
            if (loadedPokemons.none { it.id == pokemon.id }) {
                loadedPokemons.add(pokemon)
            }
        }

        return loadedPokemons.sortedBy { it.id }
    }

    suspend fun searchByName(query: String, limit: Int): List<Pokemon> {
        val normalizedQuery = query.trim()
        if (normalizedQuery.isBlank()) {
            return loadedPokemons.sortedBy { it.id }.take(limit)
        }

        ensureSearchBaseLoaded(limit)

        return loadedPokemons
            .filter { it.name.contains(normalizedQuery, ignoreCase = true) }
            .sortedBy { it.id }
    }

    suspend fun getPokemonDetail(id: Int): Pokemon =
        runCatching { api.getPokemon(id) }
            .getOrElse {
                loadedPokemons.firstOrNull { pokemon -> pokemon.id == id }
                    ?: PokemonMock.pokedex.first { pokemon -> pokemon.id == id }
            }

    suspend fun addToTeam(pokemon: Pokemon, captureLocation: String): Result<Unit> {
        val normalizedLocation = captureLocation.trim()
        if (normalizedLocation.isBlank()) {
            return Result.failure(IllegalArgumentException("Informe o local de captura."))
        }

        if (localDataSource.count() >= MAX_TEAM_SIZE && !localDataSource.exists(pokemon.id)) {
            return Result.failure(IllegalStateException("O time ja possui 6 Pokemon."))
        }

        localDataSource.saveFavorite(
            TeamPokemon(
                pokemon = pokemon,
                captureLocation = normalizedLocation
            )
        )
        return Result.success(Unit)
    }

    suspend fun removeFromTeam(id: Int) {
        localDataSource.removeFavorite(id)
    }

    private suspend fun ensureSearchBaseLoaded(limit: Int) {
        if (loadedPokemons.size >= limit) return
        loadPage(limit = limit - loadedPokemons.size, offset = loadedPokemons.size)
    }

    private companion object {
        const val MAX_TEAM_SIZE = 6
    }
}
