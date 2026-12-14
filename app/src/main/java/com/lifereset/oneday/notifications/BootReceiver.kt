package com.lifereset.oneday.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.lifereset.oneday.data.preferences.UserPreferences

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val prefs = UserPreferences(context)
            if (prefs.autopilotEnabled) {
                ReminderScheduler.scheduleDailyReminders(context, prefs)
            }
        }
    }
}
