package com.example.pokedex_mkp.local

import androidx.room.RoomDatabase

expect fun getDatabaseBuilder(): RoomDatabase.Builder<PokedexDatabase>
