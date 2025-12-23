package com.example.hw_3.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_jokes")
data class FavoriteJokeEntity(
    @PrimaryKey
    val id: Int,
    val type: String,
    val setup: String,
    val punchline: String,
    val addedAt: Long = System.currentTimeMillis()
)

