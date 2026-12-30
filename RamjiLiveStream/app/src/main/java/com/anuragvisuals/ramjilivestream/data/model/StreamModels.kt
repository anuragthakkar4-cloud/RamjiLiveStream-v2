package com.anuragvisuals.ramjilivestream.data.model

enum class QualityPreset(
    val label: String,
    val width: Int,
    val height: Int,
    val fps: Int,
    val videoBitrateKbps: Int,
    val isAdaptive: Boolean = false
) {
    P480_30("480p 30fps", 854, 480, 30, 1500),
    P720_30("720p 30fps", 1280, 720, 30, 3000),
    P720_60("720p 60fps", 1280, 720, 60, 4500),
    P1080_60("1080p 60fps", 1920, 1080, 60, 6000),
    AUTO("Auto (Adaptive)", 1280, 720, 30, 2800, isAdaptive = true);

    companion object {
        fun fromName(name: String?): QualityPreset =
            entries.firstOrNull { it.name == name } ?: P720_30
    }
}

enum class AudioSourceMode(val label: String, val subtitle: String) {
    INTERNAL("Internal Audio", "Game & app audio (Android 10+)"),
    MICROPHONE("Microphone", "Voice commentary only"),
    BOTH("Both (Internal + Mic)", "Game audio + commentary (Android 10+)");

    companion object {
        fun fromName(name: String?): AudioSourceMode =
            entries.firstOrNull { it.name == name } ?: BOTH
    }
}

enum class StreamConnectionState {
    IDLE,
    CONNECTING,
    LIVE,
    RECONNECTING,
    ERROR
}

data class StreamSettings(
    val rtmpUrl: String = DEFAULT_YOUTUBE_RTMP,
    val useCustomRtmp: Boolean = false,
    val streamKey: String = "",
    val qualityPreset: QualityPreset = QualityPreset.P720_30,
    val audioSourceMode: AudioSourceMode = AudioSourceMode.BOTH,
    val internalVolume: Float = 0.85f,
    val micVolume: Float = 0.85f,
    val floatingOverlayEnabled: Boolean = true,
    val keepScreenOn: Boolean = true,
    val autoReconnect: Boolean = true
) {
    fun buildFullEndpoint(): String {
        val base = rtmpUrl.trim().trimEnd('/')
        val key = streamKey.trim()
        return if (key.isBlank()) base else "$base/$key"
    }

    companion object {
        const val DEFAULT_YOUTUBE_RTMP = "rtmp://a.rtmp.youtube.com/live2"
    }
}

data class LiveStreamStatus(
    val connectionState: StreamConnectionState = StreamConnectionState.IDLE,
    val isMuted: Boolean = false,
    val elapsedSeconds: Long = 0L,
    val currentBitrateKbps: Long = 0L,
    val statusMessage: String = "Ready to go live"
)
