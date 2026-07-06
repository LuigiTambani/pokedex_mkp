package com.example.pokedex_mkp.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

object PokemonRepository {
    private const val POKE_API_URL = "https://pokeapi.co/api/v2/pokemon"

    private val client = HttpClient()
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun getPokemons(limit: Int = 24): List<Pokemon> {
        val listResponse = client.get("$POKE_API_URL?limit=$limit").body<String>()
        val results = json.parseToJsonElement(listResponse)
            .jsonObject["results"]
            ?.jsonArray
            .orEmpty()

        return results.mapNotNull { item ->
            val url = item.jsonObject["url"]?.jsonPrimitive?.content ?: return@mapNotNull null
            loadPokemon(url)
        }
    }

    private suspend fun loadPokemon(url: String): Pokemon {
        val response = client.get(url).body<String>()
        val data = json.parseToJsonElement(response).jsonObject

        val id = data.intValue("id")
        val name = data.stringValue("name")
        val sprites = data["sprites"]?.jsonObject
        val artwork = sprites
            ?.get("other")?.jsonObject
            ?.get("official-artwork")?.jsonObject
            ?.stringValue("front_default")
        val imageUrl = artwork ?: sprites?.stringValue("front_default").orEmpty()

        return Pokemon(
            id = id,
            name = name,
            imageUrl = imageUrl,
            types = data.arrayValue("types").mapNotNull {
                it.jsonObject["type"]?.jsonObject?.stringValue("name")
            },
            height = data.intValue("height"),
            weight = data.intValue("weight"),
            stats = data.arrayValue("stats").take(3).mapNotNull {
                val stat = it.jsonObject
                val statName = stat["stat"]?.jsonObject?.stringValue("name") ?: return@mapNotNull null
                PokemonStat(statName, stat.intValue("base_stat"))
            },
            description = "Dados carregados diretamente da PokeAPI."
        )
    }

    private fun JsonObject.stringValue(key: String): String =
        this[key]?.jsonPrimitive?.content.orEmpty()

    private fun JsonObject.intValue(key: String): Int =
        this[key]?.jsonPrimitive?.int ?: 0

    private fun JsonObject.arrayValue(key: String): JsonArray =
        this[key]?.jsonArray ?: JsonArray(emptyList())
}
