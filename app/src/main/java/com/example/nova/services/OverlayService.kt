package com.example.nova.services

import android.R
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.runtime.toMutableStateList
import androidx.core.app.NotificationCompat
import com.example.nova.MainActivity
import com.example.nova.storage.MemoryStore
import com.example.nova.speech.NovaSpeechController
import com.example.nova.model.NovaState
import com.example.nova.storage.SecurePrefs
import com.example.nova.speech.SpeechPriority
import com.example.nova.commands.CommandRouter
import com.example.nova.commands.NovaDeps
import com.example.nova.managers.AppLauncher
import com.example.nova.managers.SearchManager
import kotlin.math.abs

class OverlayService : Service() {

    private lateinit var deps: NovaDeps

    private lateinit var windowManager: WindowManager

    private lateinit var root: FrameLayout

    private lateinit var glow: View

    private lateinit var outerRing: View

    private lateinit var orb: View

    private lateinit var statusText: TextView

    private var breathingAnimator: AnimatorSet? = null

    private var pulseAnimator: AnimatorSet? = null

    private var currentState = NovaState.IDLE

    private val stateReceiver =
        object : BroadcastReceiver() {

            override fun onReceive(
                context: Context?,
                intent: Intent?
            ) {
                Log.d(
                    "NOVA_OVERLAY",
                    "Received: ${intent?.action}"
                )

                when (intent?.action) {

                    "NOVA_STATE_IDLE" ->
                        updateState(NovaState.IDLE)

                    "NOVA_STATE_LISTENING" ->
                        updateState(NovaState.LISTENING)

                    "NOVA_STATE_THINKING" ->
                        updateState(NovaState.THINKING)

                    "NOVA_STATE_SPEAKING" ->
                        updateState(NovaState.SPEAKING)

                    "com.example.nova.NOVA_WAKE_TRIGGER" -> {

                        Log.d(
                            "NOVA_OVERLAY",
                            "Wake pipeline started"
                        )

                        wakePipeline()

                    }
                }
            }
        }

    override fun onCreate() {
        super.onCreate()

        startForegroundNotification()

        windowManager =
            getSystemService(WINDOW_SERVICE) as WindowManager

        val prefs = SecurePrefs.get(this)
        val memory = MemoryStore(prefs)

        deps = NovaDeps(
            context = this,

            speak = {
                NovaSpeechController.speak(
                    this,
                    it,
                    SpeechPriority.MEDIUM
                )
            },

            setStatus = {},

            notes = memory.loadNotes().toMutableStateList(),

            reminders = memory.loadReminders().toMutableStateList(),

            prefs = prefs,

            getApps = {
                AppLauncher.getInstalledApps(this)
            },

            openApp = { pkg ->
                AppLauncher.openApp(this, pkg)
            },

            searchWeb = {
                SearchManager.searchWeb(this, it)
            },

            getLastOpenedApp = { "" },

            setLastOpenedApp = {}
        )

        val filter = IntentFilter().apply {

            addAction("NOVA_STATE_IDLE")
            addAction("NOVA_STATE_LISTENING")
            addAction("NOVA_STATE_THINKING")
            addAction("NOVA_STATE_SPEAKING")
            addAction("com.example.nova.NOVA_WAKE_TRIGGER")
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            registerReceiver(
                stateReceiver,
                filter,
                RECEIVER_NOT_EXPORTED
            )

        } else {

            registerReceiver(
                stateReceiver,
                filter
            )
        }

        buildOverlay()
    }

    private fun buildOverlay() {

        root = FrameLayout(this)

        val container = LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL

            gravity = Gravity.CENTER
        }

        val orbHolder = FrameLayout(this)

        // BIG GLOW

        glow = View(this).apply {

            background = GradientDrawable().apply {

                shape = GradientDrawable.OVAL
                setColor(0x228B5CFF)
            }

            alpha = 0.75f
        }

        // OUTER RING

        outerRing = View(this).apply {

            background = GradientDrawable().apply {

                shape = GradientDrawable.OVAL

                setStroke(
                    3,
                    Color.WHITE
                )

                setColor(Color.TRANSPARENT)
            }

            alpha = 0.4f
        }

        // MAIN ORB

        orb = View(this).apply {

            background = GradientDrawable().apply {

                shape = GradientDrawable.OVAL

                setColor(0xFF8B5CFF.toInt())

                setStroke(
                    3,
                    0x66FFFFFF
                )
            }

            elevation = 24f
        }

