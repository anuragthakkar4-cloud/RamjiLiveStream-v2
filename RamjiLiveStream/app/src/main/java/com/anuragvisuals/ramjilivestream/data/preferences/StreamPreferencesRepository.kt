package com.anuragvisuals.ramjilivestream.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.anuragvisuals.ramjilivestream.data.model.AudioSourceMode
import com.anuragvisuals.ramjilivestream.data.model.QualityPreset
import com.anuragvisuals.ramjilivestream.data.model.StreamSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.streamDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ramji_live_stream_prefs"
)

class StreamPreferencesRepository(private val context: Context) {

    private object Keys {
        val RTMP_URL = stringPreferencesKey("rtmp_url")
        val USE_CUSTOM_RTMP = booleanPreferencesKey("use_custom_rtmp")
        val STREAM_KEY = stringPreferencesKey("stream_key")
        val QUALITY_PRESET = stringPreferencesKey("quality_preset")
        val AUDIO_SOURCE = stringPreferencesKey("audio_source")
        val INTERNAL_VOLUME = floatPreferencesKey("internal_volume")
        val MIC_VOLUME = floatPreferencesKey("mic_volume")
        val FLOATING_OVERLAY = booleanPreferencesKey("floating_overlay")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val AUTO_RECONNECT = booleanPreferencesKey("auto_reconnect")
    }

    val settingsFlow: Flow<StreamSettings> = context.streamDataStore.data.map { prefs ->
        StreamSettings(
            rtmpUrl = prefs[Keys.RTMP_URL] ?: StreamSettings.DEFAULT_YOUTUBE_RTMP,
            useCustomRtmp = prefs[Keys.USE_CUSTOM_RTMP] ?: false,
            streamKey = prefs[Keys.STREAM_KEY] ?: "",
            qualityPreset = QualityPreset.fromName(prefs[Keys.QUALITY_PRESET]),
            audioSourceMode = AudioSourceMode.fromName(prefs[Keys.AUDIO_SOURCE]),
            internalVolume = prefs[Keys.INTERNAL_VOLUME] ?: 0.85f,
            micVolume = prefs[Keys.MIC_VOLUME] ?: 0.85f,
            floatingOverlayEnabled = prefs[Keys.FLOATING_OVERLAY] ?: true,
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
            autoReconnect = prefs[Keys.AUTO_RECONNECT] ?: true
        )
    }

    suspend fun updateRtmpUrl(url: String) {
        context.streamDataStore.edit { it[Keys.RTMP_URL] = url }
    }

    suspend fun updateUseCustomRtmp(enabled: Boolean) {
        context.streamDataStore.edit { prefs ->
            prefs[Keys.USE_CUSTOM_RTMP] = enabled
            if (!enabled) {
                prefs[Keys.RTMP_URL] = StreamSettings.DEFAULT_YOUTUBE_RTMP
            }
        }
    }

    suspend fun updateStreamKey(key: String) {
        context.streamDataStore.edit { it[Keys.STREAM_KEY] = key }
    }

    suspend fun updateQualityPreset(preset: QualityPreset) {
        context.streamDataStore.edit { it[Keys.QUALITY_PRESET] = preset.name }
    }

    suspend fun updateAudioSource(mode: AudioSourceMode) {
        context.streamDataStore.edit { it[Keys.AUDIO_SOURCE] = mode.name }
    }

    suspend fun updateInternalVolume(volume: Float) {
        context.streamDataStore.edit { it[Keys.INTERNAL_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun updateMicVolume(volume: Float) {
        context.streamDataStore.edit { it[Keys.MIC_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun updateFloatingOverlay(enabled: Boolean) {
        context.streamDataStore.edit { it[Keys.FLOATING_OVERLAY] = enabled }
    }

    suspend fun updateKeepScreenOn(enabled: Boolean) {
        context.streamDataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
    }

    suspend fun updateAutoReconnect(enabled: Boolean) {
        context.streamDataStore.edit { it[Keys.AUTO_RECONNECT] = enabled }
    }
}
