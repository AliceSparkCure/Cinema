package com.example.cinema.lab39.core

import android.content.Context
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject

object AuthRepository {
    private const val PREFS = "cinema_auth"
    private const val KEY_USERS = "users"

    private data class User(val email: String, val password: String, val name: String)

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun readUsers(context: Context): MutableList<User> {
        val raw = prefs(context).getString(KEY_USERS, null) ?: return mutableListOf()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<User>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    User(
                        email = o.getString("email"),
                        password = o.getString("password"),
                        name = o.getString("name")
                    )
                )
            }
            list
        } catch (_: Exception) {
            mutableListOf()
        }
    }

    private fun writeUsers(context: Context, users: List<User>) {
        val arr = JSONArray()
        users.forEach { u ->
            arr.put(JSONObject().apply {
                put("email", u.email)
                put("password", u.password)
                put("name", u.name)
            })
        }
        prefs(context).edit { putString(KEY_USERS, arr.toString()) }
    }

    fun register(context: Context, email: String, password: String, name: String): Result<Unit> {
        val cleanEmail = email.trim()
        val users = readUsers(context)
        if (users.any { it.email.equals(cleanEmail, ignoreCase = true) }) {
            return Result.failure(Exception("Email уже зарегистрирован"))
        }
        users.add(User(cleanEmail, password, name.trim()))
        writeUsers(context, users)
        return Result.success(Unit)
    }

    fun login(context: Context, email: String, password: String): Result<String> {
        val cleanEmail = email.trim()
        val user = readUsers(context).firstOrNull { it.email.equals(cleanEmail, ignoreCase = true) }
            ?: return Result.failure(Exception("Пользователь с таким email не найден"))
        if (user.password != password) {
            return Result.failure(Exception("Неверный пароль"))
        }
        return Result.success(user.email)
    }

    fun nameByEmail(context: Context, email: String): String? =
        readUsers(context).firstOrNull { it.email.equals(email, ignoreCase = true) }?.name
}