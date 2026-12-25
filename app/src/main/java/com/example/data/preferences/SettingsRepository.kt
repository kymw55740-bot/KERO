package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AccentPreference
import com.example.data.model.ThemeMode
import com.example.data.model.UserSettings
import com.example.data.model.VoiceGenderPreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "hamsa_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT = stringPreferencesKey("accent_tag")
        val VOICE_GENDER = stringPreferencesKey("voice_gender")
        val PREFERRED_VOICE = stringPreferencesKey("preferred_voice_name")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val REPEAT_COUNT = intPreferencesKey("repeat_count")
        val PAUSE_SECONDS = floatPreferencesKey("pause_seconds")
        val DAILY_GOAL_MINUTES = intPreferencesKey("daily_goal_minutes")
        val LAST_LESSON_ID = stringPreferencesKey("last_lesson_id")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.key),
            accent = AccentPreference.fromTag(prefs[Keys.ACCENT] ?: AccentPreference.US.tag),
            voiceGender = VoiceGenderPreference.fromKey(
                prefs[Keys.VOICE_GENDER] ?: VoiceGenderPreference.ANY.key
            ),
            preferredVoiceName = prefs[Keys.PREFERRED_VOICE] ?: "",
            speechRate = (prefs[Keys.SPEECH_RATE] ?: 0.9f).coerceIn(0.5f, 1.5f),
            repeatCount = (prefs[Keys.REPEAT_COUNT] ?: 2).coerceIn(1, 5),
            pauseSeconds = (prefs[Keys.PAUSE_SECONDS] ?: 2.0f).coerceIn(0.5f, 6.0f),
            dailyGoalMinutes = (prefs[Keys.DAILY_GOAL_MINUTES] ?: 15).coerceIn(5, 60),
            lastLessonId = prefs[Keys.LAST_LESSON_ID] ?: "a1_greetings_1",
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun setAccent(accent: AccentPreference) {
        context.dataStore.edit {
            it[Keys.ACCENT] = accent.tag
            it[Keys.PREFERRED_VOICE] = ""
        }
    }

    suspend fun setVoiceGender(gender: VoiceGenderPreference) {
        context.dataStore.edit {
            it[Keys.VOICE_GENDER] = gender.key
            it[Keys.PREFERRED_VOICE] = ""
        }
    }

    suspend fun setPreferredVoiceName(name: String) {
        context.dataStore.edit { it[Keys.PREFERRED_VOICE] = name }
    }

    suspend fun setSpeechRate(rate: Float) {
        context.dataStore.edit { it[Keys.SPEECH_RATE] = rate.coerceIn(0.5f, 1.5f) }
    }

    suspend fun setRepeatCount(count: Int) {
        context.dataStore.edit { it[Keys.REPEAT_COUNT] = count.coerceIn(1, 5) }
    }

    suspend fun setPauseSeconds(seconds: Float) {
        context.dataStore.edit { it[Keys.PAUSE_SECONDS] = seconds.coerceIn(0.5f, 6.0f) }
    }

    suspend fun setDailyGoalMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.DAILY_GOAL_MINUTES] = minutes.coerceIn(5, 60) }
    }

    suspend fun setLastLessonId(lessonId: String) {
        context.dataStore.edit { it[Keys.LAST_LESSON_ID] = lessonId }
    }
}
