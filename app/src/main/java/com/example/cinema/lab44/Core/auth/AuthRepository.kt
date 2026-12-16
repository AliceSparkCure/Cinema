package com.example.cinema.lab44.core.auth

import com.example.cinema.lab44.data.db.UserDao
import com.example.cinema.lab44.data.db.UserEntity

class AuthRepository44(private val userDao: UserDao) {

    suspend fun register(email: String, password: String, name: String): Result<Long> {
        val cleanEmail = email.trim()
        if (userDao.findByEmail(cleanEmail) != null) {
            return Result.failure(Exception("Email уже зарегистрирован"))
        }
        val id = userDao.insert(UserEntity(email = cleanEmail, password = password, name = name.trim()))
        return Result.success(id)
    }

    suspend fun login(email: String, password: String): Result<Long> {
        val cleanEmail = email.trim()
        val user = userDao.findByEmail(cleanEmail)
            ?: return Result.failure(Exception("Пользователь с таким email не найден"))
        if (user.password != password) {
            return Result.failure(Exception("Неверный пароль"))
        }
        return Result.success(user.id)
    }

    suspend fun getById(userId: Long): UserEntity? = userDao.getById(userId)

    suspend fun updateName(userId: Long, newName: String) {
        userDao.updateName(userId, newName.trim())
    }

    suspend fun nameByEmail(email: String): String? =
        userDao.findByEmail(email)?.name

    suspend fun deleteAll() {
        userDao.deleteAll()
    }
}