        orbHolder.addView(
            glow,
            FrameLayout.LayoutParams(
                220,
                220,
                Gravity.CENTER
            )
        )

        orbHolder.addView(
            outerRing,
            FrameLayout.LayoutParams(
                135,
                135,
                Gravity.CENTER
            )
        )

        orbHolder.addView(
            orb,
            FrameLayout.LayoutParams(
                92,
                92,
                Gravity.CENTER
            )
        )

        statusText = TextView(this).apply {

            text = "Waiting..."

            textSize = 15f

            setTypeface(
                Typeface.DEFAULT_BOLD
            )

            setTextColor(Color.WHITE)

            gravity = Gravity.CENTER

            alpha = 0.9f
        }

        container.addView(orbHolder)

        container.addView(statusText)

        root.addView(container)

        val params =
            WindowManager.LayoutParams(

                WindowManager.LayoutParams.WRAP_CONTENT,

                WindowManager.LayoutParams.WRAP_CONTENT,

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                else
                    WindowManager.LayoutParams.TYPE_PHONE,

                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,

                PixelFormat.TRANSLUCENT
            )

        params.gravity = Gravity.TOP or Gravity.START

        params.x = 80

        params.y = 350

        root.setOnTouchListener(object : View.OnTouchListener {

            var initialX = 0
            var initialY = 0

            var touchX = 0f
            var touchY = 0f

            var click = true

            override fun onTouch(
                v: View?,
                event: MotionEvent
            ): Boolean {

                when (event.action) {

                    MotionEvent.ACTION_DOWN -> {

                        initialX = params.x
                        initialY = params.y

                        touchX = event.rawX
                        touchY = event.rawY

                        click = true

                        return true
                    }

                    MotionEvent.ACTION_MOVE -> {

                        val dx =
                            event.rawX - touchX

                        val dy =
                            event.rawY - touchY

                        if (
                            abs(dx) > 8 ||
                            abs(dy) > 8
                        ) {
                            click = false
                        }

                        params.x =
                            initialX + dx.toInt()

                        params.y =
                            initialY + dy.toInt()

                        windowManager.updateViewLayout(
                            root,
                            params
                        )

                        return true
                    }

                    MotionEvent.ACTION_UP -> {

                        if (click) {

                            startActivity(
                                Intent(
                                    this@OverlayService,
                                    MainActivity::class.java
                                ).apply {

                                    addFlags(
                                        Intent.FLAG_ACTIVITY_NEW_TASK
                                    )
                                }
                            )
                        }

                        return true
                    }
                }

                return false
            }

        })

        windowManager.addView(
            root,
            params
        )

        startBreathing()

