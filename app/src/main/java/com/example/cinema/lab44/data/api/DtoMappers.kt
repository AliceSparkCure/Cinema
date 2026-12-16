package com.example.cinema.lab44.data.api

import com.example.cinema.lab44.data.db.MovieEntity
import com.example.cinema.lab44.data.db.SessionEntity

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

fun SessionDto.toRequest() = SessionDto(
    id = 0,
    movieId = movieId,
    movieTitle = movieTitle,
    genre = genre,
    description = description,
    durationMin = durationMin,
    poster = poster,
    dateTime = dateTime,
    hall = hall,
    price = price
)