package com.example.hw_3.domain.repository

import com.example.hw_3.domain.model.JokeDomain

// Интерфейс репозитория в domain слое
interface JokeRepository {
    suspend fun getRandomJoke(): Result<JokeDomain>
    suspend fun getRandomJokes(count: Int): Result<List<JokeDomain>>
    suspend fun getJokeByType(type: String): Result<JokeDomain>
}

