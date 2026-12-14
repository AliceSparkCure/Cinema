package com.example.cinema.lab43.data.api

import com.google.gson.annotations.SerializedName

data class SessionDto(
    @SerializedName("id") val id: Long = 0,
    @SerializedName("movieId") val movieId: Long,
    @SerializedName("movieTitle") val movieTitle: String = "",
    @SerializedName("genre") val genre: String = "",
    @SerializedName("description") val description: String = "",
    @SerializedName("durationMin") val durationMin: Int = 0,
    @SerializedName("poster") val poster: String = "",
    @SerializedName("dateTime") val dateTime: String,
    @SerializedName("hall") val hall: String,
    @SerializedName("price") val price: Double
)

data class MovieDto(
    @SerializedName("id") val id: Long,
    @SerializedName("title") val title: String,
    @SerializedName("genre") val genre: String,
    @SerializedName("description") val description: String,
    @SerializedName("duration") val duration: Int,
    @SerializedName("poster") val poster: String
)