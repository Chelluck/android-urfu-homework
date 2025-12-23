package com.example.hw_3.data.mapper

import com.example.hw_3.data.model.JokeDto
import com.example.hw_3.domain.model.JokeDomain

// Mapper для преобразования DTO в Domain модель
object JokeMapper {
    fun toDomain(dto: JokeDto): JokeDomain {
        requireNotNull(dto.id) { "Joke ID cannot be null" }
        requireNotNull(dto.setup) { "Joke setup cannot be null" }
        requireNotNull(dto.punchline) { "Joke punchline cannot be null" }
        return JokeDomain(
            id = dto.id!!,
            type = dto.type,
            setup = dto.setup!!,
            punchline = dto.punchline!!
        )
    }

    fun toDomainList(dtoList: List<JokeDto>): List<JokeDomain> {
        return dtoList.map { toDomain(it) }
    }
}

