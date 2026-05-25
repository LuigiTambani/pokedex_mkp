package com.example.pokedex_mkp.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_pokemon")
data class FavoritePokemonEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val imageUrl: String,
    val typesJson: String,
    val height: Int,
    val weight: Int,
    val statsJson: String,
    val description: String,
    val captureLocation: String
)
