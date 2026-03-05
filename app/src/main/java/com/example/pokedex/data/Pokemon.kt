package com.example.pokedex.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pokemon")
data class Pokemon(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val type: String,
    val region: String,
    val level: Int,
    val gender: String,
    val isLegendary: Boolean,
    val isFavorite: Boolean = false,
    val notes: String,
    val imageUri: String?,
    val userId: String
)
