package com.example.hw_3.data.model

import com.google.gson.annotations.SerializedName

// Data Transfer Object - модель данных из API
data class JokeDto(
    @SerializedName("type") val type: String,
    @SerializedName("setup") val setup: String,
    @SerializedName("punchline") val punchline: String,
    @SerializedName("id") val id: Int
)

