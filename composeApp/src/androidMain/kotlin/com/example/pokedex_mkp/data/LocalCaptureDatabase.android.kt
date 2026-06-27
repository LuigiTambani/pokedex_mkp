package com.example.pokedex_mkp.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

actual object LocalCaptureDatabase {

    private var helper: CaptureDatabaseHelper? = null

    fun initialize(context: Context) {
        helper = CaptureDatabaseHelper(context.applicationContext)
    }

    actual fun save(capturedPokemon: CapturedPokemon) {
        val database = helper?.writableDatabase ?: return

        val values = ContentValues().apply {
            put("pokemon_id", capturedPokemon.pokemon.id)
            put("name", capturedPokemon.pokemon.name)
            put("latitude", capturedPokemon.capture.latitude)
            put("longitude", capturedPokemon.capture.longitude)
            put("photo_path", capturedPokemon.capture.photoPath)
        }

        database.insertWithOnConflict(
            "captured_pokemon",
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    actual fun delete(pokemonId: Int) {
        helper?.writableDatabase?.delete(
            "captured_pokemon",
            "pokemon_id = ?",
            arrayOf(pokemonId.toString())
        )
    }
}

private class CaptureDatabaseHelper(context: Context) : SQLiteOpenHelper(
    context,
    "pokedex_m3.db",
    null,
    2
) {
    override fun onCreate(database: SQLiteDatabase) {
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS captured_pokemon (
                pokemon_id INTEGER PRIMARY KEY,
                name TEXT NOT NULL,
                latitude REAL NOT NULL,
                longitude REAL NOT NULL,
                photo_path TEXT NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(database: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            database.execSQL("DROP TABLE IF EXISTS captured_pokemon")
            onCreate(database)
        }
    }
}
