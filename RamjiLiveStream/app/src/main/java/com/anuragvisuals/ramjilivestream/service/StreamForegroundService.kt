package com.anuragvisuals.ramjilivestream.service

import android.app.Activity
import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.app.NotificationCompat
import com.anuragvisuals.ramjilivestream.MainActivity
import com.anuragvisuals.ramjilivestream.R
import com.anuragvisuals.ramjilivestream.RamjiLiveApp
import com.anuragvisuals.ramjilivestream.data.model.AudioSourceMode
import com.anuragvisuals.ramjilivestream.data.model.QualityPreset
import com.anuragvisuals.ramjilivestream.data.model.StreamConnectionState
import com.pedro.common.ConnectChecker
import com.pedro.encoder.input.sources.audio.InternalAudioSource
import com.pedro.encoder.input.sources.audio.MicrophoneSource
import com.pedro.encoder.input.sources.audio.MixAudioSource
import com.pedro.encoder.input.sources.audio.NoAudioSource
import com.pedro.encoder.input.sources.video.NoVideoSource
import com.pedro.encoder.input.sources.video.ScreenSource
import com.pedro.library.generic.GenericStream
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class StreamForegroundService : Service(), ConnectChecker {

    companion object {
        private const val TAG = "RamjiStreamService"
        private const val NOTIFICATION_ID = 1001

        const val ACTION_START_STREAM = "com.anuragvisuals.ramjilivestream.ACTION_START_STREAM"
        const val ACTION_STOP_STREAM = "com.anuragvisuals.ramjilivestream.ACTION_STOP_STREAM"
        const val ACTION_TOGGLE_MUTE = "com.anuragvisuals.ramjilivestream.ACTION_TOGGLE_MUTE"
        const val ACTION_UPDATE_VOLUME = "com.anuragvisuals.ramjilivestream.ACTION_UPDATE_VOLUME"

        const val EXTRA_RESULT_CODE = "extra_result_code"
        const val EXTRA_RESULT_DATA = "extra_result_data"
        const val EXTRA_ENDPOINT = "extra_endpoint"
        const val EXTRA_QUALITY = "extra_quality"
        const val EXTRA_AUDIO_MODE = "extra_audio_mode"
        const val EXTRA_INTERNAL_VOL = "extra_internal_vol"
        const val EXTRA_MIC_VOL = "extra_mic_vol"
        const val EXTRA_AUTO_RECONNECT = "extra_auto_reconnect"
        const val EXTRA_SHOW_OVERLAY = "extra_show_overlay"

        fun createStartIntent(
            context: Context,
            resultCode: Int,
            resultData: Intent,
            endpoint: String,
            quality: QualityPreset,
            audioMode: AudioSourceMode,
            internalVolume: Float,
            micVolume: Float,
            autoReconnect: Boolean,
            showOverlay: Boolean
        ): Intent = Intent(context, StreamForegroundService::class.java).apply {
            action = ACTION_START_STREAM
            putExtra(EXTRA_RESULT_CODE, resultCode)
            putExtra(EXTRA_RESULT_DATA, resultData)
            putExtra(EXTRA_ENDPOINT, endpoint)
            putExtra(EXTRA_QUALITY, quality.name)
            putExtra(EXTRA_AUDIO_MODE, audioMode.name)
            putExtra(EXTRA_INTERNAL_VOL, internalVolume)
            putExtra(EXTRA_MIC_VOL, micVolume)
            putExtra(EXTRA_AUTO_RECONNECT, autoReconnect)
            putExtra(EXTRA_SHOW_OVERLAY, showOverlay)
        }
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var timerJob: Job? = null

    private val mediaProjectionManager: MediaProjectionManager by lazy {
        getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
    }

    private var mediaProjection: MediaProjection? = null
    private var genericStream: GenericStream? = null
    private var autoReconnectEnabled: Boolean = true
    private var activeEndpoint: String = ""
    private var currentAudioMode: AudioSourceMode = AudioSourceMode.BOTH

    private val projectionCallback = object : MediaProjection.Callback() {
        override fun onStop() {
            Log.i(TAG, "MediaProjection stopped by system")
            stopStreamAndService()
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        genericStream = GenericStream(baseContext, this, NoVideoSource(), MicrophoneSource()).apply {
            getGlInterface().setForceRender(true, 30)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_STREAM -> handleStartStream(intent)
            ACTION_STOP_STREAM -> stopStreamAndService()
            ACTION_TOGGLE_MUTE -> toggleMute()
            ACTION_UPDATE_VOLUME -> {
                // Volume preferences are persisted via DataStore for session mixing
            }
        }
        return START_NOT_STICKY
    }

    private fun handleStartStream(intent: Intent) {
        val resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, Activity.RESULT_CANCELED)
        val resultData: Intent? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(EXTRA_RESULT_DATA, Intent::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(EXTRA_RESULT_DATA)
        }

        if (resultCode != Activity.RESULT_OK || resultData == null) {
            StreamStateHolder.updateConnection(
                StreamConnectionState.ERROR,
                "Screen capture permission denied"
            )
            stopSelf()
            return
        }

        activeEndpoint = intent.getStringExtra(EXTRA_ENDPOINT).orEmpty()
        val quality = QualityPreset.fromName(intent.getStringExtra(EXTRA_QUALITY))
        currentAudioMode = AudioSourceMode.fromName(intent.getStringExtra(EXTRA_AUDIO_MODE))
        autoReconnectEnabled = intent.getBooleanExtra(EXTRA_AUTO_RECONNECT, true)
        val showOverlay = intent.getBooleanExtra(EXTRA_SHOW_OVERLAY, true)

        promoteToForeground("Preparing ${quality.label} live stream...")

        val projection = mediaProjectionManager.getMediaProjection(resultCode, resultData)
        if (projection == null) {
            StreamStateHolder.updateConnection(
                StreamConnectionState.ERROR,
                "Unable to initialize MediaProjection"
            )
            stopSelf()
            return
        }

        mediaProjection = projection
        projection.registerCallback(projectionCallback, Handler(Looper.getMainLooper()))

        val stream = genericStream ?: return
        try {
            stream.getStreamClient().setReTries(if (autoReconnectEnabled) 8 else 0)
            stream.getGlInterface().setForceRender(true, quality.fps)

            val screenSource = ScreenSource(applicationContext, projection)
            stream.changeVideoSource(screenSource)

            applyAudioSource(stream, projection, currentAudioMode)

            val videoReady = stream.prepareVideo(
                width = quality.width,
                height = quality.height,
                bitrate = quality.videoBitrateKbps * 1000,
                fps = quality.fps,
                iFrameInterval = 2,
                rotation = 0
            )
            val audioReady = stream.prepareAudio(
                sampleRate = 44100,
                isStereo = true,
                bitrate = 128 * 1000,
                echoCanceler = true,
                noiseSuppressor = true
            )

            if (!videoReady || !audioReady) {
                StreamStateHolder.updateConnection(
                    StreamConnectionState.ERROR,
                    "Encoder preparation failed for ${quality.label}"
                )
                stopStreamAndService()
                return
            }

            StreamStateHolder.updateConnection(
                StreamConnectionState.CONNECTING,
                "Connecting to RTMP server..."
            )
            stream.startStream(activeEndpoint)

            if (showOverlay) {
                startService(Intent(this, FloatingOverlayService::class.java))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Stream start failed", e)
            StreamStateHolder.updateConnection(
                StreamConnectionState.ERROR,
                e.localizedMessage ?: "Failed to start stream"
            )
            stopStreamAndService()
        }
    }

    private fun applyAudioSource(
        stream: GenericStream,
        projection: MediaProjection,
        mode: AudioSourceMode
    ) {
        when (mode) {
            AudioSourceMode.MICROPHONE -> {
                stream.changeAudioSource(MicrophoneSource())
            }
            AudioSourceMode.INTERNAL -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    stream.changeAudioSource(InternalAudioSource(projection))
                } else {
                    stream.changeAudioSource(MicrophoneSource())
                }
            }
            AudioSourceMode.BOTH -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    stream.changeAudioSource(MixAudioSource(projection))
                } else {
                    stream.changeAudioSource(MicrophoneSource())
                }
            }
        }
    }

    private fun toggleMute() {
        val stream = genericStream ?: return
        val currentlyMuted = StreamStateHolder.status.value.isMuted
        runCatching {
            if (currentlyMuted) {
                val projection = mediaProjection
                if (projection != null) {
                    applyAudioSource(stream, projection, currentAudioMode)
                } else {
                    stream.changeAudioSource(MicrophoneSource())
                }
                StreamStateHolder.updateMuted(false)
            } else {
                stream.changeAudioSource(NoAudioSource())
                StreamStateHolder.updateMuted(true)
            }
        }
    }

    private fun promoteToForeground(contentText: String) {
        val notification = buildNotification(contentText)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION or
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
            } else {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
            }
            startForeground(NOTIFICATION_ID, notification, fgsType)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun buildNotification(contentText: String): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val openPending = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, StreamForegroundService::class.java).apply {
            action = ACTION_STOP_STREAM
        }
        val stopPending = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, RamjiLiveApp.STREAM_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_ramji_logo)
            .setContentTitle("Ramji Live Stream")
            .setContentText(contentText)
            .setOngoing(true)
            .setContentIntent(openPending)
            .addAction(android.R.drawable.ic_media_pause, "Stop Live", stopPending)
            .build()
    }

    private fun startDurationTicker() {
        timerJob?.cancel()
        timerJob = serviceScope.launch {
            while (isActive) {
                delay(1000L)
                StreamStateHolder.tickElapsedSecond()
            }
        }
    }

    private fun stopStreamAndService() {
        timerJob?.cancel()
        runCatching {
            if (genericStream?.isStreaming == true) {
                genericStream?.stopStream()
            }
        }
        runCatching {
            mediaProjection?.unregisterCallback(projectionCallback)
            mediaProjection?.stop()
        }
        mediaProjection = null
        stopService(Intent(this, FloatingOverlayService::class.java))
        StreamStateHolder.reset()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        timerJob?.cancel()
        serviceScope.cancel()
        runCatching { genericStream?.release() }
        genericStream = null
        super.onDestroy()
    }

    override fun onConnectionStarted(url: String) {
        StreamStateHolder.updateConnection(
            StreamConnectionState.CONNECTING,
            "Handshaking with RTMP server..."
        )
    }

    override fun onConnectionSuccess() {
        StreamStateHolder.updateConnection(StreamConnectionState.LIVE, "LIVE ON AIR")
        promoteToForeground("Live streaming your screen")
        startDurationTicker()
    }

    override fun onNewBitrate(bitrate: Long) {
        StreamStateHolder.updateBitrate(bitrate)
    }

    override fun onConnectionFailed(reason: String) {
        if (autoReconnectEnabled && genericStream?.getStreamClient()?.reTry(3000L, reason, null) == true) {
            StreamStateHolder.updateConnection(
                StreamConnectionState.RECONNECTING,
                "Network drop — reconnecting..."
            )
        } else {
            StreamStateHolder.updateConnection(
                StreamConnectionState.ERROR,
                "Connection failed: $reason"
            )
            stopStreamAndService()
        }
    }

    override fun onDisconnect() {
        timerJob?.cancel()
        StreamStateHolder.updateConnection(StreamConnectionState.IDLE, "Stream disconnected")
    }

    override fun onAuthError() {
        StreamStateHolder.updateConnection(
            StreamConnectionState.ERROR,
            "RTMP Auth failed — check Stream Key"
        )
        stopStreamAndService()
    }

    override fun onAuthSuccess() {
        Log.i(TAG, "RTMP Auth Success")
    }
}
