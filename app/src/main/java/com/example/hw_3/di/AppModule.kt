package com.example.hw_3.di

import android.content.Context
import com.example.hw_3.data.local.DatabaseProvider
import com.example.hw_3.data.local.FavoriteJokeRepository
import com.example.hw_3.data.repository.JokeRepositoryImpl
import com.example.hw_3.domain.repository.JokeRepository
import com.example.hw_3.domain.usecase.GetJokeByTypeUseCase
import com.example.hw_3.domain.usecase.GetRandomJokeUseCase
import com.example.hw_3.domain.usecase.GetRandomJokesUseCase

// Простой модуль для dependency injection (можно заменить на Hilt/Koin)
object AppModule {
    // Создаем репозиторий
    private val jokeRepository: JokeRepository by lazy {
        JokeRepositoryImpl()
    }

    // Создаем UseCases
    val getRandomJokeUseCase: GetRandomJokeUseCase by lazy {
        GetRandomJokeUseCase(jokeRepository)
    }

    val getRandomJokesUseCase: GetRandomJokesUseCase by lazy {
        GetRandomJokesUseCase(jokeRepository)
    }

    val getJokeByTypeUseCase: GetJokeByTypeUseCase by lazy {
        GetJokeByTypeUseCase(jokeRepository)
    }
    
    // Создаем репозиторий для избранного
    fun getFavoriteJokeRepository(context: Context): FavoriteJokeRepository {
        val database = DatabaseProvider.getDatabase(context)
        return FavoriteJokeRepository(database.favoriteJokeDao())
    }
}

