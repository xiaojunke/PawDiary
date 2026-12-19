package com.xiaojunke.pawdiary.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** AgeCalc 纯函数测试：生日规整与年龄换算边界。 */
class AgeCalcTest {

    private fun millis(date: String, time: String = "12:00"): Long = DateUtils.parseDateTime(date, time)!!

    @Test
    fun normalize_acceptsDashSlashAndDot() {
        assertEquals("2019-05-01", AgeCalc.normalizeBirthday("2019-5-1", millis("2026-12-18")))
        assertEquals("2024-02-29", AgeCalc.normalizeBirthday("2024/02/29", millis("2026-12-18")))
        assertEquals("2020-01-02", AgeCalc.normalizeBirthday("2020.1.2", millis("2026-12-18")))
    }

    @Test
    fun normalize_rejectsInvalidOrFutureDates() {
        val now = millis("2026-12-18")
        assertNull(AgeCalc.normalizeBirthday("2023-02-30", now))
        assertNull(AgeCalc.normalizeBirthday("2027-01-01", now))
        assertNull(AgeCalc.normalizeBirthday("abc", now))
        assertNull(AgeCalc.normalizeBirthday("", now))
    }

    @Test
    fun ageInMonths_deductsWhenDayNotReached() {
        val now = millis("2024-03-14")
        // 2023-01-15 → 到 2024-03-14 还没满 15 号，所以是 13 个月
        assertEquals(13, AgeCalc.ageInMonths("2023-01-15", now))
        // 生日当天刚好算满
        assertEquals(14, AgeCalc.ageInMonths("2023-01-14", now))
        assertNull(AgeCalc.ageInMonths("", now))
        assertNull(AgeCalc.ageInMonths("2025-01-01", now))
    }

    @Test
    fun splitAge_splitsYearsAndMonths() {
        assertEquals(2 to 2, AgeCalc.splitAge(26))
        assertEquals(0 to 5, AgeCalc.splitAge(5))
        assertEquals(1 to 0, AgeCalc.splitAge(12))
    }
}
