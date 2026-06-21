package com.example.accounts_manager.util

import android.content.Context
import android.content.SharedPreferences

class ThemePreferences(context: Context) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE)

    var isDarkMode: Boolean
        get() = sharedPreferences.getBoolean("is_dark_mode", false)
        set(value) = sharedPreferences.edit().putBoolean("is_dark_mode", value).apply()
}
