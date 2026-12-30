package com.anuragvisuals.ramjilivestream.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.anuragvisuals.ramjilivestream.ui.theme.BorderSubtle
import com.anuragvisuals.ramjilivestream.ui.theme.CrimsonLive
import com.anuragvisuals.ramjilivestream.ui.theme.RamjiGold
import com.anuragvisuals.ramjilivestream.ui.theme.SurfaceCard
import com.anuragvisuals.ramjilivestream.ui.theme.TextSecondary

@Composable
fun HelpScreen() {
    val context = LocalContext.current
    val supportPhone = "6267150216"
    val supportEmail = "anuragthakkar4@gmail.com"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Support & Contact",
            style = MaterialTheme.typography.headlineSmall,
            color = RamjiGold
        )
        Text(
            text = "Need help setting up YouTube RTMP streaming or troubleshooting audio/overlay permissions? Reach out directly to Anurag Visuals.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column {
                    Text("Mobile No", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Text(supportPhone, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$supportPhone"))
                        context.startActivity(dialIntent)
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonLive)
                ) {
                    Icon(Icons.Default.Call, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Call $supportPhone")
                }

                Spacer(modifier = Modifier.height(4.dp))

                Column {
                    Text("Email", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Text(supportEmail, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }

                OutlinedButton(
                    onClick = {
                        val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:$supportEmail")
                            putExtra(Intent.EXTRA_SUBJECT, "Ramji Live Stream Support")
                        }
                        context.startActivity(emailIntent)
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Email, contentDescription = null, tint = RamjiGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Email $supportEmail", color = RamjiGold)
                }
            }
        }
    }
}
