package com.example.hw_3.data.api

import com.example.hw_3.data.model.JokeDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// API интерфейс с query и path параметрами
interface JokeApiService {
    // Получить случайную шутку
    @GET("random_joke")
    suspend fun getRandomJoke(): Response<JokeDto>

    // Получить случайную шутку определенного типа (query параметр)
    @GET("random_joke")
    suspend fun getRandomJokeByType(@Query("type") type: String): Response<JokeDto>

    // Получить несколько случайных шуток (path параметр)
    @GET("random_ten")
    suspend fun getRandomJokes(): Response<List<JokeDto>>

    // Получить шутку по ID (path параметр)
    @GET("jokes/{id}")
    suspend fun getJokeById(@Path("id") id: Int): Response<JokeDto>
}

