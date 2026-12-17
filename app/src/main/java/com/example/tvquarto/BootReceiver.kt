package com.example.tvquarto

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        context.startForegroundService(
            Intent(context, WakeService::class.java).putExtra(WakeService.EXTRA_LAUNCH_NOW, true)
        )
    }
}
