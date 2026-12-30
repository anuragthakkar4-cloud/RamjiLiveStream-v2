package com.anuragvisuals.ramjilivestream.viewmodel

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.anuragvisuals.ramjilivestream.data.model.AudioSourceMode
import com.anuragvisuals.ramjilivestream.data.model.LiveAnalyticsData
import com.anuragvisuals.ramjilivestream.data.model.LiveStreamStatus
import com.anuragvisuals.ramjilivestream.data.model.QualityPreset
import com.anuragvisuals.ramjilivestream.data.model.StreamConnectionState
import com.anuragvisuals.ramjilivestream.data.model.StreamSettings
import com.anuragvisuals.ramjilivestream.data.model.YouTubeUserProfile
import com.anuragvisuals.ramjilivestream.data.preferences.StreamPreferencesRepository
import com.anuragvisuals.ramjilivestream.data.youtube.YouTubeAuthManager
import com.anuragvisuals.ramjilivestream.data.youtube.YouTubeRepository
import com.anuragvisuals.ramjilivestream.service.StreamForegroundService
import com.anuragvisuals.ramjilivestream.service.StreamStateHolder
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class StreamViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = StreamPreferencesRepository(application)
    val authManager = YouTubeAuthManager(application)
    private val youtubeRepo = YouTubeRepository(authManager)

    val settings: StateFlow<StreamSettings> = prefsRepo.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StreamSettings()
    )

    val streamStatus: StateFlow<LiveStreamStatus> = StreamStateHolder.status

    private val _userProfile = MutableStateFlow(YouTubeUserProfile())
    val userProfile: StateFlow<YouTubeUserProfile> = _userProfile.asStateFlow()

    private val _analytics = MutableStateFlow(LiveAnalyticsData())
    val analytics: StateFlow<LiveAnalyticsData> = _analytics.asStateFlow()

    private var analyticsPollingJob: Job? = null
    private var accumulatedWatchHours: Double = 0.0

    init {
        restoreGoogleSignIn()
        observeLiveStatusForAnalytics()
    }

    private fun restoreGoogleSignIn() {
        val lastAccount = authManager.getLastSignedInAccount() ?: return
        viewModelScope.launch {
            _userProfile.value = youtubeRepo.fetchUserProfile(lastAccount)
        }
    }

    fun handleGoogleSignInResult(data: Intent?) {
        val result = authManager.parseSignInResult(data)
        result.onSuccess { account ->
            viewModelScope.launch {
                _userProfile.value = youtubeRepo.fetchUserProfile(account)
                refreshAnalyticsOnce()
            }
        }
    }

    fun signOutGoogle() {
        viewModelScope.launch {
            authManager.signOut()
            _userProfile.value = YouTubeUserProfile()
            _analytics.value = LiveAnalyticsData()
            accumulatedWatchHours = 0.0
        }
    }

    private fun observeLiveStatusForAnalytics() {
        viewModelScope.launch {
            streamStatus.collect { status ->
                if (status.connectionState == StreamConnectionState.LIVE) {
                    startAnalyticsPolling()
                } else if (status.connectionState == StreamConnectionState.IDLE) {
                    analyticsPollingJob?.cancel()
                    analyticsPollingJob = null
                }
            }
        }
    }

    private fun startAnalyticsPolling() {
        if (analyticsPollingJob?.isActive == true) return
        analyticsPollingJob = viewModelScope.launch {
            while (isActive) {
                refreshAnalyticsOnce()
                delay(15_000L)
            }
        }
    }

    fun refreshAnalyticsOnce() {
        val account = authManager.getLastSignedInAccount() ?: return
        viewModelScope.launch {
            val latest = youtubeRepo.fetchLiveAnalytics(account, accumulatedWatchHours)
            if (streamStatus.value.connectionState == StreamConnectionState.LIVE) {
                accumulatedWatchHours += (latest.concurrentViewers * 15.0) / 3600.0
            }
            _analytics.value = latest.copy(watchHours = accumulatedWatchHours)
        }
    }

    // --- Preference Updates ---

    fun setRtmpUrl(url: String) = viewModelScope.launch { prefsRepo.updateRtmpUrl(url) }
    fun setUseCustomRtmp(custom: Boolean) = viewModelScope.launch { prefsRepo.updateUseCustomRtmp(custom) }
    fun setStreamKey(key: String) = viewModelScope.launch { prefsRepo.updateStreamKey(key) }
    fun setQualityPreset(preset: QualityPreset) = viewModelScope.launch { prefsRepo.updateQualityPreset(preset) }
    fun setAudioSource(mode: AudioSourceMode) = viewModelScope.launch { prefsRepo.updateAudioSource(mode) }

    fun setInternalVolume(vol: Float) = viewModelScope.launch {
        prefsRepo.updateInternalVolume(vol)
        pushLiveVolumeUpdate(vol, settings.value.micVolume)
    }

    fun setMicVolume(vol: Float) = viewModelScope.launch {
        prefsRepo.updateMicVolume(vol)
        pushLiveVolumeUpdate(settings.value.internalVolume, vol)
    }

    fun setFloatingOverlay(enabled: Boolean) = viewModelScope.launch { prefsRepo.updateFloatingOverlay(enabled) }
    fun setKeepScreenOn(enabled: Boolean) = viewModelScope.launch { prefsRepo.updateKeepScreenOn(enabled) }
    fun setAutoReconnect(enabled: Boolean) = viewModelScope.launch { prefsRepo.updateAutoReconnect(enabled) }

    private fun pushLiveVolumeUpdate(internalVol: Float, micVol: Float) {
        if (streamStatus.value.connectionState != StreamConnectionState.LIVE) return
        val ctx = getApplication<Application>()
        val intent = Intent(ctx, StreamForegroundService::class.java).apply {
            action = StreamForegroundService.ACTION_UPDATE_VOLUME
            putExtra(StreamForegroundService.EXTRA_INTERNAL_VOL, internalVol)
            putExtra(StreamForegroundService.EXTRA_MIC_VOL, micVol)
        }
        ctx.startService(intent)
    }

    // --- Stream Actions ---

    fun startStreamingWithProjection(resultCode: Int, resultData: Intent) {
        val ctx = getApplication<Application>()
        val cfg = settings.value
        val intent = StreamForegroundService.createStartIntent(
            context = ctx,
            resultCode = resultCode,
            resultData = resultData,
            endpoint = cfg.buildFullEndpoint(),
            quality = cfg.qualityPreset,
            audioMode = cfg.audioSourceMode,
            internalVolume = cfg.internalVolume,
            micVolume = cfg.micVolume,
            autoReconnect = cfg.autoReconnect,
            showOverlay = cfg.floatingOverlayEnabled
        )
        ctx.startForegroundService(intent)
    }

    fun stopStreaming() {
        val ctx = getApplication<Application>()
        ctx.startService(Intent(ctx, StreamForegroundService::class.java).apply {
            action = StreamForegroundService.ACTION_STOP_STREAM
        })
    }

    fun toggleMute() {
        val ctx = getApplication<Application>()
        ctx.startService(Intent(ctx, StreamForegroundService::class.java).apply {
            action = StreamForegroundService.ACTION_TOGGLE_MUTE
        })
    }
}
