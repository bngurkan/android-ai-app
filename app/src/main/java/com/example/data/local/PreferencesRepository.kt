package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.hakikatPrefs: DataStore<Preferences> by preferencesDataStore(name = "hakikat_settings")

data class UserPreferences(
    val darkThemeMode: String = "LIGHT", // LIGHT, DARK, SYSTEM
    val arabicFontSizeSp: Float = 24f,
    val turkishFontSizeSp: Float = 15f,
    val mealSource: String = "DIYANET", // DIYANET or ALTERNATIVE
    val dailyNotifEnabled: Boolean = true,
    val scheduledNotifTimeText: String = "",
    val lastDailyVerseId: String = "94:5",
    val lastDailyVerseEpochDay: Long = -1L,
    val lastReadSurah: Int = 1,
    val lastReadAyah: Int = 1,
    val onboardingCompleted: Boolean = false
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val DARK_THEME = stringPreferencesKey("dark_theme_mode")
        val ARABIC_FONT_SP = floatPreferencesKey("arabic_font_sp")
        val TURKISH_FONT_SP = floatPreferencesKey("turkish_font_sp")
        val MEAL_SOURCE = stringPreferencesKey("meal_source")
        val DAILY_NOTIF_ENABLED = booleanPreferencesKey("daily_notif_enabled")
        val SCHEDULED_NOTIF_TIME = stringPreferencesKey("scheduled_notif_time_text")
        val LAST_DAILY_VERSE_ID = stringPreferencesKey("last_daily_verse_id")
        val LAST_DAILY_VERSE_DAY = longPreferencesKey("last_daily_verse_epoch_day")
        val LAST_READ_SURAH = intPreferencesKey("last_read_surah")
        val LAST_READ_AYAH = intPreferencesKey("last_read_ayah")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    val preferencesFlow: Flow<UserPreferences> = context.hakikatPrefs.data.map { prefs ->
        UserPreferences(
            darkThemeMode = prefs[Keys.DARK_THEME] ?: "LIGHT",
            arabicFontSizeSp = prefs[Keys.ARABIC_FONT_SP] ?: 24f,
            turkishFontSizeSp = prefs[Keys.TURKISH_FONT_SP] ?: 15f,
            mealSource = prefs[Keys.MEAL_SOURCE] ?: "DIYANET",
            dailyNotifEnabled = prefs[Keys.DAILY_NOTIF_ENABLED] ?: true,
            scheduledNotifTimeText = prefs[Keys.SCHEDULED_NOTIF_TIME] ?: "",
            lastDailyVerseId = prefs[Keys.LAST_DAILY_VERSE_ID] ?: "94:5",
            lastDailyVerseEpochDay = prefs[Keys.LAST_DAILY_VERSE_DAY] ?: -1L,
            lastReadSurah = prefs[Keys.LAST_READ_SURAH] ?: 1,
            lastReadAyah = prefs[Keys.LAST_READ_AYAH] ?: 1,
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false
        )
    }

    suspend fun setThemeMode(mode: String) {
        context.hakikatPrefs.edit { it[Keys.DARK_THEME] = mode }
    }

    suspend fun setArabicFontSize(sizeSp: Float) {
        context.hakikatPrefs.edit { it[Keys.ARABIC_FONT_SP] = sizeSp.coerceIn(18f, 36f) }
    }

    suspend fun setTurkishFontSize(sizeSp: Float) {
        context.hakikatPrefs.edit { it[Keys.TURKISH_FONT_SP] = sizeSp.coerceIn(13f, 22f) }
    }

    suspend fun setMealSource(source: String) {
        context.hakikatPrefs.edit { it[Keys.MEAL_SOURCE] = source }
    }

    suspend fun setDailyNotifEnabled(enabled: Boolean) {
        context.hakikatPrefs.edit { it[Keys.DAILY_NOTIF_ENABLED] = enabled }
    }

    suspend fun setScheduledNotifTimeText(text: String) {
        context.hakikatPrefs.edit { it[Keys.SCHEDULED_NOTIF_TIME] = text }
    }

    suspend fun setLastDailyVerse(verseId: String, epochDay: Long) {
        context.hakikatPrefs.edit {
            it[Keys.LAST_DAILY_VERSE_ID] = verseId
            it[Keys.LAST_DAILY_VERSE_DAY] = epochDay
        }
    }

    suspend fun setLastRead(surahNumber: Int, ayahNumber: Int) {
        context.hakikatPrefs.edit {
            it[Keys.LAST_READ_SURAH] = surahNumber
            it[Keys.LAST_READ_AYAH] = ayahNumber
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.hakikatPrefs.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }
}
