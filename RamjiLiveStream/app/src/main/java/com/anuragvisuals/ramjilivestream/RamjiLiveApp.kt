package com.anuragvisuals.ramjilivestream

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class RamjiLiveApp : Application() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                STREAM_CHANNEL_ID,
                "Ramji Live Stream Broadcast",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Active screen capture and RTMP live streaming status"
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val STREAM_CHANNEL_ID = "ramji_live_stream_channel"
    }
}
