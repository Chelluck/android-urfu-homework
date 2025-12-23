package com.example.hw_3.data.repository

import com.example.hw_3.data.api.RetrofitClient
import com.example.hw_3.data.mapper.JokeMapper
import com.example.hw_3.domain.model.JokeDomain
import com.example.hw_3.domain.repository.JokeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Реализация репозитория в data слое
class JokeRepositoryImpl : JokeRepository {
    private val apiService = RetrofitClient.jokeApiService

    override suspend fun getRandomJoke(): Result<JokeDomain> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getRandomJoke()
                if (response.isSuccessful && response.body() != null) {
                    Result.success(JokeMapper.toDomain(response.body()!!))
                } else {
                    Result.failure(
                        Exception("Ошибка API: ${response.code()} - ${response.message()}")
                    )
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun getRandomJokes(count: Int): Result<List<JokeDomain>> {
        return withContext(Dispatchers.IO) {
            try {
                val jokes = mutableListOf<JokeDomain>()
                val existingIds = mutableSetOf<Int>()
                var successCount = 0
                var errorCount = 0

                // Загружаем шутки по одной, чтобы избежать дубликатов
                repeat(count) {
                    try {
                        val response = apiService.getRandomJoke()
                        if (response.isSuccessful && response.body() != null) {
                            val joke = JokeMapper.toDomain(response.body()!!)
                            if (!existingIds.contains(joke.id)) {
                                jokes.add(joke)
                                existingIds.add(joke.id)
                                successCount++
                            }
                        } else {
                            errorCount++
                        }
                        // Небольшая задержка между запросами
                        kotlinx.coroutines.delay(300)
                    } catch (e: Exception) {
                        errorCount++
                    }
                }

                if (jokes.isEmpty()) {
                    Result.failure(Exception("Не удалось загрузить шутки"))
                } else {
                    Result.success(jokes)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun getJokeByType(type: String): Result<JokeDomain> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getRandomJokeByType(type)
                if (response.isSuccessful && response.body() != null) {
                    Result.success(JokeMapper.toDomain(response.body()!!))
                } else {
                    Result.failure(
                        Exception("Ошибка API: ${response.code()} - ${response.message()}")
                    )
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}

