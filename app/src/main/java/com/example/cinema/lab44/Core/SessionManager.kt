package com.example.cinema.lab44.core

import android.content.Context
import androidx.core.content.edit

object SessionManager {
    private const val PREFS = "cinema_prefs_44"
    private const val KEY_LAB = "current_lab"
    private const val KEY_LOGGED_EMAIL = "logged_email"
    private const val KEY_LOGGED_USER_ID = "logged_user_id"
    private const val KEY_DARK = "theme_dark"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    var Context.currentLab: Int?
        get() = prefs(this).getInt(KEY_LAB, -1).takeIf { it != -1 }
        set(value) = prefs(this).edit {
            if (value == null) remove(KEY_LAB) else putInt(KEY_LAB, value)
        }

    var Context.loggedEmail: String?
        get() = prefs(this).getString(KEY_LOGGED_EMAIL, null)
        set(value) = prefs(this).edit {
            if (value == null) remove(KEY_LOGGED_EMAIL) else putString(KEY_LOGGED_EMAIL, value)
        }

    var Context.loggedUserId: Long?
        get() = prefs(this).getLong(KEY_LOGGED_USER_ID, -1L).takeIf { it != -1L }
        set(value) = prefs(this).edit {
            if (value == null) remove(KEY_LOGGED_USER_ID) else putLong(KEY_LOGGED_USER_ID, value)
        }

    var Context.isDarkTheme: Boolean
        get() = prefs(this).getBoolean(KEY_DARK, false)
        set(value) = prefs(this).edit { putBoolean(KEY_DARK, value) }

    /** Очищает сессию пользователя. Тема остаётся. */
    fun clearSession(context: Context) {
        prefs(context).edit {
            remove(KEY_LOGGED_EMAIL)
            remove(KEY_LOGGED_USER_ID)
        }
    }

    /** Полная очистка prefs (сессия + тема). Вызывать только при желании сбросить всё. */
    fun clearAll(context: Context) {
        prefs(context).edit { clear() }
    }
}