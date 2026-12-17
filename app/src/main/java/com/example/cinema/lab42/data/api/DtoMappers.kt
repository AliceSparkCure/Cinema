package com.example.cinema.lab42.data.api

import com.example.cinema.lab42.data.db.MovieEntity
import com.example.cinema.lab42.data.db.SessionEntity

fun MovieDto.toEntity() = MovieEntity(
    id = id,
    title = title,
    genre = genre,
    description = description,
    duration = duration,
    poster = poster
)

fun SessionDto.toEntity() = SessionEntity(
    id = id,
    movieId = movieId,
    dateTime = dateTime,
    hall = hall,
    price = price
)