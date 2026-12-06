package uz.yuki.companion.core.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.yukiDataStore: DataStore<Preferences> by preferencesDataStore(name = "yuki_settings")

class YukiPreferencesDataStore(private val context: Context) {

    private object Keys {
        val NICKNAME = stringPreferencesKey("user_nickname")
        val OVERLAY_ENABLED = booleanPreferencesKey("overlay_enabled")
        val OVERLAY_MINIMIZED = booleanPreferencesKey("overlay_minimized")
        val OVERLAY_X = intPreferencesKey("overlay_x")
        val OVERLAY_Y = intPreferencesKey("overlay_y")
        val CHARACTER_SCALE = floatPreferencesKey("character_scale")
        val CHARACTER_ALPHA = floatPreferencesKey("character_alpha")
        val TARGET_FPS = intPreferencesKey("target_fps")
        val IDLE_FPS = intPreferencesKey("idle_fps")
        val BATTERY_SAVER_MODE = booleanPreferencesKey("battery_saver_mode")
        val ACTIVITY_FREQUENCY = floatPreferencesKey("activity_frequency")
        val IDLE_DURATION_SEC = intPreferencesKey("idle_duration_sec")
        val SLEEP_MODE = booleanPreferencesKey("sleep_mode")
        val DND_ENABLED = booleanPreferencesKey("dnd_enabled")
        val EDGE_HIDING = booleanPreferencesKey("edge_hiding")
        val GESTURE_SENSITIVITY = floatPreferencesKey("gesture_sensitivity")
        val AUDIO_MUTED = booleanPreferencesKey("audio_muted")
        val SFX_VOLUME = floatPreferencesKey("sfx_volume")
        val TTS_ENABLED = booleanPreferencesKey("tts_enabled")
        val TTS_VOLUME = floatPreferencesKey("tts_volume")
    }

    val settingsFlow: Flow<UserSettings> = context.yukiDataStore.data.map { prefs ->
        UserSettings(
            userNickname = prefs[Keys.NICKNAME] ?: "Do'stim",
            overlayEnabled = prefs[Keys.OVERLAY_ENABLED] ?: false,
            overlayMinimized = prefs[Keys.OVERLAY_MINIMIZED] ?: false,
            overlayX = prefs[Keys.OVERLAY_X] ?: 120,
            overlayY = prefs[Keys.OVERLAY_Y] ?: 360,
            characterScale = prefs[Keys.CHARACTER_SCALE] ?: 1.0f,
            characterAlpha = prefs[Keys.CHARACTER_ALPHA] ?: 1.0f,
            targetFps = prefs[Keys.TARGET_FPS] ?: 30,
            idleFps = prefs[Keys.IDLE_FPS] ?: 12,
            batterySaverMode = prefs[Keys.BATTERY_SAVER_MODE] ?: false,
            activityFrequency = prefs[Keys.ACTIVITY_FREQUENCY] ?: 0.6f,
            idleDurationSeconds = prefs[Keys.IDLE_DURATION_SEC] ?: 10,
            sleepModeEnabled = prefs[Keys.SLEEP_MODE] ?: false,
            dndEnabled = prefs[Keys.DND_ENABLED] ?: false,
            edgeHidingEnabled = prefs[Keys.EDGE_HIDING] ?: true,
            gestureSensitivity = prefs[Keys.GESTURE_SENSITIVITY] ?: 0.7f,
            audioMuted = prefs[Keys.AUDIO_MUTED] ?: false,
            sfxVolume = prefs[Keys.SFX_VOLUME] ?: 0.65f,
            ttsEnabled = prefs[Keys.TTS_ENABLED] ?: false,
            ttsVolume = prefs[Keys.TTS_VOLUME] ?: 0.8f
        )
    }

    suspend fun updateOverlayPosition(x: Int, y: Int) {
        context.yukiDataStore.edit {
            it[Keys.OVERLAY_X] = x
            it[Keys.OVERLAY_Y] = y
        }
    }

    suspend fun setOverlayEnabled(enabled: Boolean) {
        context.yukiDataStore.edit { it[Keys.OVERLAY_ENABLED] = enabled }
    }

    suspend fun setOverlayMinimized(minimized: Boolean) {
        context.yukiDataStore.edit { it[Keys.OVERLAY_MINIMIZED] = minimized }
    }

    suspend fun setNickname(nickname: String) {
        context.yukiDataStore.edit {
            it[Keys.NICKNAME] = nickname.trim().ifEmpty { "Do'stim" }
        }
    }

    suspend fun updateAppearance(scale: Float, alpha: Float, targetFps: Int, batterySaver: Boolean) {
        context.yukiDataStore.edit {
            it[Keys.CHARACTER_SCALE] = scale.coerceIn(0.6f, 1.6f)
            it[Keys.CHARACTER_ALPHA] = alpha.coerceIn(0.4f, 1.0f)
            it[Keys.TARGET_FPS] = targetFps.coerceIn(15, 60)
            it[Keys.BATTERY_SAVER_MODE] = batterySaver
        }
    }

    suspend fun updateBehavior(
        activityFrequency: Float,
        idleDurationSeconds: Int,
        sleepMode: Boolean,
        dndEnabled: Boolean,
        edgeHiding: Boolean,
        gestureSensitivity: Float
    ) {
        context.yukiDataStore.edit {
            it[Keys.ACTIVITY_FREQUENCY] = activityFrequency.coerceIn(0f, 1f)
            it[Keys.IDLE_DURATION_SEC] = idleDurationSeconds.coerceIn(3, 60)
            it[Keys.SLEEP_MODE] = sleepMode
            it[Keys.DND_ENABLED] = dndEnabled
            it[Keys.EDGE_HIDING] = edgeHiding
            it[Keys.GESTURE_SENSITIVITY] = gestureSensitivity.coerceIn(0.2f, 1.0f)
        }
    }

    suspend fun updateAudio(muted: Boolean, sfxVolume: Float, ttsEnabled: Boolean, ttsVolume: Float) {
        context.yukiDataStore.edit {
            it[Keys.AUDIO_MUTED] = muted
            it[Keys.SFX_VOLUME] = sfxVolume.coerceIn(0f, 1f)
            it[Keys.TTS_ENABLED] = ttsEnabled
            it[Keys.TTS_VOLUME] = ttsVolume.coerceIn(0f, 1f)
        }
    }

    suspend fun resetAll() {
        context.yukiDataStore.edit { it.clear() }
    }
}
