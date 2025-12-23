package com.example.hw_3.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.hw_3.di.AppModule

class JokeViewModelFactory : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(JokeViewModel::class.java)) {
            return JokeViewModel(
                getRandomJokeUseCase = AppModule.getRandomJokeUseCase,
                getRandomJokesUseCase = AppModule.getRandomJokesUseCase,
                getJokeByTypeUseCase = AppModule.getJokeByTypeUseCase
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

