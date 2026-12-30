package com.anuragvisuals.ramjilivestream.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.anuragvisuals.ramjilivestream.R
import com.anuragvisuals.ramjilivestream.ui.theme.BorderSubtle
import com.anuragvisuals.ramjilivestream.ui.theme.RamjiGold
import com.anuragvisuals.ramjilivestream.ui.theme.SurfaceCard
import com.anuragvisuals.ramjilivestream.ui.theme.TextSecondary

@Composable
fun AppInfoScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Image(
            painter = painterResource(id = R.drawable.ic_ramji_logo),
            contentDescription = "Ramji Live Stream Emblem",
            modifier = Modifier.size(136.dp)
        )

        Text(
            text = "Ramji Live Stream",
            style = MaterialTheme.typography.headlineSmall,
            color = RamjiGold
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                InfoRow(label = "App Name", value = "Ramji Live Stream")
                HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(vertical = 12.dp))
                InfoRow(label = "App Version", value = "v1.0.0")
                HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(vertical = 12.dp))
                InfoRow(label = "Developer Name", value = "Anurag Visuals")
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}
