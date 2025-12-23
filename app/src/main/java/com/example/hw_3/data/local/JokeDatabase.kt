package com.example.hw_3.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [FavoriteJokeEntity::class],
    version = 1,
    exportSchema = false
)
abstract class JokeDatabase : RoomDatabase() {
    abstract fun favoriteJokeDao(): FavoriteJokeDao
}

