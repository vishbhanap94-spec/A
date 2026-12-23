package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.niviDataStore: DataStore<Preferences> by preferencesDataStore(name = "nivi_preferences")

data class ReminderSetting(
    val id: String,
    val title: String,
    val message: String,
    val enabled: Boolean,
    val hour: Int,
    val minute: Int
)

data class UserProfilePreferences(
    val displayName: String = "Aria",
    val mantra: String = "I trust the quiet unfolding of my inner vision.",
    val seasonWord: String = "Stillness",
    val streakDays: Int = 6,
    val lastActiveDate: String = "",
    val gentleHaptics: Boolean = true,
    val morningReminderEnabled: Boolean = true,
    val morningReminderHour: Int = 7,
    val morningReminderMinute: Int = 30,
    val middayReminderEnabled: Boolean = true,
    val middayReminderHour: Int = 13,
    val middayReminderMinute: Int = 0,
    val gratitudeReminderEnabled: Boolean = true,
    val gratitudeReminderHour: Int = 18,
    val gratitudeReminderMinute: Int = 30,
    val eveningReminderEnabled: Boolean = true,
    val eveningReminderHour: Int = 21,
    val eveningReminderMinute: Int = 15,
    val hasSeededDatabase: Boolean = false
) {
    fun remindersList(): List<ReminderSetting> = listOf(
        ReminderSetting(
            id = "morning",
            title = "Morning Intention",
            message = "Begin softly — set one grounded intention for today.",
            enabled = morningReminderEnabled,
            hour = morningReminderHour,
            minute = morningReminderMinute
        ),
        ReminderSetting(
            id = "midday",
            title = "Midday Affirmation",
            message = "Pause for a breath and return to your guiding affirmation.",
            enabled = middayReminderEnabled,
            hour = middayReminderHour,
            minute = middayReminderMinute
        ),
        ReminderSetting(
            id = "gratitude",
            title = "Gratitude Pause",
            message = "Notice one quiet light or kindness from your day.",
            enabled = gratitudeReminderEnabled,
            hour = gratitudeReminderHour,
            minute = gratitudeReminderMinute
        ),
        ReminderSetting(
            id = "evening",
            title = "Evening Reflection",
            message = "Release what felt heavy and honor your inner growth.",
            enabled = eveningReminderEnabled,
            hour = eveningReminderHour,
            minute = eveningReminderMinute
        )
    )
}

class UserPreferencesManager(private val context: Context) {
    private object Keys {
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val MANTRA = stringPreferencesKey("mantra")
        val SEASON_WORD = stringPreferencesKey("season_word")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val LAST_ACTIVE_DATE = stringPreferencesKey("last_active_date")
        val GENTLE_HAPTICS = booleanPreferencesKey("gentle_haptics")
        val HAS_SEEDED = booleanPreferencesKey("has_seeded_db")

        val MORNING_ENABLED = booleanPreferencesKey("morning_enabled")
        val MORNING_HOUR = intPreferencesKey("morning_hour")
        val MORNING_MINUTE = intPreferencesKey("morning_minute")

        val MIDDAY_ENABLED = booleanPreferencesKey("midday_enabled")
        val MIDDAY_HOUR = intPreferencesKey("midday_hour")
        val MIDDAY_MINUTE = intPreferencesKey("midday_minute")

        val GRATITUDE_ENABLED = booleanPreferencesKey("gratitude_enabled")
        val GRATITUDE_HOUR = intPreferencesKey("gratitude_hour")
        val GRATITUDE_MINUTE = intPreferencesKey("gratitude_minute")

        val EVENING_ENABLED = booleanPreferencesKey("evening_enabled")
        val EVENING_HOUR = intPreferencesKey("evening_hour")
        val EVENING_MINUTE = intPreferencesKey("evening_minute")
    }

