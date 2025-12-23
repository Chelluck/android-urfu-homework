package com.example.hw_3.data

import com.google.gson.annotations.SerializedName

// Модель шутки из Official Joke API
data class Joke(
    @SerializedName("type") val type: String,
    @SerializedName("setup") val setup: String,
    @SerializedName("punchline") val punchline: String,
    @SerializedName("id") val id: Int
)


