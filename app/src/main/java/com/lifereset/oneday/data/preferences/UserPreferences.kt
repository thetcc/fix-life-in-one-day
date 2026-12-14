package com.lifereset.oneday.data.preferences

import android.content.Context
import android.content.SharedPreferences

class UserPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("life_reset_prefs", Context.MODE_PRIVATE)

    var autopilotEnabled: Boolean
        get() = prefs.getBoolean("autopilot_enabled", true)
        set(value) = prefs.edit().putBoolean("autopilot_enabled", value).apply()

    var jitterMinutes: Int
        get() = prefs.getInt("jitter_minutes", 15)
        set(value) = prefs.edit().putInt("jitter_minutes", value).apply()

    var eveningCalibrationHour: Int
        get() = prefs.getInt("evening_hour", 21)
        set(value) = prefs.edit().putInt("evening_hour", value).apply()

    var eveningCalibrationMinute: Int
        get() = prefs.getInt("evening_minute", 30)
        set(value) = prefs.edit().putInt("evening_minute", value).apply()

    var dailyPulseCount: Int
        get() = prefs.getInt("daily_pulse_count", 3)
        set(value) = prefs.edit().putInt("daily_pulse_count", value).apply()

    var lastResetCompletedEpochDay: Long
        get() = prefs.getLong("last_reset_epoch_day", -1L)
        set(value) = prefs.edit().putLong("last_reset_epoch_day", value).apply()

    var lastDay7AuditShownEpochDay: Long
        get() = prefs.getLong("last_day7_audit_shown", -1L)
        set(value) = prefs.edit().putLong("last_day7_audit_shown", value).apply()

    // 一期：首次新手引导 & 固定每日关键小事模板
    var hasCompletedOnboarding: Boolean
        get() = prefs.getBoolean("has_completed_onboarding", false)
        set(value) = prefs.edit().putBoolean("has_completed_onboarding", value).apply()

    var recurringLeversText: String
        get() = prefs.getString("recurring_levers_text", "") ?: ""
        set(value) = prefs.edit().putString("recurring_levers_text", value).apply()

    var lastRecurringSeededDate: String
        get() = prefs.getString("last_recurring_seeded_date", "") ?: ""
        set(value) = prefs.edit().putString("last_recurring_seeded_date", value).apply()

    // 二期：隐私应用锁（PIN）
    var appLockEnabled: Boolean
        get() = prefs.getBoolean("app_lock_enabled", false)
        set(value) = prefs.edit().putBoolean("app_lock_enabled", value).apply()

    var appLockPin: String
        get() = prefs.getString("app_lock_pin", "") ?: ""
        set(value) = prefs.edit().putString("app_lock_pin", value).apply()
}
