package com.example.hw_3.domain.model

// Domain модель - бизнес-логика приложения
data class JokeDomain(
    val id: Int,
    val type: String,
    val setup: String,
    val punchline: String
)

