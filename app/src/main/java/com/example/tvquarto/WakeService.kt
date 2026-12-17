package com.example.tvquarto

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper

class WakeService : Service() {

    private val handler = Handler(Looper.getMainLooper())
    private var lastForegroundPackage: String? = null
    private var lastLaunchMs = 0L

    private val poll = object : Runnable {
        override fun run() {
            check()
            handler.postDelayed(this, POLL_MS)
        }
    }

    private fun check() {
        val pkg = currentForegroundPackage() ?: return
        val now = System.currentTimeMillis()
        if (pkg == CABLE_TV_PACKAGE && pkg != lastForegroundPackage && now - lastLaunchMs > COOLDOWN_MS) {
            lastLaunchMs = now
            startActivity(
                Intent(this, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            )
        }
        lastForegroundPackage = pkg
    }

    private fun currentForegroundPackage(): String? {
        val usm = getSystemService(UsageStatsManager::class.java)
        val now = System.currentTimeMillis()
        val events = usm.queryEvents(now - LOOKBACK_MS, now)
        val event = UsageEvents.Event()
        var current: String? = null
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            when (event.eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED -> current = event.packageName
                UsageEvents.Event.ACTIVITY_PAUSED,
                UsageEvents.Event.ACTIVITY_STOPPED ->
                    if (event.packageName == current) current = null
            }
        }
        return current
    }

    override fun onCreate() {
        super.onCreate()
        val channelId = "wake"
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(channelId, "Abrir Vodafone", NotificationManager.IMPORTANCE_MIN)
        )
        val notification = Notification.Builder(this, channelId)
            .setContentTitle("Tv Quarto ativo")
            .setSmallIcon(R.mipmap.ic_launcher)
            .build()
        startForeground(1, notification)
        handler.post(poll)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onDestroy() {
        handler.removeCallbacks(poll)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val EXTRA_LAUNCH_NOW = "launch_now"
        private const val CABLE_TV_PACKAGE = "com.mediatek.wwtv.tvcenter"
        private const val POLL_MS = 1_000L
        // Janela longa, para apanhar a TV por cabo que já estava aberta antes do serviço arrancar.
        private const val LOOKBACK_MS = 30 * 60_000L
        private const val COOLDOWN_MS = 8_000L
    }
}
