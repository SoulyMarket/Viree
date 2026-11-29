package com.ridecrew.app.data.settings

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "ridecrew_settings")

data class AppSettings(
    /** Share live GPS with the party. Only ever applies during an active ride. */
    val shareLocation: Boolean = true,
    val medicalInAlerts: Boolean = false,
    val crashDetection: Boolean = true,
    val silentPhoneWarning: Boolean = true,
    val countdownSeconds: Int = DEFAULT_COUNTDOWN,
    val smsFallback: Boolean = true,
) {
    companion object {
        const val DEFAULT_COUNTDOWN = 30
        const val MIN_COUNTDOWN = 10
        const val MAX_COUNTDOWN = 60
    }
}

/** Local settings in DataStore. */
class SettingsRepository(private val context: Context) {
    private object K {
        val share = booleanPreferencesKey("share_location")
        val medical = booleanPreferencesKey("medical_in_alerts")
        val crash = booleanPreferencesKey("crash_detection")
        val silent = booleanPreferencesKey("silent_phone_warning")
        val countdown = intPreferencesKey("countdown_seconds")
        val smsFallback = intPreferencesKey("sms_fallback")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { it.toSettings() }

    suspend fun current(): AppSettings = settings.first()

    suspend fun setShareLocation(v: Boolean) = edit { it[K.share] = v }
    suspend fun setMedicalInAlerts(v: Boolean) = edit { it[K.medical] = v }
    suspend fun setCrashDetection(v: Boolean) = edit { it[K.crash] = v }
    suspend fun setSilentPhoneWarning(v: Boolean) = edit { it[K.silent] = v }
    suspend fun setSmsFallback(v: Boolean) = edit { it[K.smsFallback] = if (v) 1 else 0 }
    suspend fun setCountdown(seconds: Int) = edit {
        it[K.countdown] = seconds.coerceIn(AppSettings.MIN_COUNTDOWN, AppSettings.MAX_COUNTDOWN)
    }

    private suspend fun edit(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        context.dataStore.edit { block(it) }
    }

    private fun Preferences.toSettings() = AppSettings(
        shareLocation = this[K.share] ?: true,
        medicalInAlerts = this[K.medical] ?: false,
        crashDetection = this[K.crash] ?: true,
        silentPhoneWarning = this[K.silent] ?: true,
        countdownSeconds = (this[K.countdown] ?: AppSettings.DEFAULT_COUNTDOWN)
            .coerceIn(AppSettings.MIN_COUNTDOWN, AppSettings.MAX_COUNTDOWN),
        smsFallback = (this[K.smsFallback] ?: 1) == 1,
    )
}
