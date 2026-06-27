package com.example.pokedex_mkp.data

actual object LocalCaptureDatabase {
    actual fun save(capturedPokemon: CapturedPokemon) {
        // A estrutura comum ja carrega os dados em memoria.
        // A persistencia iOS pode ser ligada aqui com SQLite/CoreData.
    }

    actual fun delete(pokemonId: Int) {
        // Mesmo contrato usado pelo Android para manter o codigo compartilhado.
    }
}
