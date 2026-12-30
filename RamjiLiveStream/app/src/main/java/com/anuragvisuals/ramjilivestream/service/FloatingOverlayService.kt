package com.anuragvisuals.ramjilivestream.service

import android.annotation.SuppressLint
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.anuragvisuals.ramjilivestream.MainActivity
import com.anuragvisuals.ramjilivestream.R
import com.anuragvisuals.ramjilivestream.data.model.StreamConnectionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Draggable Floating Overlay Control Widget (SYSTEM_ALERT_WINDOW)
 * Quick Controls: Start/Stop Stream, Mute/Unmute Mic, Return to App, Collapse/Expand.
 */
class FloatingOverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var overlayRoot: LinearLayout? = null
    private var controlsContainer: LinearLayout? = null
    private var statusBadge: TextView? = null
    private var muteButton: ImageButton? = null
    private var stopButton: ImageButton? = null

    private var isExpanded = true
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        attachOverlayView()
        observeStreamState()
    }

    private fun dp(value: Int): Int = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        value.toFloat(),
        resources.displayMetrics
    ).toInt()

    @SuppressLint("ClickableViewAccessibility")
    private fun attachOverlayView() {
        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(16)
            y = dp(140)
        }

        val pillBg = GradientDrawable().apply {
            setColor(Color.parseColor("#E6141822"))
            cornerRadius = dp(28).toFloat()
            setStroke(dp(1), Color.parseColor("#FFB300"))
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = pillBg
            setPadding(dp(10), dp(6), dp(10), dp(6))
            elevation = dp(8).toFloat()
        }

        // Brand Handle / Collapse Toggle
        val logoIcon = ImageView(this).apply {
            setImageResource(R.drawable.ic_ramji_logo)
            layoutParams = LinearLayout.LayoutParams(dp(34), dp(34))
            contentDescription = "Toggle overlay controls"
        }

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), 0, 0, 0)
        }

        val timerText = TextView(this).apply {
            text = "LIVE"
            setTextColor(Color.parseColor("#FF2E4C"))
            textSize = 12f
            setPadding(dp(4), 0, dp(8), 0)
        }

        val btnMute = createActionButton(android.R.drawable.ic_btn_speak_now, "Mute or Unmute Mic") {
            startService(Intent(this, StreamForegroundService::class.java).apply {
                action = StreamForegroundService.ACTION_TOGGLE_MUTE
            })
        }

        val btnStop = createActionButton(android.R.drawable.ic_media_pause, "Stop Live Stream") {
            startService(Intent(this, StreamForegroundService::class.java).apply {
                action = StreamForegroundService.ACTION_STOP_STREAM
            })
        }

        val btnReturn = createActionButton(android.R.drawable.ic_menu_revert, "Return to Ramji Live Stream") {
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
        }

        controls.addView(timerText)
        controls.addView(btnMute)
        controls.addView(btnStop)
        controls.addView(btnReturn)

        root.addView(logoIcon)
        root.addView(controls)

        // Smooth drag + tap-to-collapse on brand emblem
        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f
        var moved = false

        val dragListener = View.OnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - initialTouchX).toInt()
                    val dy = (event.rawY - initialTouchY).toInt()
                    if (abs(dx) > 8 || abs(dy) > 8) moved = true
                    params.x = initialX + dx
                    params.y = initialY + dy
                    windowManager.updateViewLayout(root, params)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) {
                        isExpanded = !isExpanded
                        controls.visibility = if (isExpanded) View.VISIBLE else View.GONE
                    }
                    true
                }
                else -> false
            }
        }
        logoIcon.setOnTouchListener(dragListener)

        overlayRoot = root
        controlsContainer = controls
        statusBadge = timerText
        muteButton = btnMute
        stopButton = btnStop

        windowManager.addView(root, params)
    }

    private fun createActionButton(
        iconRes: Int,
        description: String,
        onClick: () -> Unit
    ): ImageButton {
        val circleBg = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.parseColor("#262D3D"))
        }
        return ImageButton(this).apply {
            setImageResource(iconRes)
            setColorFilter(Color.WHITE)
            background = circleBg
            contentDescription = description
            layoutParams = LinearLayout.LayoutParams(dp(34), dp(34)).apply {
                marginEnd = dp(6)
            }
            setOnClickListener { onClick() }
        }
    }

    private fun observeStreamState() {
        serviceScope.launch {
            StreamStateHolder.status.collectLatest { st ->
                val mins = st.elapsedSeconds / 60
                val secs = st.elapsedSeconds % 60
                statusBadge?.text = when (st.connectionState) {
                    StreamConnectionState.LIVE -> String.format("● %02d:%02d", mins, secs)
                    StreamConnectionState.CONNECTING -> "CONN..."
                    StreamConnectionState.RECONNECTING -> "RETRY..."
                    else -> "IDLE"
                }
                muteButton?.setColorFilter(
                    if (st.isMuted) Color.parseColor("#FF2E4C") else Color.parseColor("#00E676")
                )
            }
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        overlayRoot?.let {
            runCatching { windowManager.removeView(it) }
        }
        overlayRoot = null
        super.onDestroy()
    }
}
