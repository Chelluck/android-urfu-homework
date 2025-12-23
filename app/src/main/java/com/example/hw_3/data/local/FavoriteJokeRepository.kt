package com.example.hw_3.data.local

import com.example.hw_3.domain.model.JokeDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoriteJokeRepository(
    private val favoriteJokeDao: FavoriteJokeDao
) {
    fun getAllFavorites(): Flow<List<JokeDomain>> {
        return favoriteJokeDao.getAllFavorites().map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    fun isFavorite(jokeId: Int): Flow<Boolean> {
        return favoriteJokeDao.isFavorite(jokeId)
    }
    
    suspend fun addToFavorites(joke: JokeDomain) {
        favoriteJokeDao.insertFavorite(joke.toEntity())
    }
    
    suspend fun removeFromFavorites(jokeId: Int) {
        favoriteJokeDao.deleteFavoriteById(jokeId)
    }
    
    suspend fun removeFromFavorites(joke: JokeDomain) {
        favoriteJokeDao.deleteFavoriteById(joke.id)
    }
    
    suspend fun clearAllFavorites() {
        favoriteJokeDao.deleteAllFavorites()
    }
    
    private fun FavoriteJokeEntity.toDomain(): JokeDomain {
        return JokeDomain(
            id = id,
            type = type,
            setup = setup,
            punchline = punchline
        )
    }
    
    private fun JokeDomain.toEntity(): FavoriteJokeEntity {
        return FavoriteJokeEntity(
            id = id,
            type = type,
            setup = setup,
            punchline = punchline
        )
    }
}

