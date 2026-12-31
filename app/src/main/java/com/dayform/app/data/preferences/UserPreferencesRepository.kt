package com.dayform.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.dayform.app.update.AppUpdater
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import java.security.MessageDigest

private val Context.dayFormDataStore: DataStore<Preferences> by preferencesDataStore(name = "dayform_prefs")

enum class FontSizeOption(val label: String, val scale: Float) {
    SMALL("Small", 0.90f),
    MEDIUM("Medium", 1.00f),
    LARGE("Large", 1.12f)
}

@Serializable
data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val accentKey: String = "burgundy",
    val fontSizeOption: String = FontSizeOption.MEDIUM.name,
    val notificationsEnabled: Boolean = true,
    val quietHoursEnabled: Boolean = true,
    val quietHoursStart: String = "22:00",
    val quietHoursEnd: String = "07:00",
    val weekStartDay: Int = 1, // 1=Mon, 7=Sun, 6=Sat
    val use24HourFormat: Boolean = false,
    val customDayStartHour: Int = 0, // 0..6
    val appLockEnabled: Boolean = false,
    val appLockPinHash: String = "",
    val updateUrl: String = AppUpdater.DEFAULT_GITHUB_UPDATE_URL
) {
    val fontScale: Float
        get() = FontSizeOption.entries.firstOrNull { it.name == fontSizeOption }?.scale ?: 1.0f
}

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val ACCENT_KEY = stringPreferencesKey("accent_key")
        val FONT_SIZE = stringPreferencesKey("font_size")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val QUIET_HOURS_ENABLED = booleanPreferencesKey("quiet_hours_enabled")
        val QUIET_HOURS_START = stringPreferencesKey("quiet_hours_start")
        val QUIET_HOURS_END = stringPreferencesKey("quiet_hours_end")
        val WEEK_START_DAY = intPreferencesKey("week_start_day")
        val USE_24_HOUR = booleanPreferencesKey("use_24_hour")
        val CUSTOM_DAY_START_HOUR = intPreferencesKey("custom_day_start_hour")
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val APP_LOCK_PIN_HASH = stringPreferencesKey("app_lock_pin_hash")
        val UPDATE_URL = stringPreferencesKey("update_url")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dayFormDataStore.data.map { prefs ->
        UserPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            accentKey = prefs[Keys.ACCENT_KEY] ?: "burgundy",
            fontSizeOption = prefs[Keys.FONT_SIZE] ?: FontSizeOption.MEDIUM.name,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            quietHoursEnabled = prefs[Keys.QUIET_HOURS_ENABLED] ?: true,
            quietHoursStart = prefs[Keys.QUIET_HOURS_START] ?: "22:00",
            quietHoursEnd = prefs[Keys.QUIET_HOURS_END] ?: "07:00",
            weekStartDay = prefs[Keys.WEEK_START_DAY] ?: 1,
            use24HourFormat = prefs[Keys.USE_24_HOUR] ?: false,
            customDayStartHour = prefs[Keys.CUSTOM_DAY_START_HOUR] ?: 0,
            appLockEnabled = prefs[Keys.APP_LOCK_ENABLED] ?: false,
            appLockPinHash = prefs[Keys.APP_LOCK_PIN_HASH] ?: "",
            updateUrl = prefs[Keys.UPDATE_URL]?.takeIf { it.isNotBlank() } ?: AppUpdater.DEFAULT_GITHUB_UPDATE_URL
        )
    }

    suspend fun getSnapshot(): UserPreferences = preferencesFlow.first()

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dayFormDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setAccentKey(key: String) {
        context.dayFormDataStore.edit { it[Keys.ACCENT_KEY] = key }
    }

    suspend fun setFontSize(option: FontSizeOption) {
        context.dayFormDataStore.edit { it[Keys.FONT_SIZE] = option.name }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dayFormDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setQuietHours(enabled: Boolean, start: String, end: String) {
        context.dayFormDataStore.edit {
            it[Keys.QUIET_HOURS_ENABLED] = enabled
            it[Keys.QUIET_HOURS_START] = start
            it[Keys.QUIET_HOURS_END] = end
        }
    }

    suspend fun setWeekStartDay(dayOfWeek: Int) {
        context.dayFormDataStore.edit { it[Keys.WEEK_START_DAY] = dayOfWeek }
    }

    suspend fun setUse24HourFormat(use24Hour: Boolean) {
        context.dayFormDataStore.edit { it[Keys.USE_24_HOUR] = use24Hour }
    }

    suspend fun setCustomDayStartHour(hour: Int) {
        context.dayFormDataStore.edit { it[Keys.CUSTOM_DAY_START_HOUR] = hour.coerceIn(0, 6) }
    }

    suspend fun setAppLock(enabled: Boolean, pinPlain: String? = null) {
        context.dayFormDataStore.edit { prefs ->
            prefs[Keys.APP_LOCK_ENABLED] = enabled
            if (pinPlain != null) {
                prefs[Keys.APP_LOCK_PIN_HASH] = hashPin(pinPlain)
            } else if (!enabled) {
                prefs[Keys.APP_LOCK_PIN_HASH] = ""
            }
        }
    }

    suspend fun setUpdateUrl(url: String) {
        context.dayFormDataStore.edit { it[Keys.UPDATE_URL] = url.trim() }
    }

    suspend fun restoreFrom(snapshot: UserPreferences) {
        context.dayFormDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = snapshot.onboardingCompleted
            prefs[Keys.ACCENT_KEY] = snapshot.accentKey
            prefs[Keys.FONT_SIZE] = snapshot.fontSizeOption
            prefs[Keys.NOTIFICATIONS_ENABLED] = snapshot.notificationsEnabled
            prefs[Keys.QUIET_HOURS_ENABLED] = snapshot.quietHoursEnabled
            prefs[Keys.QUIET_HOURS_START] = snapshot.quietHoursStart
            prefs[Keys.QUIET_HOURS_END] = snapshot.quietHoursEnd
            prefs[Keys.WEEK_START_DAY] = snapshot.weekStartDay
            prefs[Keys.USE_24_HOUR] = snapshot.use24HourFormat
            prefs[Keys.CUSTOM_DAY_START_HOUR] = snapshot.customDayStartHour
            prefs[Keys.APP_LOCK_ENABLED] = snapshot.appLockEnabled
            prefs[Keys.APP_LOCK_PIN_HASH] = snapshot.appLockPinHash
            prefs[Keys.UPDATE_URL] = snapshot.updateUrl
        }
    }

    fun verifyPin(pinPlain: String, storedHash: String): Boolean {
        if (storedHash.isBlank()) return true
        return hashPin(pinPlain) == storedHash
    }

    private fun hashPin(pin: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest("dayform:$pin".toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }
}
