package com.example.hw_3.data.model

// Модель данных для фильтров
data class FilterPreferences(
    val jokeType: String = "all", // "all", "general", "programming", "knock-knock"
    val jokeCount: Int = 5, // Количество шуток для загрузки (1-10)
    val searchText: String = "" // Поиск по тексту (setup или punchline)
)

