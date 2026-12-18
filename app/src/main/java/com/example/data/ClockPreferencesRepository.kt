package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ClockSettings
import com.example.model.EnvironmentMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.clockDataStore: DataStore<Preferences> by preferencesDataStore(name = "monkey_clock_prefs")

class ClockPreferencesRepository(private val context: Context) {

  private object Keys {
    val USE_24_HOUR = booleanPreferencesKey("use_24_hour")
    val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
    val ENVIRONMENT_MODE = stringPreferencesKey("environment_mode")
    val BATTERY_SAVER = booleanPreferencesKey("battery_saver")
    val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    val HOURLY_SPEECH_ENABLED = booleanPreferencesKey("hourly_speech_enabled")
    val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
    val TAP_COUNT = intPreferencesKey("tap_count")
  }

  val settingsFlow: Flow<ClockSettings> =
    context.clockDataStore.data
      .catch { emit(androidx.datastore.preferences.core.emptyPreferences()) }
      .map { prefs ->
        val modeName = prefs[Keys.ENVIRONMENT_MODE] ?: EnvironmentMode.AUTO.name
        val mode =
          when (modeName) {
            "DAWN" -> EnvironmentMode.MORNING
            "DAY" -> EnvironmentMode.NOON
            else -> EnvironmentMode.entries.firstOrNull { it.name == modeName } ?: EnvironmentMode.AUTO
          }
        ClockSettings(
          use24HourFormat = prefs[Keys.USE_24_HOUR] ?: false,
          showSeconds = prefs[Keys.SHOW_SECONDS] ?: true,
          environmentMode = mode,
          batterySaverEnabled = prefs[Keys.BATTERY_SAVER] ?: false,
          soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
          hourlySpeechEnabled = prefs[Keys.HOURLY_SPEECH_ENABLED] ?: true,
          keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: false,
          tapCount = prefs[Keys.TAP_COUNT] ?: 0,
        )
      }

  suspend fun setUse24Hour(enabled: Boolean) {
    context.clockDataStore.edit { it[Keys.USE_24_HOUR] = enabled }
  }

  suspend fun setShowSeconds(enabled: Boolean) {
    context.clockDataStore.edit { it[Keys.SHOW_SECONDS] = enabled }
  }

  suspend fun setEnvironmentMode(mode: EnvironmentMode) {
    context.clockDataStore.edit { it[Keys.ENVIRONMENT_MODE] = mode.name }
  }

  suspend fun setBatterySaver(enabled: Boolean) {
    context.clockDataStore.edit { it[Keys.BATTERY_SAVER] = enabled }
  }

  suspend fun setSoundEnabled(enabled: Boolean) {
    context.clockDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
  }

  suspend fun setHourlySpeechEnabled(enabled: Boolean) {
    context.clockDataStore.edit { it[Keys.HOURLY_SPEECH_ENABLED] = enabled }
  }

  suspend fun setKeepScreenOn(enabled: Boolean) {
    context.clockDataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
  }

  suspend fun incrementTapCount() {
    context.clockDataStore.edit { prefs ->
      val current = prefs[Keys.TAP_COUNT] ?: 0
      prefs[Keys.TAP_COUNT] = current + 1
    }
  }
}
