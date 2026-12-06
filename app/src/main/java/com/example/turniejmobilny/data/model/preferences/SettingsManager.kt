package com.example.turniejmobilny.data.model.preferences

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

class SettingsManager(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var isDarkMode: Boolean
        get() = prefs.getBoolean(KEY_DARK_MODE, false)
        set(value) {
            prefs.edit().putBoolean(KEY_DARK_MODE, value).apply()
            applyTheme(value)
        }

    var defaultSport: String
        get() = prefs.getString(KEY_DEFAULT_SPORT, "Piłka nożna") ?: "Piłka nożna"
        set(value) = prefs.edit().putString(KEY_DEFAULT_SPORT, value).apply()

    var matchDurationMinutes: Int
        get() = prefs.getInt(KEY_MATCH_DURATION, 15)
        set(value) = prefs.edit().putInt(KEY_MATCH_DURATION, value).apply()

    var pointsForWin: Int
        get() = prefs.getInt(KEY_POINTS_WIN, 3)
        set(value) = prefs.edit().putInt(KEY_POINTS_WIN, value).apply()

    var pointsForDraw: Int
        get() = prefs.getInt(KEY_POINTS_DRAW, 1)
        set(value) = prefs.edit().putInt(KEY_POINTS_DRAW, value).apply()

    fun applySavedTheme() {
        applyTheme(isDarkMode)
    }

    private fun applyTheme(darkMode: Boolean) {
        val mode = if (darkMode) {
            AppCompatDelegate.MODE_NIGHT_YES
        } else {
            AppCompatDelegate.MODE_NIGHT_NO
        }
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    companion object {
        private const val PREFS_NAME = "turniej_mobilny_prefs"
        private const val KEY_DARK_MODE = "dark_mode"
        private const val KEY_DEFAULT_SPORT = "default_sport"
        private const val KEY_MATCH_DURATION = "match_duration"
        private const val KEY_POINTS_WIN = "points_win"
        private const val KEY_POINTS_DRAW = "points_draw"
    }
}