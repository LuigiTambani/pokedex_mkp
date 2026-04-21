package com.example.pokedex_mkp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pokedex_mkp.data.TeamManager

@Composable
fun TeamScreen() {

    val team = TeamManager.team

    Column(modifier = Modifier.padding(16.dp)) {

        Text("Meu Time", style = MaterialTheme.typography.headlineMedium)

        LazyColumn {
            items(team) { pokemon ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                ) {

                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {

                        Text(pokemon.name)

                        Button(onClick = {
                            TeamManager.remove(pokemon)
                        }) {
                            Text("Remover")
                        }
                    }
                }
            }
        }
    }
}