package com.example.cinema.lab37

data class SessionUi37(
    val id: Long,
    val movieId: Long,
    val movieTitle: String,
    val genre: String,
    val description: String,
    val durationMin: Int,
    val dateTime: String,
    val hall: String,
    val price: Double,
) {
    val posterInitials: String
        get() = movieTitle.trim().take(2).uppercase()
}