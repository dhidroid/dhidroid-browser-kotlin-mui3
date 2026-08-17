package com.dhidroid.dhidroidbrowser.ui.settings

import android.content.Context
import android.content.SharedPreferences

object SettingsHelper {
    private const val PREFS_NAME = "browser_settings"
    private const val KEY_WALLPAPER = "wallpaper_id"
    private const val KEY_THEME_COLOR = "theme_color"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun setWallpaper(context: Context, resId: Int) {
        getPrefs(context).edit().putInt(KEY_WALLPAPER, resId).apply()
    }

    fun getWallpaper(context: Context): Int {
        return getPrefs(context).getInt(KEY_WALLPAPER, 0)
    }

    fun setThemeColor(context: Context, color: Int) {
        getPrefs(context).edit().putInt(KEY_THEME_COLOR, color).apply()
    }

    fun getThemeColor(context: Context): Int {
        return getPrefs(context).getInt(KEY_THEME_COLOR, 0) // 0 means default
    }
}
