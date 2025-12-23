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
                    val body = response.body()!!
                    // Проверяем, не является ли ответ ошибкой (API может вернуть 200 с type="error")
                    if (body.type == "error") {
                        val errorMsg = body.message ?: body.setup ?: "Ошибка API: превышен лимит запросов"
                        Result.failure(Exception(errorMsg))
                    } else if (body.setup == null || body.punchline == null || body.id == null) {
                        Result.failure(Exception("Неполные данные от API"))
                    } else {
                        Result.success(JokeMapper.toDomain(body))
                    }
                } else {
                    val errorMessage = when (response.code()) {
                        429 -> "Превышен лимит запросов к API (100 запросов за 15 минут). Попробуйте позже."
                        else -> "Ошибка API: ${response.code()} - ${response.message()}"
                    }
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                // Улучшаем обработку ошибок подключения
                val errorMessage = when (e) {
                    is java.net.ConnectException -> 
                        "Не удалось подключиться к серверу. Проверьте интернет-соединение."
                    is java.net.SocketTimeoutException -> 
                        "Превышено время ожидания подключения. Проверьте интернет-соединение."
                    is java.net.UnknownHostException -> 
                        "Не удалось найти сервер. Проверьте интернет-соединение."
                    else -> 
                        e.message ?: "Ошибка подключения: ${e.javaClass.simpleName}"
                }
                Result.failure(Exception(errorMessage, e))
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
                var rateLimitError = false
                for (i in 0 until count) {
                    if (rateLimitError) break // Выходим из цикла при ошибке лимита
                    
                    try {
                        val response = apiService.getRandomJoke()
                        if (response.isSuccessful && response.body() != null) {
                            val body = response.body()!!
                            // Проверяем, не является ли ответ ошибкой
                            if (body.type == "error") {
                                rateLimitError = true
                                break // Прерываем цикл при ошибке лимита
                            } else if (body.setup != null && body.punchline != null && body.id != null) {
                                val joke = JokeMapper.toDomain(body)
                                if (!existingIds.contains(joke.id)) {
                                    jokes.add(joke)
                                    existingIds.add(joke.id)
                                    successCount++
                                }
                            }
                        } else if (response.code() == 429) {
                            rateLimitError = true
                            break // Прерываем цикл при ошибке лимита
                        } else {
                            errorCount++
                        }
                        // Небольшая задержка между запросами
                        kotlinx.coroutines.delay(500) // Увеличиваем задержку
                    } catch (e: Exception) {
                        errorCount++
                    }
                }
                
                if (rateLimitError) {
                    return@withContext Result.failure(Exception("Превышен лимит запросов к API (100 запросов за 15 минут). Попробуйте позже."))
                }

                if (jokes.isEmpty()) {
                    return@withContext Result.failure(Exception("Не удалось загрузить шутки"))
                } else {
                    return@withContext Result.success(jokes)
                }
            } catch (e: Exception) {
                // Улучшаем обработку ошибок подключения
                val errorMessage = when (e) {
                    is java.net.ConnectException -> 
                        "Не удалось подключиться к серверу. Проверьте интернет-соединение."
                    is java.net.SocketTimeoutException -> 
                        "Превышено время ожидания подключения. Проверьте интернет-соединение."
                    is java.net.UnknownHostException -> 
                        "Не удалось найти сервер. Проверьте интернет-соединение."
                    else -> 
                        e.message ?: "Ошибка подключения: ${e.javaClass.simpleName}"
                }
                Result.failure(Exception(errorMessage, e))
            }
        }
    }

    override suspend fun getJokeByType(type: String): Result<JokeDomain> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getRandomJokeByType(type)
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    // Проверяем, не является ли ответ ошибкой
                    if (body.type == "error") {
                        val errorMsg = body.message ?: body.setup ?: "Ошибка API: превышен лимит запросов"
                        Result.failure(Exception(errorMsg))
                    } else if (body.setup == null || body.punchline == null || body.id == null) {
                        Result.failure(Exception("Неполные данные от API"))
                    } else {
                        Result.success(JokeMapper.toDomain(body))
                    }
                } else {
                    val errorMessage = when (response.code()) {
                        429 -> "Превышен лимит запросов к API (100 запросов за 15 минут). Попробуйте позже."
                        else -> "Ошибка API: ${response.code()} - ${response.message()}"
                    }
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                // Улучшаем обработку ошибок подключения
                val errorMessage = when (e) {
                    is java.net.ConnectException -> 
                        "Не удалось подключиться к серверу. Проверьте интернет-соединение."
                    is java.net.SocketTimeoutException -> 
                        "Превышено время ожидания подключения. Проверьте интернет-соединение."
                    is java.net.UnknownHostException -> 
                        "Не удалось найти сервер. Проверьте интернет-соединение."
                    else -> 
                        e.message ?: "Ошибка подключения: ${e.javaClass.simpleName}"
                }
                Result.failure(Exception(errorMessage, e))
            }
        }
    }
}

