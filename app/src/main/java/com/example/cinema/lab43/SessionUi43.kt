package com.example.cinema.lab43

data class SessionUi43(
    val id: Long,
    val movieId: Long,
    val movieTitle: String,
    val genre: String,
    val description: String,
    val durationMin: Int,
    val dateTime: String,
    val hall: String,
    val price: Double,
    val poster: String
) {
    val posterInitials: String
        get() = movieTitle.trim().take(2).uppercase()
}