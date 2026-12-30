package com.anuragvisuals.ramjilivestream.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.anuragvisuals.ramjilivestream.data.model.StreamSettings
import com.anuragvisuals.ramjilivestream.ui.theme.BorderSubtle
import com.anuragvisuals.ramjilivestream.ui.theme.RamjiGold
import com.anuragvisuals.ramjilivestream.ui.theme.SurfaceCard
import com.anuragvisuals.ramjilivestream.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    settings: StreamSettings,
    onFloatingOverlayChange: (Boolean) -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onAutoReconnectChange: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Streaming Controls",
                    style = MaterialTheme.typography.titleMedium,
                    color = RamjiGold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                SettingToggleRow(
                    title = "Floating Overlay Widget",
                    subtitle = "Show quick Start/Stop, Mute, and Return controls over games",
                    checked = settings.floatingOverlayEnabled,
                    onCheckedChange = onFloatingOverlayChange
                )
                HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(vertical = 10.dp))

                SettingToggleRow(
                    title = "Keep Screen On",
                    subtitle = "Prevent device display from dimming while in dashboard",
                    checked = settings.keepScreenOn,
                    onCheckedChange = onKeepScreenOnChange
                )
                HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(vertical = 10.dp))

                SettingToggleRow(
                    title = "Auto-Reconnect on Drop",
                    subtitle = "Automatically retry RTMP connection on brief network loss",
                    checked = settings.autoReconnect,
                    onCheckedChange = onAutoReconnectChange
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Saved Defaults (DataStore)",
                    style = MaterialTheme.typography.titleMedium,
                    color = RamjiGold
                )
                Text(
                    text = "Default Video Quality: ${settings.qualityPreset.label}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Default Audio Source: ${settings.audioSourceMode.label}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Internal Volume: ${(settings.internalVolume * 100).toInt()}% • Mic Volume: ${(settings.micVolume * 100).toInt()}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
