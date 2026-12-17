package com.example.cinema.lab42.data.api

import retrofit2.http.GET

interface CinemaApi {
    @GET("api/movies")
    suspend fun getMovies(): List<MovieDto>

    @GET("api/sessions")
    suspend fun getSessions(): List<SessionDto>
}