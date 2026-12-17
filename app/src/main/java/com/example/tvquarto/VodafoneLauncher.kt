package com.example.tvquarto

import android.content.ComponentName
import android.content.Context
import android.content.Intent

object VodafoneLauncher {

    fun launch(context: Context): Boolean {
        val pm = context.packageManager
        val candidates =
            pm.queryIntentActivities(
                Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER), 0
            ) + pm.queryIntentActivities(
                Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0
            )
        val match = candidates.firstOrNull {
            it.activityInfo.packageName != context.packageName && (
                it.loadLabel(pm).toString().contains("vodafone", ignoreCase = true) ||
                    it.activityInfo.packageName.contains("vodafone", ignoreCase = true)
                )
        } ?: return false
        context.startActivity(
            Intent(Intent.ACTION_MAIN).apply {
                component = ComponentName(match.activityInfo.packageName, match.activityInfo.name)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }
        )
        return true
    }
}
