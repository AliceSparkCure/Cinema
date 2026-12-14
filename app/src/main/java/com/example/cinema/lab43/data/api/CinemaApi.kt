package com.example.cinema.lab43.data.api

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface CinemaApi {
    @GET("api/movies")
    suspend fun getMovies(): List<MovieDto>

    @GET("api/sessions")
    suspend fun getSessions(): List<SessionDto>

    @POST("api/sessions")
    suspend fun createSession(@Body session: SessionDto): SessionDto

    @PUT("api/sessions/{id}")
    suspend fun updateSession(@Path("id") id: Long, @Body session: SessionDto): SessionDto

    @DELETE("api/sessions/{id}")
    suspend fun deleteSession(@Path("id") id: Long)
}