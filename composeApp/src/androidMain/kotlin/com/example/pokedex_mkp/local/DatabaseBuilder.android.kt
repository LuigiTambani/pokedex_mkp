package com.example.pokedex_mkp.local

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase

private lateinit var applicationContext: Context

fun initializeDatabaseBuilder(context: Context) {
    applicationContext = context.applicationContext
}

actual fun getDatabaseBuilder(): RoomDatabase.Builder<PokedexDatabase> {
    check(::applicationContext.isInitialized) {
        "initializeDatabaseBuilder(context) precisa ser chamado antes de criar o banco."
    }

    val dbFile = applicationContext.getDatabasePath("pokedex_m2.db")
    return Room.databaseBuilder<PokedexDatabase>(
        context = applicationContext,
        name = dbFile.absolutePath
    )
}
