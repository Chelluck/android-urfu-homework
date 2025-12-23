package com.example.hw_3.data.api

import com.example.hw_3.api.OkHttpClientProvider
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // Используем Official Joke API
    private const val BASE_URL = "https://official-joke-api.appspot.com/"

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(OkHttpClientProvider.client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val jokeApiService: JokeApiService by lazy {
        retrofit.create(JokeApiService::class.java)
    }
}

