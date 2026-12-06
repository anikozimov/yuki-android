package uz.yuki.companion.overlay.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import uz.yuki.companion.MainActivity
import uz.yuki.companion.R
import uz.yuki.companion.YukiApplication
import uz.yuki.companion.character.animation.YukiAnimation
import uz.yuki.companion.character.live2d.HitZone
import uz.yuki.companion.core.common.BatteryOptimizationHelper
import uz.yuki.companion.dialogue.engine.DialogueCategory
import uz.yuki.companion.overlay.manager.OverlayWindowManager
import uz.yuki.companion.personality.behavior.BehaviorAction
import uz.yuki.companion.personality.mood.InteractionEvent

class YukiOverlayService : LifecycleService() {

    companion object {
        const val CHANNEL_ID = "yuki_overlay_channel"
        const val NOTIFICATION_ID = 1001
        const val ACTION_SHOW = "uz.yuki.companion.ACTION_SHOW"
        const val ACTION_HIDE = "uz.yuki.companion.ACTION_HIDE"
        const val ACTION_STOP = "uz.yuki.companion.ACTION_STOP"

        fun start(context: Context) {
            val intent = Intent(context, YukiOverlayService::class.java).setAction(ACTION_SHOW)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, YukiOverlayService::class.java))
        }
    }

    private lateinit var app: YukiApplication
    private lateinit var overlayManager: OverlayWindowManager
    private var renderJob: Job? = null
    private var isScreenOn = true
    private var isOverlayVisible = true
    private var isDragging = false
    private var activeTargetNormX: Float? = null
    private var currentBehaviorAction = BehaviorAction.IDLE
    private var idleTickCounter = 0

    private val systemStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> isScreenOn = false
                Intent.ACTION_SCREEN_ON -> isScreenOn = true
                PowerManager.ACTION_POWER_SAVE_MODE_CHANGED -> {
                    // Render loop automatically reads BatteryOptimizationHelper.isPowerSaveMode
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        app = application as YukiApplication
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())

        overlayManager = OverlayWindowManager(
            context = this,
            onSingleTap = { zone -> handleTap(zone) },
            onDoubleTap = { zone -> handleDoubleTap(zone) },
            onDragStart = {
                isDragging = true
                activeTargetNormX = null
                app.emotionEngine.onEvent(InteractionEvent.DRAG_START)
                app.animationController.playAnimation(YukiAnimation.DRAG_REACTION)
            },
            onDragVelocity = { vx, vy ->
                app.animationController.setDragVelocity(vx, vy)
            },
            onDragEnd = { finalX, finalY ->
                isDragging = false
                app.emotionEngine.onEvent(InteractionEvent.DRAG_RELEASE)
                app.animationController.playAnimation(YukiAnimation.IDLE)
                lifecycleScope.launch {
                    app.preferences.updateOverlayPosition(finalX, finalY)
                }
            },
            onQuickMenuAction = { action -> handleQuickMenu(action) }
        )

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
        }
        registerReceiver(systemStateReceiver, filter)

        observeStateAndStartLoop()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        when (intent?.action) {
            ACTION_HIDE -> {
                isOverlayVisible = false
                overlayManager.detach()
                updateNotification()
            }
            ACTION_SHOW -> {
                if (BatteryOptimizationHelper.canDrawOverlays(this)) {
                    isOverlayVisible = true
                    attachWithCurrentSettings()
                    updateNotification()
                }
            }
            ACTION_STOP -> {
                lifecycleScope.launch {
                    app.preferences.setOverlayEnabled(false)
                    stopSelf()
                }
            }
        }
        return START_STICKY
    }

    private fun observeStateAndStartLoop() {
        lifecycleScope.launch {
            app.preferences.settingsFlow.collect { settings ->
                app.audioManager.updateSettings(settings)
                overlayManager.updateAppearance(
                    scale = settings.characterScale,
                    alpha = settings.characterAlpha,
                    sensitivity = settings.gestureSensitivity
                )
                overlayManager.setMinimized(settings.overlayMinimized)
                if (settings.overlayEnabled && isOverlayVisible && BatteryOptimizationHelper.canDrawOverlays(this@YukiOverlayService)) {
                    overlayManager.attach(
                        initialX = settings.overlayX,
                        initialY = settings.overlayY,
                        scale = settings.characterScale,
                        alpha = settings.characterAlpha,
                        minimized = settings.overlayMinimized
                    )
                } else {
                    overlayManager.detach()
                }
            }
        }

        renderJob = lifecycleScope.launch {
            var lastTime = System.nanoTime()
            while (isActive) {
                val settings = app.currentSettings.value
                val powerSave = settings.batterySaverMode || BatteryOptimizationHelper.isPowerSaveMode(this@YukiOverlayService)

                if (!isScreenOn || !isOverlayVisible || !settings.overlayEnabled || settings.overlayMinimized) {
                    delay(450L)
                    lastTime = System.nanoTime()
                    continue
                }

                val now = System.nanoTime()
                val dtSec = ((now - lastTime) / 1_000_000_000f).coerceIn(0.008f, 0.1f)
                lastTime = now

                // Step autonomous behavior when not dragging
                if (!isDragging) {
                    val decision = app.behaviorEngine.decideNext(
                        emotion = app.emotionEngine.state.value,
                        settings = settings,
                        currentAction = currentBehaviorAction
                    )
                    if (decision != null) {
                        currentBehaviorAction = decision.action
                        app.currentActivityLabel.value = decision.action.labelUz
                        app.animationController.playAnimation(decision.action.animation)
                        activeTargetNormX = decision.targetNormX
                        if (decision.action == BehaviorAction.SLEEP) {
                            app.emotionEngine.onEvent(InteractionEvent.SLEEP_REST)
                        }
                    }

                    // Horizontal movement synced with WALKING / PEEKING
                    val targetX = activeTargetNormX
                    if (targetX != null) {
                        val curX = overlayManager.getCurrentNormX()
                        app.animationController.setFacingRight(targetX >= curX)
                        val moving = overlayManager.stepHorizontalTowards(targetX, speedPx = 6)
                        if (!moving) {
                            activeTargetNormX = null
                            if (currentBehaviorAction == BehaviorAction.WALK_ACROSS ||
                                currentBehaviorAction == BehaviorAction.APPROACH_CENTER
                            ) {
                                currentBehaviorAction = BehaviorAction.IDLE
                                app.animationController.playAnimation(YukiAnimation.IDLE)
                            }
                        }
                    }

                    idleTickCounter++
                    if (idleTickCounter >= 30) {
                        idleTickCounter = 0
                        app.emotionEngine.onEvent(InteractionEvent.IDLE_TICK)
                    }
                }

                app.animationController.step(dtSec)
                overlayManager.updateFrame(app.animationController.frame.value)

                val isIdle = currentBehaviorAction == BehaviorAction.IDLE ||
                    currentBehaviorAction == BehaviorAction.SIT_DOWN ||
                    currentBehaviorAction == BehaviorAction.SLEEP
                val fps = when {
                    powerSave -> 12
                    isIdle -> settings.idleFps
                    else -> settings.targetFps
                }.coerceIn(8, 60)

                delay(1000L / fps)
            }
        }
    }

    private fun handleTap(zone: HitZone) {
        app.audioManager.playTouchSfx()
        val emotion = app.emotionEngine.state.value
        val nickname = app.currentSettings.value.userNickname

        when (zone) {
            HitZone.HEAD -> {
                app.emotionEngine.onEvent(InteractionEvent.TAP_HEAD)
                app.animationController.playAnimation(YukiAnimation.SHY_REACTION)
                val reply = app.dialogueEngine.quickReaction(DialogueCategory.EMOTIONAL_REACTIONS, emotion, nickname)
                overlayManager.showSpeechBubble(reply.text)
                app.audioManager.speak(reply.text)
            }
            HitZone.BODY -> {
                app.emotionEngine.onEvent(InteractionEvent.TAP_BODY)
                app.animationController.playAnimation(YukiAnimation.SURPRISED_REACTION)
                val reply = app.dialogueEngine.quickReaction(DialogueCategory.PLAYFUL_TEASING, emotion, nickname)
                overlayManager.showSpeechBubble(reply.text)
                app.audioManager.speak(reply.text)
            }
            HitZone.NONE -> {
                app.animationController.playAnimation(YukiAnimation.TOUCH_REACTION)
            }
        }
    }

    private fun handleDoubleTap(zone: HitZone) {
        app.audioManager.playNotificationSfx()
        app.emotionEngine.onEvent(InteractionEvent.DOUBLE_TAP)
        val anim = if (zone == HitZone.HEAD) YukiAnimation.HAPPY_REACTION else YukiAnimation.LAUGHING
        app.animationController.playAnimation(anim)
        val reply = app.dialogueEngine.quickReaction(
            DialogueCategory.JOKES,
            app.emotionEngine.state.value,
            app.currentSettings.value.userNickname
        )
        overlayManager.showSpeechBubble(reply.text)
        app.audioManager.speak(reply.text)
    }

    private fun handleQuickMenu(action: OverlayWindowManager.QuickMenuAction) {
        when (action) {
            OverlayWindowManager.QuickMenuAction.OPEN_CHAT -> {
                val intent = Intent(this, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    putExtra("open_tab", "dialogue")
                }
                startActivity(intent)
            }
            OverlayWindowManager.QuickMenuAction.MINIMIZE -> {
                lifecycleScope.launch {
                    val next = !app.currentSettings.value.overlayMinimized
                    app.preferences.setOverlayMinimized(next)
                }
            }
            OverlayWindowManager.QuickMenuAction.SLEEP_TOGGLE -> {
                lifecycleScope.launch {
                    val s = app.currentSettings.value
                    app.preferences.updateBehavior(
                        activityFrequency = s.activityFrequency,
                        idleDurationSeconds = s.idleDurationSeconds,
                        sleepMode = !s.sleepModeEnabled,
                        dndEnabled = s.dndEnabled,
                        edgeHiding = s.edgeHidingEnabled,
                        gestureSensitivity = s.gestureSensitivity
                    )
                }
            }
            OverlayWindowManager.QuickMenuAction.HIDE_OVERLAY -> {
                isOverlayVisible = false
                overlayManager.detach()
                updateNotification()
            }
        }
    }

    private fun attachWithCurrentSettings() {
        val s = app.currentSettings.value
        overlayManager.attach(s.overlayX, s.overlayY, s.characterScale, s.characterAlpha, s.overlayMinimized)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.overlay_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.overlay_channel_description)
                setShowBadge(false)
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }

    private fun updateNotification() {
        val nm = getSystemService(NotificationManager::class.java)
        nm.notify(NOTIFICATION_ID, buildNotification())
    }

    private fun buildNotification(): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val toggleActionIntent = PendingIntent.getService(
            this, 1,
            Intent(this, YukiOverlayService::class.java).setAction(if (isOverlayVisible) ACTION_HIDE else ACTION_SHOW),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this, 2,
            Intent(this, YukiOverlayService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_yuki_snowflake)
            .setContentTitle(getString(R.string.overlay_notification_title))
            .setContentText(getString(R.string.overlay_notification_text))
            .setContentIntent(openAppIntent)
            .setOngoing(true)
            .addAction(
                0,
                if (isOverlayVisible) getString(R.string.action_hide_yuki) else getString(R.string.action_show_yuki),
                toggleActionIntent
            )
            .addAction(0, getString(R.string.action_stop_yuki), stopIntent)
            .build()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= TRIM_MEMORY_RUNNING_LOW) {
            activeTargetNormX = null
        }
    }

    override fun onDestroy() {
        renderJob?.cancel()
        runCatching { unregisterReceiver(systemStateReceiver) }
        overlayManager.detach()
        lifecycleScope.launch {
            val e = app.emotionEngine.state.value
            app.memoryRepository.saveEmotionSnapshot(e.happiness, e.affection, e.energy, e.boredom, e.irritation)
        }
        super.onDestroy()
    }
}
