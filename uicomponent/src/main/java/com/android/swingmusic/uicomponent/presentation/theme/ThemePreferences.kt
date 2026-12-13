package com.android.swingmusic.uicomponent.presentation.theme

import android.content.Context
import androidx.compose.runtime.mutableStateOf

enum class CajuTheme(val label: String, val isLight: Boolean = false) {
    LIGHT("Claro", isLight = true),
    DARK("Escuro"),
    NORD("Nord"),
    DRACULA("Dracula"),
    GRUVBOX("Gruvbox")
}

object ThemePreferences {
    private const val PREFERENCES_NAME = "cajumusic_appearance"
    private const val THEME_KEY = "theme"

    private val currentThemeState = mutableStateOf(CajuTheme.DARK)

    val selectedTheme: CajuTheme
        get() = currentThemeState.value

    fun load(context: Context) {
        val savedTheme = context.applicationContext
            .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .getString(THEME_KEY, null)
            ?.let { name -> CajuTheme.values().firstOrNull { it.name == name } }
            ?: CajuTheme.DARK

        currentThemeState.value = savedTheme
    }

    fun select(context: Context, theme: CajuTheme) {
        context.applicationContext
            .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(THEME_KEY, theme.name)
            .apply()

        currentThemeState.value = theme
    }
}
