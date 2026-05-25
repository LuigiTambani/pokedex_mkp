package com.example.pokedex_mkp.remote

import com.example.pokedex_mkp.data.Pokemon
import com.example.pokedex_mkp.data.PokemonStat
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class PokeApiClient {
    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    suspend fun getPokemonPage(limit: Int, offset: Int): List<Pokemon> {
        val page = client
            .get("https://pokeapi.co/api/v2/pokemon?limit=$limit&offset=$offset")
            .body<PokemonPageResponse>()

        return page.results.map { result ->
            getPokemon(extractId(result.url))
        }
    }

    suspend fun getPokemon(id: Int): Pokemon {
        val detail = client
            .get("https://pokeapi.co/api/v2/pokemon/$id")
            .body<PokemonDetailResponse>()

        val species = runCatching {
            client
                .get("https://pokeapi.co/api/v2/pokemon-species/$id")
                .body<PokemonSpeciesResponse>()
        }.getOrNull()

        return detail.toPokemon(
            description = species
                ?.flavorTextEntries
                ?.firstOrNull { it.language.name == "pt" }
                ?.flavorText
                ?: species
                    ?.flavorTextEntries
                    ?.firstOrNull { it.language.name == "en" }
                    ?.flavorText
                ?: "Descricao indisponivel."
        )
    }

    private fun extractId(url: String): Int =
        url.trimEnd('/').substringAfterLast('/').toInt()
}

@Serializable
private data class PokemonPageResponse(
    val results: List<PokemonListItemResponse>
)

@Serializable
private data class PokemonListItemResponse(
    val name: String,
    val url: String
)

@Serializable
private data class PokemonDetailResponse(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    val types: List<PokemonTypeSlotResponse>,
    val stats: List<PokemonStatSlotResponse>,
    val sprites: PokemonSpritesResponse
) {
    fun toPokemon(description: String): Pokemon =
        Pokemon(
            id = id,
            name = name.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() },
            imageUrl = sprites.other?.officialArtwork?.frontDefault
                ?: sprites.frontDefault
                ?: "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/$id.png",
            types = types.map { it.type.name },
            height = height,
            weight = weight,
            stats = stats.map { PokemonStat(it.stat.name, it.baseStat) },
            description = description.replace('\n', ' ').replace('\u000c', ' ')
        )
}

@Serializable
private data class PokemonTypeSlotResponse(
    val type: NamedApiResourceResponse
)

@Serializable
private data class PokemonStatSlotResponse(
    @SerialName("base_stat")
    val baseStat: Int,
    val stat: NamedApiResourceResponse
)

@Serializable
private data class NamedApiResourceResponse(
    val name: String
)

@Serializable
private data class PokemonSpritesResponse(
    @SerialName("front_default")
    val frontDefault: String? = null,
    val other: PokemonSpritesOtherResponse? = null
)

@Serializable
private data class PokemonSpritesOtherResponse(
    @SerialName("official-artwork")
    val officialArtwork: PokemonOfficialArtworkResponse? = null
)

@Serializable
private data class PokemonOfficialArtworkResponse(
    @SerialName("front_default")
    val frontDefault: String? = null
)

@Serializable
private data class PokemonSpeciesResponse(
    @SerialName("flavor_text_entries")
    val flavorTextEntries: List<FlavorTextEntryResponse>
)

@Serializable
private data class FlavorTextEntryResponse(
    @SerialName("flavor_text")
    val flavorText: String,
    val language: NamedApiResourceResponse
)
