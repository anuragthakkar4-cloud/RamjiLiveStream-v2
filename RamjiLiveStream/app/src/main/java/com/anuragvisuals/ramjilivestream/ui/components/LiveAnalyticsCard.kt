package com.anuragvisuals.ramjilivestream.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.anuragvisuals.ramjilivestream.data.model.LiveAnalyticsData
import com.anuragvisuals.ramjilivestream.data.model.LiveStreamStatus
import com.anuragvisuals.ramjilivestream.data.model.StreamConnectionState
import com.anuragvisuals.ramjilivestream.ui.theme.BorderSubtle
import com.anuragvisuals.ramjilivestream.ui.theme.CrimsonLive
import com.anuragvisuals.ramjilivestream.ui.theme.EmeraldOnline
import com.anuragvisuals.ramjilivestream.ui.theme.RamjiGold
import com.anuragvisuals.ramjilivestream.ui.theme.SurfaceCard
import com.anuragvisuals.ramjilivestream.ui.theme.TextSecondary

@Composable
fun LiveAnalyticsCard(
    isSignedIn: Boolean,
    analytics: LiveAnalyticsData,
    streamStatus: LiveStreamStatus,
    onRefresh: () -> Unit
) {
    val isLive = streamStatus.connectionState == StreamConnectionState.LIVE
    val borderColor = if (isLive) CrimsonLive else BorderSubtle

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Live YouTube Analytics",
                        style = MaterialTheme.typography.titleMedium,
                        color = RamjiGold
                    )
                    Text(
                        text = when {
                            !isSignedIn -> "Sign in with Google to sync real-time stats"
                            analytics.broadcastTitle.isNotBlank() -> analytics.broadcastTitle
                            isLive -> "Polling YouTube Live API..."
                            else -> "Stats activate automatically when live"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                if (isSignedIn) {
                    IconButton(onClick = onRefresh) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh analytics",
                            tint = RamjiGold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricTile(
                    icon = Icons.Default.Visibility,
                    label = "Viewers",
                    value = analytics.concurrentViewers.toString(),
                    tint = CrimsonLive,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    icon = Icons.Default.ThumbUp,
                    label = "Likes",
                    value = analytics.totalLikes.toString(),
                    tint = EmeraldOnline,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    icon = Icons.Default.AccessTime,
                    label = "Duration / Hrs",
                    value = formatDuration(streamStatus.elapsedSeconds),
                    subValue = String.format("%.2f hrs", analytics.watchHours),
                    tint = RamjiGold,
                    modifier = Modifier.weight(1.2f)
                )
            }

            if (!analytics.errorHint.isNullOrBlank() && isSignedIn) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = analytics.errorHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun MetricTile(
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier,
    subValue: String? = null
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        if (subValue != null) {
            Text(
                text = subValue,
                style = MaterialTheme.typography.labelSmall,
                color = RamjiGold
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}

private fun formatDuration(totalSeconds: Long): String {
    val hrs = totalSeconds / 3600
    val mins = (totalSeconds % 3600) / 60
    val secs = totalSeconds % 60
    return if (hrs > 0) {
        String.format("%02d:%02d:%02d", hrs, mins, secs)
    } else {
        String.format("%02d:%02d", mins, secs)
    }
}
