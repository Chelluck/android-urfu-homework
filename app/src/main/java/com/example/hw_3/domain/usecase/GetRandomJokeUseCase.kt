package com.example.hw_3.domain.usecase

import com.example.hw_3.domain.model.JokeDomain
import com.example.hw_3.domain.repository.JokeRepository

// UseCase для получения одной случайной шутки
class GetRandomJokeUseCase(
    private val repository: JokeRepository
) {
    suspend operator fun invoke(): Result<JokeDomain> {
        return repository.getRandomJoke()
    }
}