        updateState(
            NovaState.IDLE
        )
    }

    private fun startBreathing() {

        breathingAnimator?.cancel()

        val scaleX = ObjectAnimator.ofFloat(
            glow,
            View.SCALE_X,
            1f,
            1.12f,
            1f
        )

        val scaleY = ObjectAnimator.ofFloat(
            glow,
            View.SCALE_Y,
            1f,
            1.12f,
            1f
        )

        scaleX.duration = 2500
        scaleY.duration = 2500

        scaleX.repeatCount = ValueAnimator.INFINITE
        scaleY.repeatCount = ValueAnimator.INFINITE

        scaleX.repeatMode = ValueAnimator.REVERSE
        scaleY.repeatMode = ValueAnimator.REVERSE

        val orbX = ObjectAnimator.ofFloat(
            orb,
            View.SCALE_X,
            1f,
            1.04f,
            1f
        )

        val orbY = ObjectAnimator.ofFloat(
            orb,
            View.SCALE_Y,
            1f,
            1.04f,
            1f
        )

        orbX.duration = 2500
        orbY.duration = 2500

        orbX.repeatCount = ValueAnimator.INFINITE
        orbY.repeatCount = ValueAnimator.INFINITE

        orbX.repeatMode = ValueAnimator.REVERSE
        orbY.repeatMode = ValueAnimator.REVERSE

        breathingAnimator = AnimatorSet().apply {
            playTogether(
                scaleX,
                scaleY,
                orbX,
                orbY
            )
            start()
        }
    }

    private fun startPulse() {

        pulseAnimator?.cancel()

        val sx = ObjectAnimator.ofFloat(
            outerRing,
            View.SCALE_X,
            1f,
            1.45f
        )

        val sy = ObjectAnimator.ofFloat(
            outerRing,
            View.SCALE_Y,
            1f,
            1.45f
        )

        val alpha = ObjectAnimator.ofFloat(
            outerRing,
            View.ALPHA,
            0.8f,
            0f
        )

        sx.duration = 900
        sy.duration = 900
        alpha.duration = 900

        sx.repeatCount = ValueAnimator.INFINITE
        sy.repeatCount = ValueAnimator.INFINITE
        alpha.repeatCount = ValueAnimator.INFINITE

        pulseAnimator = AnimatorSet().apply {
            playTogether(
                sx,
                sy,
                alpha
            )
            start()
        }
    }

    private fun stopPulse() {

        pulseAnimator?.cancel()

        outerRing.scaleX = 1f
        outerRing.scaleY = 1f
        outerRing.alpha = .35f
    }

    private fun updateState(
        state: NovaState
    ) {

        currentState = state

        stopPulse()

        when (state) {

            NovaState.IDLE -> {

                statusText.text = "Waiting..."

                setOrbColor(0xFF8B5CFF.toInt())

                orb.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(250)
                    .start()
            }

            NovaState.LISTENING -> {

                statusText.text = "Listening..."

                setOrbColor(0xFF42A5F5.toInt())

                startPulse()

                orb.animate()
                    .scaleX(1.12f)
                    .scaleY(1.12f)
                    .setDuration(200)
                    .start()
            }

            NovaState.THINKING -> {

                statusText.text = "Thinking..."

                setOrbColor(0xFF7C4DFF.toInt())

                orb.animate()
                    .rotationBy(360f)
                    .setDuration(900)
                    .start()

                orb.animate()
                    .scaleX(1.06f)
                    .scaleY(1.06f)
                    .setDuration(250)
                    .start()
            }

            NovaState.SPEAKING -> {

                statusText.text = "Speaking..."

                setOrbColor(0xFF00E676.toInt())

                startPulse()

                orb.animate()
                    .scaleX(1.18f)
                    .scaleY(1.18f)
                    .setDuration(180)
                    .start()
            }
        }
    }

    private fun setOrbColor(
        color: Int
    ) {

        glow.background = GradientDrawable().apply {

            shape = GradientDrawable.OVAL

            setColor(color)

            alpha = 50
        }

        orb.background = GradientDrawable().apply {

            shape = GradientDrawable.OVAL

            setColor(color)

            setStroke(
                3,
                Color.WHITE
            )
        }

        outerRing.background = GradientDrawable().apply {

            shape = GradientDrawable.OVAL

            setStroke(
                3,
                color
            )

            setColor(Color.TRANSPARENT)
        }
    }

    private fun startForegroundNotification() {

        val channelId = "nova_overlay"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                channelId,
                "Nova Overlay",
                NotificationManager.IMPORTANCE_LOW
            )

            val manager =
                getSystemService(NotificationManager::class.java)

            manager.createNotificationChannel(channel)
        }

        val notification =
            NotificationCompat.Builder(this, channelId)
                .setContentTitle("Nova")
                .setContentText("Overlay running")
                .setSmallIcon(R.drawable.ic_btn_speak_now)
                .setOngoing(true)
                .build()

        startForeground(1001, notification)
    }

    private fun wakePipeline() {

        Log.d(
            "NOVA_OVERLAY",
            "wakePipeline()"
        )

        updateState(NovaState.THINKING)

        NovaSpeechController.speak(
            this,
            "Yes?",
            SpeechPriority.INTERRUPT
        )

        Handler(
            Looper.getMainLooper()
        ).postDelayed({

            updateState(NovaState.LISTENING)

            Log.d(
                "NOVA_OVERLAY",
                "Starting command recognizer"
            )

            SpeechInputManager.startListening(this) { spoken ->


                Log.d(
                    "NOVA_OVERLAY",
                    "Command = $spoken"
                )

                sendBroadcast(
                    Intent("NOVA_STATE_SPEAKING")
                )

                CommandRouter.execute(
                    spoken,
                    deps
                )

                sendBroadcast(
                    Intent("NOVA_STATE_IDLE")
                )

                sendBroadcast(
                    Intent("com.example.nova.RESTART_WAKE")
                )

            }

        }, 1000)
    }

    override fun onDestroy() {

        super.onDestroy()

        try {
            unregisterReceiver(stateReceiver)
        } catch (_: Exception) {
        }

        breathingAnimator?.cancel()
        pulseAnimator?.cancel()

        if (::root.isInitialized) {
            try {
                windowManager.removeView(root)
            } catch (_: Exception) {
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}