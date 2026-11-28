package com.temuunri.lostcampus.utils

import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate

object ThemeManager {
    private const val PREF_THEME = "lostcampus_theme_prefs"
    private const val KEY_NIGHT_MODE = "key_night_mode"

    fun applySavedTheme(context: Context) {
        val prefs = context.getSharedPreferences(PREF_THEME, Context.MODE_PRIVATE)
        val mode = prefs.getInt(KEY_NIGHT_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    fun isDarkModeActive(context: Context): Boolean {
        val uiMode = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return uiMode == Configuration.UI_MODE_NIGHT_YES
    }

    fun toggleTheme(context: Context) {
        val nextMode = if (isDarkModeActive(context)) {
            AppCompatDelegate.MODE_NIGHT_NO
        } else {
            AppCompatDelegate.MODE_NIGHT_YES
        }
        context.getSharedPreferences(PREF_THEME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_NIGHT_MODE, nextMode)
            .apply()
        AppCompatDelegate.setDefaultNightMode(nextMode)
    }
}