    val preferencesFlow: Flow<UserProfilePreferences> = context.niviDataStore.data.map { prefs ->
        UserProfilePreferences(
            displayName = prefs[Keys.DISPLAY_NAME] ?: "Aria",
            mantra = prefs[Keys.MANTRA] ?: "I trust the quiet unfolding of my inner vision.",
            seasonWord = prefs[Keys.SEASON_WORD] ?: "Stillness",
            streakDays = prefs[Keys.STREAK_DAYS] ?: 6,
            lastActiveDate = prefs[Keys.LAST_ACTIVE_DATE] ?: "",
            gentleHaptics = prefs[Keys.GENTLE_HAPTICS] ?: true,
            hasSeededDatabase = prefs[Keys.HAS_SEEDED] ?: false,
            morningReminderEnabled = prefs[Keys.MORNING_ENABLED] ?: true,
            morningReminderHour = prefs[Keys.MORNING_HOUR] ?: 7,
            morningReminderMinute = prefs[Keys.MORNING_MINUTE] ?: 30,
            middayReminderEnabled = prefs[Keys.MIDDAY_ENABLED] ?: true,
            middayReminderHour = prefs[Keys.MIDDAY_HOUR] ?: 13,
            middayReminderMinute = prefs[Keys.MIDDAY_MINUTE] ?: 0,
            gratitudeReminderEnabled = prefs[Keys.GRATITUDE_ENABLED] ?: true,
            gratitudeReminderHour = prefs[Keys.GRATITUDE_HOUR] ?: 18,
            gratitudeReminderMinute = prefs[Keys.GRATITUDE_MINUTE] ?: 30,
            eveningReminderEnabled = prefs[Keys.EVENING_ENABLED] ?: true,
            eveningReminderHour = prefs[Keys.EVENING_HOUR] ?: 21,
            eveningReminderMinute = prefs[Keys.EVENING_MINUTE] ?: 15
        )
    }

    suspend fun markDatabaseSeeded() {
        context.niviDataStore.edit { it[Keys.HAS_SEEDED] = true }
    }

    suspend fun updateProfile(name: String, mantra: String, seasonWord: String) {
        context.niviDataStore.edit { prefs ->
            prefs[Keys.DISPLAY_NAME] = name.trim().ifEmpty { "Aria" }
            prefs[Keys.MANTRA] = mantra.trim().ifEmpty { "Think it. Feel it. Live it." }
            prefs[Keys.SEASON_WORD] = seasonWord.trim().ifEmpty { "Stillness" }
        }
    }

    suspend fun updateHaptics(enabled: Boolean) {
        context.niviDataStore.edit { it[Keys.GENTLE_HAPTICS] = enabled }
    }

    suspend fun recordDailyCheckIn(todayKey: String) {
        context.niviDataStore.edit { prefs ->
            val lastDate = prefs[Keys.LAST_ACTIVE_DATE] ?: ""
            if (lastDate != todayKey) {
                val currentStreak = prefs[Keys.STREAK_DAYS] ?: 6
                prefs[Keys.STREAK_DAYS] = if (lastDate.isEmpty()) currentStreak else currentStreak + 1
                prefs[Keys.LAST_ACTIVE_DATE] = todayKey
            }
        }
    }

    suspend fun updateReminder(id: String, enabled: Boolean, hour: Int, minute: Int) {
        context.niviDataStore.edit { prefs ->
            when (id) {
                "morning" -> {
                    prefs[Keys.MORNING_ENABLED] = enabled
                    prefs[Keys.MORNING_HOUR] = hour
                    prefs[Keys.MORNING_MINUTE] = minute
                }
                "midday" -> {
                    prefs[Keys.MIDDAY_ENABLED] = enabled
                    prefs[Keys.MIDDAY_HOUR] = hour
                    prefs[Keys.MIDDAY_MINUTE] = minute
                }
                "gratitude" -> {
                    prefs[Keys.GRATITUDE_ENABLED] = enabled
                    prefs[Keys.GRATITUDE_HOUR] = hour
                    prefs[Keys.GRATITUDE_MINUTE] = minute
                }
                "evening" -> {
                    prefs[Keys.EVENING_ENABLED] = enabled
                    prefs[Keys.EVENING_HOUR] = hour
                    prefs[Keys.EVENING_MINUTE] = minute
                }
            }
        }
    }
}
