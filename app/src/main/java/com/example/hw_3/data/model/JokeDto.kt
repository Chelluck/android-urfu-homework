package com.example.hw_3.data.model

import com.google.gson.annotations.SerializedName

// Data Transfer Object - модель данных из API
data class JokeDto(
    @SerializedName("type") val type: String,
    @SerializedName("setup") val setup: String? = null,
    @SerializedName("punchline") val punchline: String? = null,
    @SerializedName("message") val message: String? = null, // Для ошибок API
    @SerializedName("id") val id: Int? = null
)

