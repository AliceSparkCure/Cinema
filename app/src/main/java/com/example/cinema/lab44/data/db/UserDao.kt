package com.example.cinema.lab44.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getById(id: Long): UserEntity?

    @Insert
    suspend fun insert(user: UserEntity): Long

    @Query("UPDATE users SET name = :newName WHERE id = :id")
    suspend fun updateName(id: Long, newName: String)

    @Query("DELETE FROM users")
    suspend fun deleteAll()
}