package com.lifereset.oneday.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.lifereset.oneday.data.preferences.UserPreferences
import java.util.Calendar
import kotlin.random.Random

object ReminderScheduler {
    const val ACTION_AUTOPILOT = "com.lifereset.oneday.ACTION_AUTOPILOT"
    const val ACTION_EVENING = "com.lifereset.oneday.ACTION_EVENING"
    const val EXTRA_SLOT_INDEX = "slot_index"

    private val baseSlots = listOf(
        11 to 0,
        13 to 30,
        15 to 15,
        17 to 0,
        19 to 30,
        21 to 0
    )

    fun scheduleDailyReminders(context: Context, prefs: UserPreferences) {
        cancelAllReminders(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // 1. 白天打断惯性状态随机提醒（受 autopilotEnabled 开关控制）
        if (prefs.autopilotEnabled) {
            val activeSlots = baseSlots.take(prefs.dailyPulseCount.coerceIn(1, 6))
            val jitter = prefs.jitterMinutes.coerceIn(0, 30)

            activeSlots.forEachIndexed { index, (hour, minute) ->
                val offset = if (jitter > 0) Random.nextInt(-jitter, jitter + 1) else 0
                val triggerMillis = nextTriggerTimeMillis(hour, minute, offset)
                val intent = Intent(context, AlarmReceiver::class.java).apply {
                    action = ACTION_AUTOPILOT
                    putExtra(EXTRA_SLOT_INDEX, index)
                }
                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    5000 + index,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                scheduleInexact(alarmManager, triggerMillis, pendingIntent)
            }
        }

        // 2. 每晚复盘与周期审计提醒（独立调度，不受白天随机提醒开关关闭影响）
        val eveningMillis = nextTriggerTimeMillis(
            prefs.eveningCalibrationHour,
            prefs.eveningCalibrationMinute,
            0
        )
        val eveningIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_EVENING
        }
        val eveningPending = PendingIntent.getBroadcast(
            context,
            6000,
            eveningIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleInexact(alarmManager, eveningMillis, eveningPending)
    }

    fun cancelAllReminders(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        for (index in 0..5) {
            val intent = Intent(context, AlarmReceiver::class.java).apply {
                action = ACTION_AUTOPILOT
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                5000 + index,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
            }
        }
        val eveningIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_EVENING
        }
        val eveningPending = PendingIntent.getBroadcast(
            context,
            6000,
            eveningIntent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (eveningPending != null) {
            alarmManager.cancel(eveningPending)
        }
    }

    private fun nextTriggerTimeMillis(hour: Int, minute: Int, offsetMinutes: Int): Long {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.MINUTE, offsetMinutes)
        }
        if (target.timeInMillis <= now.timeInMillis) {
            target.add(Calendar.DAY_OF_YEAR, 1)
        }
        return target.timeInMillis
    }

    private fun scheduleInexact(
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent
    ) {
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent
        )
    }
}
