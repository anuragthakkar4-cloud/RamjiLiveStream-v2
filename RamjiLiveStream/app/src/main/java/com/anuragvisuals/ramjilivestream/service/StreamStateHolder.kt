package com.anuragvisuals.ramjilivestream.service

import com.anuragvisuals.ramjilivestream.data.model.LiveStreamStatus
import com.anuragvisuals.ramjilivestream.data.model.StreamConnectionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Shared reactive state bridge between StreamForegroundService,
 * FloatingOverlayService, and Jetpack Compose UI.
 */
object StreamStateHolder {

    private val _status = MutableStateFlow(LiveStreamStatus())
    val status: StateFlow<LiveStreamStatus> = _status.asStateFlow()

    fun updateConnection(state: StreamConnectionState, message: String) {
        _status.update {
            it.copy(
                connectionState = state,
                statusMessage = message,
                elapsedSeconds = if (state == StreamConnectionState.IDLE) 0L else it.elapsedSeconds,
                currentBitrateKbps = if (state == StreamConnectionState.IDLE) 0L else it.currentBitrateKbps
            )
        }
    }

    fun updateBitrate(bitrateBps: Long) {
        _status.update { it.copy(currentBitrateKbps = bitrateBps / 1000L) }
    }

    fun updateMuted(muted: Boolean) {
        _status.update { it.copy(isMuted = muted) }
    }

    fun tickElapsedSecond() {
        _status.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1L) }
    }

    fun reset() {
        _status.value = LiveStreamStatus()
    }
}
