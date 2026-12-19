package com.goulvant.camsync.data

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

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "camsync_prefs")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val ACTION_CAM_FPS = intPreferencesKey("action_cam_fps")
        val COUNTDOWN_STYLE = stringPreferencesKey("countdown_style")
        val SHOW_DATA_SCREEN = booleanPreferencesKey("show_data_screen")
        val SHOW_SLATE_BEFORE = booleanPreferencesKey("show_slate_before")
        val SLATE_BEFORE_SECONDS = intPreferencesKey("slate_before_seconds")
        val SHOW_SLATE_AFTER = booleanPreferencesKey("show_slate_after")
        val SLATE_AFTER_SECONDS = intPreferencesKey("slate_after_seconds")
        val USE_CUSTOM_BRIGHTNESS = booleanPreferencesKey("use_custom_brightness")
        val CLAP_BRIGHTNESS_PERCENT = intPreferencesKey("clap_brightness_percent")
        val BEEP_FREQUENCY_HZ = intPreferencesKey("beep_frequency_hz")
        val AUDIO_OFFSET_MS = intPreferencesKey("audio_offset_ms")
        val START_DELAY_SECONDS = intPreferencesKey("start_delay_seconds")
        val VOLUME_KEY_TRIGGER = booleanPreferencesKey("volume_key_trigger")

        val FLIGHT_NUMBER = intPreferencesKey("flight_number")
        val LOCATION = stringPreferencesKey("location")
        val DRONE = stringPreferencesKey("drone")
        val PILOT = stringPreferencesKey("pilot")
        val NOTES = stringPreferencesKey("notes")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            actionCamFps = ActionCamFps.fromInt(prefs[Keys.ACTION_CAM_FPS] ?: 60),
            countdownStyle = CountdownStyle.fromId(prefs[Keys.COUNTDOWN_STYLE]),
            showDataScreen = prefs[Keys.SHOW_DATA_SCREEN] ?: true,
            showSlateBefore = prefs[Keys.SHOW_SLATE_BEFORE] ?: true,
            slateBeforeSeconds = (prefs[Keys.SLATE_BEFORE_SECONDS] ?: 2).coerceIn(1, 5),
            showSlateAfter = prefs[Keys.SHOW_SLATE_AFTER] ?: true,
            slateAfterSeconds = (prefs[Keys.SLATE_AFTER_SECONDS] ?: 2).coerceIn(1, 5),
            useCustomBrightness = prefs[Keys.USE_CUSTOM_BRIGHTNESS] ?: true,
            clapBrightnessPercent = (prefs[Keys.CLAP_BRIGHTNESS_PERCENT] ?: 100).coerceIn(20, 100),
            beepFrequencyHz = (prefs[Keys.BEEP_FREQUENCY_HZ] ?: 1000).coerceIn(500, 4000),
            audioOffsetMs = (prefs[Keys.AUDIO_OFFSET_MS] ?: 0).coerceIn(-100, 100),
            startDelaySeconds = prefs[Keys.START_DELAY_SECONDS] ?: 0,
            volumeKeyTriggerEnabled = prefs[Keys.VOLUME_KEY_TRIGGER] ?: true,
            flightInfo = FlightInfo(
                flightNumber = (prefs[Keys.FLIGHT_NUMBER] ?: 1).coerceAtLeast(1),
                location = prefs[Keys.LOCATION] ?: "",
                drone = prefs[Keys.DRONE] ?: "",
                pilot = prefs[Keys.PILOT] ?: "",
                notes = prefs[Keys.NOTES] ?: ""
            )
        )
    }

    suspend fun updateActionCamFps(fps: ActionCamFps) {
        context.dataStore.edit { it[Keys.ACTION_CAM_FPS] = fps.fps }
    }

    suspend fun updateCountdownStyle(style: CountdownStyle) {
        context.dataStore.edit { it[Keys.COUNTDOWN_STYLE] = style.id }
    }

    suspend fun updateShowDataScreen(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_DATA_SCREEN] = enabled }
    }

    suspend fun updateShowSlateBefore(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_SLATE_BEFORE] = enabled }
    }

    suspend fun updateSlateBeforeSeconds(seconds: Int) {
        context.dataStore.edit { it[Keys.SLATE_BEFORE_SECONDS] = seconds.coerceIn(1, 5) }
    }

    suspend fun updateShowSlateAfter(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_SLATE_AFTER] = enabled }
    }

    suspend fun updateSlateAfterSeconds(seconds: Int) {
        context.dataStore.edit { it[Keys.SLATE_AFTER_SECONDS] = seconds.coerceIn(1, 5) }
    }

    suspend fun updateUseCustomBrightness(enabled: Boolean) {
        context.dataStore.edit { it[Keys.USE_CUSTOM_BRIGHTNESS] = enabled }
    }

    suspend fun updateClapBrightnessPercent(percent: Int) {
        context.dataStore.edit { it[Keys.CLAP_BRIGHTNESS_PERCENT] = percent.coerceIn(20, 100) }
    }

    suspend fun updateBeepFrequencyHz(hz: Int) {
        context.dataStore.edit { it[Keys.BEEP_FREQUENCY_HZ] = hz.coerceIn(500, 4000) }
    }

    suspend fun updateAudioOffsetMs(offsetMs: Int) {
        context.dataStore.edit { it[Keys.AUDIO_OFFSET_MS] = offsetMs.coerceIn(-100, 100) }
    }

    suspend fun updateStartDelaySeconds(seconds: Int) {
        context.dataStore.edit { it[Keys.START_DELAY_SECONDS] = seconds.coerceAtLeast(0) }
    }

    suspend fun updateVolumeKeyTrigger(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VOLUME_KEY_TRIGGER] = enabled }
    }

    suspend fun updateFlightInfo(info: FlightInfo) {
        context.dataStore.edit {
            it[Keys.FLIGHT_NUMBER] = info.flightNumber.coerceAtLeast(1)
            it[Keys.LOCATION] = info.location
            it[Keys.DRONE] = info.drone
            it[Keys.PILOT] = info.pilot
            it[Keys.NOTES] = info.notes
        }
    }
}
