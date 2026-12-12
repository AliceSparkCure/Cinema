package com.example.cinema.lab40.core.auth

import com.example.cinema.lab40.data.db.UserDao
import com.example.cinema.lab40.data.db.UserEntity

class AuthRepository(private val userDao: UserDao) {

    suspend fun register(email: String, password: String, name: String): Result<Unit> {
        val cleanEmail = email.trim()
        if (userDao.findByEmail(cleanEmail) != null) {
            return Result.failure(Exception("Email уже зарегистрирован"))
        }
        userDao.insert(UserEntity(email = cleanEmail, password = password, name = name.trim()))
        return Result.success(Unit)
    }

    suspend fun login(email: String, password: String): Result<String> {
        val cleanEmail = email.trim()
        val user = userDao.findByEmail(cleanEmail)
            ?: return Result.failure(Exception("Пользователь с таким email не найден"))
        if (user.password != password) {
            return Result.failure(Exception("Неверный пароль"))
        }
        return Result.success(user.email)
    }

    suspend fun nameByEmail(email: String): String? =
        userDao.findByEmail(email)?.name
}