package com.example.hw_3.domain.usecase

import com.example.hw_3.domain.model.JokeDomain
import com.example.hw_3.domain.repository.JokeRepository

// UseCase для получения нескольких случайных шуток
class GetRandomJokesUseCase(
    private val repository: JokeRepository
) {
    suspend operator fun invoke(count: Int): Result<List<JokeDomain>> {
        return repository.getRandomJokes(count)
    }
}

