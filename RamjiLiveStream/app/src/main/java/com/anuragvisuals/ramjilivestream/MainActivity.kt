package com.anuragvisuals.ramjilivestream

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.anuragvisuals.ramjilivestream.ui.navigation.RamjiLiveRoot
import com.anuragvisuals.ramjilivestream.ui.theme.RamjiLiveStreamTheme
import com.anuragvisuals.ramjilivestream.viewmodel.StreamViewModel

class MainActivity : ComponentActivity() {

    private val streamViewModel: StreamViewModel by viewModels()

    private var hasRuntimePermissions by mutableStateOf(false)
    private var hasOverlayPermission by mutableStateOf(false)

    private val runtimePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        refreshPermissionFlags()
    }

    private val overlaySettingsLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        refreshPermissionFlags()
    }

    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        streamViewModel.handleGoogleSignInResult(result.data)
    }

    private val mediaProjectionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        if (result.resultCode == RESULT_OK && data != null) {
            streamViewModel.startStreamingWithProjection(result.resultCode, data)
        } else {
            Toast.makeText(this, "Screen capture consent cancelled", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        refreshPermissionFlags()

        setContent {
            val settings by streamViewModel.settings.collectAsState()
            val streamStatus by streamViewModel.streamStatus.collectAsState()
            val userProfile by streamViewModel.userProfile.collectAsState()
            val analytics by streamViewModel.analytics.collectAsState()

            LaunchedEffect(settings.keepScreenOn) {
                if (settings.keepScreenOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            RamjiLiveStreamTheme {
                RamjiLiveRoot(
                    viewModel = streamViewModel,
                    settings = settings,
                    streamStatus = streamStatus,
                    userProfile = userProfile,
                    analytics = analytics,
                    hasAudioAndNotificationPerms = hasRuntimePermissions,
                    hasOverlayPermission = hasOverlayPermission,
                    onRequestRuntimePerms = { requestMissingRuntimePermissions() },
                    onRequestOverlayPerm = { requestOverlayPermission() },
                    onGoogleSignInClick = {
                        googleSignInLauncher.launch(streamViewModel.authManager.getSignInIntent())
                    },
                    onRequestStartLive = { initiateLiveStreamConsent() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshPermissionFlags()
    }

    private fun refreshPermissionFlags() {
        val micGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        val notifGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        hasRuntimePermissions = micGranted && notifGranted
        hasOverlayPermission = Settings.canDrawOverlays(this)
    }

    private fun requestMissingRuntimePermissions() {
        val perms = buildList {
            add(Manifest.permission.RECORD_AUDIO)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        runtimePermissionLauncher.launch(perms.toTypedArray())
    }

    private fun requestOverlayPermission() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        )
        overlaySettingsLauncher.launch(intent)
    }

    private fun initiateLiveStreamConsent() {
        if (!hasRuntimePermissions) {
            requestMissingRuntimePermissions()
            Toast.makeText(this, "Please grant Mic & Notification permissions first", Toast.LENGTH_SHORT).show()
            return
        }
        val projectionManager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        mediaProjectionLauncher.launch(projectionManager.createScreenCaptureIntent())
    }
}
