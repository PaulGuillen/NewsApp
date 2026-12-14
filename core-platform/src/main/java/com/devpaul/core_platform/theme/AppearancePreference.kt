package com.devpaul.core_platform.theme

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

object AppearancePreference {
    private const val KEY = "appearance"
    private fun preferences(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences("display_preferences", Context.MODE_PRIVATE)

    fun get(context: Context): String = preferences(context).getString(KEY, "system") ?: "system"

    fun set(context: Context, mode: String) {
        require(mode in listOf("system", "light", "dark"))
        preferences(context).edit().putString(KEY, mode).apply()
    }

    @Composable
    fun observe(): String {
        val context = LocalContext.current
        val preferences = remember(context) { preferences(context) }
        var mode by remember(preferences) { mutableStateOf(get(context)) }
        DisposableEffect(preferences) {
            val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
                if (key == KEY) mode = get(context)
            }
            preferences.registerOnSharedPreferenceChangeListener(listener)
            onDispose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
        }
        return mode
    }
}
