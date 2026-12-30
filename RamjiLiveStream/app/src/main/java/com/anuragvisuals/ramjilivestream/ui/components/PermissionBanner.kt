package com.anuragvisuals.ramjilivestream.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.anuragvisuals.ramjilivestream.ui.theme.RamjiGold
import com.anuragvisuals.ramjilivestream.ui.theme.SurfaceCardElevated

@Composable
fun PermissionBanner(
    title: String,
    description: String,
    buttonText: String,
    onGrantClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCardElevated)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall, color = RamjiGold)
                Text(text = description, style = MaterialTheme.typography.bodySmall)
            }
            Button(
                onClick = onGrantClick,
                colors = ButtonDefaults.buttonColors(containerColor = RamjiGold)
            ) {
                Text(text = buttonText, color = MaterialTheme.colorScheme.onSecondary)
            }
        }
    }
}
