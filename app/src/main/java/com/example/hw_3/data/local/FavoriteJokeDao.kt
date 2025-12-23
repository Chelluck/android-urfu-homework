package com.example.hw_3.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteJokeDao {
    @Query("SELECT * FROM favorite_jokes ORDER BY addedAt DESC")
    fun getAllFavorites(): Flow<List<FavoriteJokeEntity>>
    
    @Query("SELECT * FROM favorite_jokes WHERE id = :jokeId")
    suspend fun getFavoriteById(jokeId: Int): FavoriteJokeEntity?
    
    @Query("SELECT EXISTS(SELECT 1 FROM favorite_jokes WHERE id = :jokeId)")
    fun isFavorite(jokeId: Int): Flow<Boolean>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(joke: FavoriteJokeEntity)
    
    @Delete
    suspend fun deleteFavorite(joke: FavoriteJokeEntity)
    
    @Query("DELETE FROM favorite_jokes WHERE id = :jokeId")
    suspend fun deleteFavoriteById(jokeId: Int)
    
    @Query("DELETE FROM favorite_jokes")
    suspend fun deleteAllFavorites()
}

