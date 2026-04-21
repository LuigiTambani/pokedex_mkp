package com.example.pokedex.data 
 
import androidx.compose.runtime.mutableStateListOf 
 
object TeamManager { 
    private val _team = mutableStateListOf<Pokemon>() 
    val team: List<Pokemon> get() = _team 
 
    fun add(p: Pokemon) { 
            _team.add(p) 
        } 
    } 
 
    fun remove(p: Pokemon) { 
        _team.remove(p) 
    } 
} 
