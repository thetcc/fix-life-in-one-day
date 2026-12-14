package com.lifereset.oneday.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.lifereset.oneday.data.preferences.UserPreferences
import java.time.LocalDate

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = UserPreferences(context)
        when (intent.action) {
            ReminderScheduler.ACTION_AUTOPILOT -> {
                val slot = intent.getIntExtra(ReminderScheduler.EXTRA_SLOT_INDEX, 0)
                NotificationHelper.showAutopilotNotification(context, slot)
            }
            ReminderScheduler.ACTION_EVENING -> {
                NotificationHelper.showEveningCalibrationNotification(context)
                checkDay7Audit(context, prefs)
                checkMonthlyBossAudit(context)
                // 重新调度次日提醒（保持随机抖动新鲜感）
                ReminderScheduler.scheduleDailyReminders(context, prefs)
            }
        }
    }

    private fun checkDay7Audit(context: Context, prefs: UserPreferences) {
        val resetDay = prefs.lastResetCompletedEpochDay
        if (resetDay <= 0L) return
        val today = LocalDate.now().toEpochDay()
        val daysElapsed = today - resetDay
        if (daysElapsed >= 7 && daysElapsed % 7 == 0L && prefs.lastDay7AuditShownEpochDay != today) {
            prefs.lastDay7AuditShownEpochDay = today
            NotificationHelper.showDay7AuditNotification(context)
        }
    }

    private fun checkMonthlyBossAudit(context: Context) {
        val today = LocalDate.now()
        if (today.dayOfMonth == today.lengthOfMonth()) {
            NotificationHelper.showMonthlyBossNotification(context)
        }
    }
}
