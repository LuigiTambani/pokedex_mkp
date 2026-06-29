package com.example.pokedex_mkp.data

import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.CPointer
import kotlinx.cinterop.CPointerVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask
import platform.sqlite3.SQLITE_OK
import platform.sqlite3.sqlite3
import platform.sqlite3.sqlite3_close
import platform.sqlite3.sqlite3_exec
import platform.sqlite3.sqlite3_free
import platform.sqlite3.sqlite3_open

actual object LocalCaptureDatabase {

    actual fun save(capturedPokemon: CapturedPokemon) {
        val database = openDatabase() ?: return

        try {
            //garante que a tabela existe
            ensureTable(database)

            //monta o comando para salvar os dados
            val sql = """
                INSERT OR REPLACE INTO captured_pokemon (
                    pokemon_id,
                    name,
                    latitude,
                    longitude,
                    photo_path
                ) VALUES (
                    ${capturedPokemon.pokemon.id},
                    '${capturedPokemon.pokemon.name.sqlValue()}',
                    ${capturedPokemon.capture.latitude},
                    ${capturedPokemon.capture.longitude},
                    '${capturedPokemon.capture.photoPath.sqlValue()}'
                )
            """.trimIndent()

            execute(database, sql)
        } finally {
            sqlite3_close(database)
        }
    }

    actual fun delete(pokemonId: Int) {
        //abre o banco para remover
        val database = openDatabase() ?: return

        try {
            //garante que a tabela existe antes de remover
            ensureTable(database)
            //remove o pokemon capturado pelo id
            execute(database, "DELETE FROM captured_pokemon WHERE pokemon_id = $pokemonId")
        } finally {
            sqlite3_close(database)
        }
    }
}

private fun openDatabase(): CPointer<sqlite3>? {
    return memScoped {
        //cria um ponteiro para receber o banco aberto
        val databasePointer = alloc<CPointerVar<sqlite3>>()
        //abre ou cria o arquivo pokedex_m3.db
        val result = sqlite3_open(databasePath(), databasePointer.ptr)

        if (result == SQLITE_OK) {
            databasePointer.value
        } else {
            databasePointer.value?.let { sqlite3_close(it) }
            null
        }
    }
}

private fun ensureTable(database: CPointer<sqlite3>) {
    //cria a tabela se ela ainda nao existir
    execute(
        database,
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

private fun execute(database: CPointer<sqlite3>, sql: String): Boolean {
    return memScoped {
        //executa um comando sql no banco
        val errorPointer = alloc<CPointerVar<ByteVar>>()
        val result = sqlite3_exec(database, sql, null, null, errorPointer.ptr)

        if (result != SQLITE_OK) {
            //libera a mensagem de erro se o sqlite devolver erro
            errorPointer.value?.let { sqlite3_free(it) }
        }

        result == SQLITE_OK
    }
}

private fun databasePath(): String {
    //pega a pasta Documents do app no ios
    val documentsDirectory = NSSearchPathForDirectoriesInDomains(
        NSDocumentDirectory,
        NSUserDomainMask,
        true
    ).firstOrNull() as? String

    return "${documentsDirectory ?: ""}/pokedex_m3.db"
}

private fun String.sqlValue(): String {
    return replace("'", "''")
}
