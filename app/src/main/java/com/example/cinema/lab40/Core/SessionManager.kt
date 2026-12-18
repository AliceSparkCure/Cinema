package com.example.cinema.lab40.core

import android.content.Context
import androidx.core.content.edit

object SessionManager {
    private const val PREFS = "cinema_prefs_40"
    private const val KEY_LAB = "current_lab"
    private const val KEY_LOGGED_EMAIL = "logged_email"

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
}