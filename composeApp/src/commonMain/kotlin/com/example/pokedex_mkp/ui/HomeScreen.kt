package com.example.pokedex_mkp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    onPokedexClick: () -> Unit,
    onTeamClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text("Pokédex", style = MaterialTheme.typography.headlineLarge)

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = onPokedexClick) {
            Text("Abrir Pokédex")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = onTeamClick) {
            Text("Meu Time")
        }
    }
}