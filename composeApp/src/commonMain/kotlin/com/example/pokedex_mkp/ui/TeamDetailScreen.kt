package com.example.pokedex_mkp.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.pokedex_mkp.data.CapturedPokemon

@Composable
fun TeamDetailScreen(capturedPokemon: CapturedPokemon) {

    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = capturedPokemon.pokemon.name,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth()
        ) {
            AsyncImage(
                model = capturedPokemon.capture.photoPath,
                contentDescription = "Foto de captura de ${capturedPokemon.pokemon.name}",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Localizacao da captura", style = MaterialTheme.typography.titleMedium)
        Text("Latitude: ${capturedPokemon.capture.latitude}")
        Text("Longitude: ${capturedPokemon.capture.longitude}")
        Text("Arquivo da foto: ${capturedPokemon.capture.photoPath}")
    }
}
