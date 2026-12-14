package com.lifereset.oneday

import com.lifereset.oneday.util.DomainRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainRulesTest {

    @Test
    fun calculateLevel_handlesZeroNegativeAndBoundaries() {
        assertEquals(1, DomainRules.calculateLevel(-20))
        assertEquals(1, DomainRules.calculateLevel(0))
        assertEquals(1, DomainRules.calculateLevel(99))
        assertEquals(2, DomainRules.calculateLevel(100))
        assertEquals(3, DomainRules.calculateLevel(250))
    }

    @Test
    fun parseRecurringLevers_trimsDeduplicatesAndLimits() {
        val raw = "  晨间写作 30 分钟 \n\n运动 30 分钟\n晨间写作 30 分钟\n阅读\n复盘\n早睡\n多余项"
        val parsed = DomainRules.parseRecurringLevers(raw)
        assertEquals(
            listOf("晨间写作 30 分钟", "运动 30 分钟", "阅读", "复盘", "早睡"),
            parsed
        )
    }

    @Test
    fun isDay7AuditDue_triggersEverySevenDaysUnlessDone() {
        assertFalse(DomainRules.isDay7AuditDue(100L, -1L, false))
        assertFalse(DomainRules.isDay7AuditDue(106L, 100L, false))
        assertTrue(DomainRules.isDay7AuditDue(107L, 100L, false))
        assertFalse(DomainRules.isDay7AuditDue(107L, 100L, true))
        assertTrue(DomainRules.isDay7AuditDue(114L, 100L, false))
    }

    @Test
    fun shouldRelockAfterBackground_respects300SecondThreshold() {
        val start = 1_000_000L
        assertFalse(DomainRules.shouldRelockAfterBackground(0L, start + 400_000L))
        assertFalse(DomainRules.shouldRelockAfterBackground(start, start + 299_999L))
        assertTrue(DomainRules.shouldRelockAfterBackground(start, start + 300_000L))
        assertTrue(DomainRules.shouldRelockAfterBackground(start, start + 600_000L))
    }
}
