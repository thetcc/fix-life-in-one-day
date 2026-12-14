package com.lifereset.oneday.util

object DomainRules {
    const val LOCK_TIMEOUT_MS = 300_000L

    fun calculateLevel(xp: Int): Int {
        return xp.coerceAtLeast(0) / 100 + 1
    }

    fun parseRecurringLevers(raw: String, maxCount: Int = 5): List<String> {
        return raw.lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .take(maxCount)
    }

    fun isDay7AuditDue(
        currentEpochDay: Long,
        lastResetCompletedEpochDay: Long,
        hasCompletedAuditToday: Boolean
    ): Boolean {
        if (lastResetCompletedEpochDay <= 0L) return false
        val elapsed = currentEpochDay - lastResetCompletedEpochDay
        return elapsed >= 7 && elapsed % 7 == 0L && !hasCompletedAuditToday
    }

    fun shouldRelockAfterBackground(
        lastBackgroundAtMs: Long,
        nowMs: Long,
        timeoutMs: Long = LOCK_TIMEOUT_MS
    ): Boolean {
        if (lastBackgroundAtMs <= 0L) return false
        return (nowMs - lastBackgroundAtMs) >= timeoutMs
    }
}
