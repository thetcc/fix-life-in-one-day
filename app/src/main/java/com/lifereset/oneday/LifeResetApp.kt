package com.lifereset.oneday

import android.app.Application
import com.lifereset.oneday.data.local.DatabaseProvider
import com.lifereset.oneday.data.preferences.UserPreferences
import com.lifereset.oneday.notifications.NotificationHelper
import com.lifereset.oneday.notifications.ReminderScheduler

class LifeResetApp : Application() {
    val database by lazy { DatabaseProvider.getDatabase(this) }
    val preferences by lazy { UserPreferences(this) }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannels(this)
        if (preferences.autopilotEnabled) {
            ReminderScheduler.scheduleDailyReminders(this, preferences)
        }
    }
}
