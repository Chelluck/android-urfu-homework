package com.example.hw_3.api

import com.example.hw_3.data.Joke
import retrofit2.Response
import retrofit2.http.GET

interface JokeApiService {
    @GET("random_joke")
    suspend fun getRandomJoke(): Response<Joke>
}


