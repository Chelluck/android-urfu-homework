package com.example.hw_3.domain.usecase

import com.example.hw_3.domain.model.JokeDomain
import com.example.hw_3.domain.repository.JokeRepository

// UseCase для получения шутки по типу (query параметр)
class GetJokeByTypeUseCase(
    private val repository: JokeRepository
) {
    suspend operator fun invoke(type: String): Result<JokeDomain> {
        return repository.getJokeByType(type)
    }
}

