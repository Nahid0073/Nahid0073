package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ChatTheme
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "air_call_prefs")

data class UserProfilePrefs(
    val displayName: String = "Milon",
    val statusNote: String = "Available on Air Call",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val defaultChatTheme: ChatTheme = ChatTheme.CLASSIC_BLUE
)

class UserPreferences(private val context: Context) {
    private object Keys {
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val STATUS_NOTE = stringPreferencesKey("status_note")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DEFAULT_CHAT_THEME = stringPreferencesKey("default_chat_theme")
    }

    val prefsFlow: Flow<UserProfilePrefs> = context.dataStore.data.map { prefs ->
        val modeName = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val chatThemeName = prefs[Keys.DEFAULT_CHAT_THEME] ?: ChatTheme.CLASSIC_BLUE.name
        UserProfilePrefs(
            displayName = prefs[Keys.DISPLAY_NAME] ?: "Milon",
            statusNote = prefs[Keys.STATUS_NOTE] ?: "Available on Air Call",
            themeMode = ThemeMode.entries.firstOrNull { it.name == modeName } ?: ThemeMode.SYSTEM,
            defaultChatTheme = ChatTheme.entries.firstOrNull { it.name == chatThemeName } ?: ChatTheme.CLASSIC_BLUE
        )
    }

    suspend fun updateDisplayName(name: String) {
        context.dataStore.edit { it[Keys.DISPLAY_NAME] = name.trim().ifEmpty { "Me" } }
    }

    suspend fun updateStatusNote(note: String) {
        context.dataStore.edit { it[Keys.STATUS_NOTE] = note.trim() }
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun updateDefaultChatTheme(theme: ChatTheme) {
        context.dataStore.edit { it[Keys.DEFAULT_CHAT_THEME] = theme.name }
    }
}
