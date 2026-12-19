package com.xiaojunke.pawdiary.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/** DateUtils 纯函数测试：解析、到期天数、月份区间。 */
class DateUtilsTest {

    private fun ms(date: String, time: String = "00:00"): Long = DateUtils.parseDateTime(date, time)!!

    @Test
    fun parseAndFormat_roundTrip() {
        val time = DateUtils.parseDateTime("2026-12-31", "09:30")
        assertNotNull(time)
        assertEquals("2026-12-31 09:30", DateUtils.formatDateTime(time!!))
        assertEquals("2026-12-31", DateUtils.formatDate(time))
        assertEquals("09:30", DateUtils.formatTime(time))
    }

    @Test
    fun parseDateTime_rejectsBadInput() {
        assertNull(DateUtils.parseDateTime("2026-13-01", "09:00"))
        assertNull(DateUtils.parseDateTime("2026-12-31", "25:00"))
        assertNull(DateUtils.parseDateTime("abc", "09:00"))
    }

    @Test
    fun dueDays_countsCalendarDays() {
        val now = ms("2026-12-18", "23:30")
        assertEquals(2, DateUtils.dueDays(ms("2026-12-20", "09:00"), now))
        assertEquals(0, DateUtils.dueDays(ms("2026-12-18", "00:10"), now))
        assertEquals(-1, DateUtils.dueDays(ms("2026-12-17", "23:59"), now))
        assertEquals(14, DateUtils.dueDays(ms("2027-01-01", "09:00"), now))
    }

    @Test
    fun monthRange_coversWholeMonth() {
        val now = ms("2026-12-15", "12:00")
        val range = DateUtils.monthRange(now)
        assertEquals(ms("2026-12-01"), range.first)
        assertEquals(ms("2027-01-01"), range.last + 1)
    }

    @Test
    fun todayRange_isOneDay() {
        val now = ms("2026-12-18", "15:00")
        val range = DateUtils.todayRange(now)
        assertEquals(ms("2026-12-18"), range.first)
        assertEquals(DateUtils.DAY_MS, range.last + 1 - range.first)
    }
}
