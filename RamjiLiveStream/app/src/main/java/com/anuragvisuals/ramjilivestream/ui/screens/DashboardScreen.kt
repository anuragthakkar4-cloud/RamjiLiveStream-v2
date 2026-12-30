package com.anuragvisuals.ramjilivestream.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.anuragvisuals.ramjilivestream.data.model.AudioSourceMode
import com.anuragvisuals.ramjilivestream.data.model.LiveAnalyticsData
import com.anuragvisuals.ramjilivestream.data.model.LiveStreamStatus
import com.anuragvisuals.ramjilivestream.data.model.QualityPreset
import com.anuragvisuals.ramjilivestream.data.model.StreamConnectionState
import com.anuragvisuals.ramjilivestream.data.model.StreamSettings
import com.anuragvisuals.ramjilivestream.data.model.YouTubeUserProfile
import com.anuragvisuals.ramjilivestream.ui.components.LiveAnalyticsCard
import com.anuragvisuals.ramjilivestream.ui.components.PermissionBanner
import com.anuragvisuals.ramjilivestream.ui.theme.BorderSubtle
import com.anuragvisuals.ramjilivestream.ui.theme.CrimsonLive
import com.anuragvisuals.ramjilivestream.ui.theme.EmeraldOnline
import com.anuragvisuals.ramjilivestream.ui.theme.RamjiGold
import com.anuragvisuals.ramjilivestream.ui.theme.SurfaceCard
import com.anuragvisuals.ramjilivestream.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    settings: StreamSettings,
    streamStatus: LiveStreamStatus,
    userProfile: YouTubeUserProfile,
    analytics: LiveAnalyticsData,
    hasAudioAndNotificationPerms: Boolean,
    hasOverlayPermission: Boolean,
    onRequestRuntimePerms: () -> Unit,
    onRequestOverlayPerm: () -> Unit,
    onGoogleSignInClick: () -> Unit,
    onGoogleSignOutClick: () -> Unit,
    onRefreshAnalytics: () -> Unit,
    onRtmpUrlChange: (String) -> Unit,
    onUseCustomRtmpChange: (Boolean) -> Unit,
    onStreamKeyChange: (String) -> Unit,
    onQualityChange: (QualityPreset) -> Unit,
    onAudioModeChange: (AudioSourceMode) -> Unit,
    onInternalVolumeChange: (Float) -> Unit,
    onMicVolumeChange: (Float) -> Unit,
    onStartLiveClick: () -> Unit,
    onStopLiveClick: () -> Unit,
    onToggleMuteClick: () -> Unit
) {
    val isLive = streamStatus.connectionState == StreamConnectionState.LIVE ||
        streamStatus.connectionState == StreamConnectionState.CONNECTING ||
        streamStatus.connectionState == StreamConnectionState.RECONNECTING

    var showStreamKey by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Runtime Permissions Warnings
        if (!hasAudioAndNotificationPerms) {
            PermissionBanner(
                title = "Mic & Notification Permission",
                description = "Required to capture voice commentary and keep live stream active.",
                buttonText = "Grant",
                onGrantClick = onRequestRuntimePerms
            )
        }
        if (settings.floatingOverlayEnabled && !hasOverlayPermission) {
            PermissionBanner(
                title = "Floating Overlay Permission",
                description = "Allow Display Over Other Apps to control live stream inside games.",
                buttonText = "Enable",
                onGrantClick = onRequestOverlayPerm
            )
        }

        // Google / YouTube Channel Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (userProfile.isSignedIn && !userProfile.avatarUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = userProfile.avatarUrl,
                            contentDescription = "YouTube Channel Avatar",
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = null,
                            tint = RamjiGold,
                            modifier = Modifier.size(42.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (userProfile.isSignedIn) userProfile.channelTitle else "Link YouTube Channel",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (userProfile.isSignedIn) userProfile.accountEmail else "Sign in via Google OAuth 2.0",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                if (userProfile.isSignedIn) {
                    OutlinedButton(onClick = onGoogleSignOutClick) {
                        Text("Sign Out")
                    }
                } else {
                    Button(
                        onClick = onGoogleSignInClick,
                        colors = ButtonDefaults.buttonColors(containerColor = RamjiGold)
                    ) {
                        Text("Sign In", color = MaterialTheme.colorScheme.onSecondary)
                    }
                }
            }
        }

        // Live Analytics Card
        LiveAnalyticsCard(
            isSignedIn = userProfile.isSignedIn,
            analytics = analytics,
            streamStatus = streamStatus,
            onRefresh = onRefreshAnalytics
        )

        // Broadcast Destination Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Broadcast Destination",
                        style = MaterialTheme.typography.titleMedium,
                        color = RamjiGold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Custom RTMP", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = settings.useCustomRtmp,
                            onCheckedChange = onUseCustomRtmpChange,
                            enabled = !isLive
                        )
                    }
                }

                OutlinedTextField(
                    value = settings.rtmpUrl,
                    onValueChange = onRtmpUrlChange,
                    label = { Text(if (settings.useCustomRtmp) "Custom RTMP Server URL" else "YouTube RTMP URL") },
                    enabled = settings.useCustomRtmp && !isLive,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = settings.streamKey,
                    onValueChange = onStreamKeyChange,
                    label = { Text("YouTube Stream Key") },
                    placeholder = { Text("xxxx-xxxx-xxxx-xxxx-xxxx") },
                    enabled = !isLive,
                    singleLine = true,
                    visualTransformation = if (showStreamKey) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        IconButton(onClick = { showStreamKey = !showStreamKey }) {
                            Icon(
                                imageVector = if (showStreamKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle stream key visibility"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Quality Presets Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Video Quality Preset",
                    style = MaterialTheme.typography.titleMedium,
                    color = RamjiGold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QualityPreset.entries.forEach { preset ->
                        FilterChip(
                            selected = settings.qualityPreset == preset,
                            onClick = { if (!isLive) onQualityChange(preset) },
                            label = { Text(preset.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CrimsonLive,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
                Text(
                    text = "Target: ${settings.qualityPreset.width}x${settings.qualityPreset.height} @ ${settings.qualityPreset.fps}fps • ${settings.qualityPreset.videoBitrateKbps} kbps",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }

        // Audio Source & Volume Mixer Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.GraphicEq, contentDescription = null, tint = RamjiGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Audio Source & Mixer",
                        style = MaterialTheme.typography.titleMedium,
                        color = RamjiGold
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AudioSourceMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.audioSourceMode == mode,
                            onClick = { if (!isLive) onAudioModeChange(mode) },
                            label = { Text(mode.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RamjiGold,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                            )
                        )
                    }
                }

                if (settings.audioSourceMode == AudioSourceMode.INTERNAL ||
                    settings.audioSourceMode == AudioSourceMode.BOTH
                ) {
                    Text(
                        text = "Internal Audio Volume: ${(settings.internalVolume * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Slider(
                        value = settings.internalVolume,
                        onValueChange = onInternalVolumeChange,
                        colors = SliderDefaults.colors(thumbColor = RamjiGold, activeTrackColor = RamjiGold)
                    )
                }

                if (settings.audioSourceMode == AudioSourceMode.MICROPHONE ||
                    settings.audioSourceMode == AudioSourceMode.BOTH
                ) {
                    Text(
                        text = "Microphone Volume: ${(settings.micVolume * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Slider(
                        value = settings.micVolume,
                        onValueChange = onMicVolumeChange,
                        colors = SliderDefaults.colors(thumbColor = CrimsonLive, activeTrackColor = CrimsonLive)
                    )
                }
            }
        }

        // Primary Go Live / Stop Live Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isLive) {
                OutlinedButton(
                    onClick = onToggleMuteClick,
                    modifier = Modifier.height(54.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = if (streamStatus.isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = "Mute Mic",
                        tint = if (streamStatus.isMuted) CrimsonLive else EmeraldOnline
                    )
                }
            }

            Button(
                onClick = { if (isLive) onStopLiveClick() else onStartLiveClick() },
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                enabled = isLive || settings.streamKey.isNotBlank() || settings.useCustomRtmp,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isLive) SurfaceCard else CrimsonLive
                ),
                border = if (isLive) BorderStroke(1.5.dp, CrimsonLive) else null
            ) {
                Icon(
                    imageVector = if (isLive) Icons.Default.Stop else Icons.Default.PlayArrow,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isLive) "STOP LIVE STREAM" else "GO LIVE NOW",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Text(
            text = "Status: ${streamStatus.statusMessage}" +
                if (streamStatus.currentBitrateKbps > 0) " (${streamStatus.currentBitrateKbps} kbps)" else "",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}
