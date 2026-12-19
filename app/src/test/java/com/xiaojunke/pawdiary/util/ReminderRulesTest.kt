package com.xiaojunke.pawdiary.util

import org.junit.Assert.assertEquals
import org.junit.Test

/** ReminderRules 纯函数测试：一次性与重复提醒的到期时间推进。 */
class ReminderRulesTest {

    private val day = DateUtils.DAY_MS

    @Test
    fun onceReminder_keepsDueAt() {
        val due = 1_700_000_000_000L
        assertEquals(due, ReminderRules.nextDueAt(due, 0, due + 100 * day))
    }

    @Test
    fun futureReminder_isNotMoved() {
        val due = 1_700_000_000_000L
        assertEquals(due, ReminderRules.nextDueAt(due, 7, due - 3 * day))
    }

    @Test
    fun repeatReminder_advancesToNextCycleAfterNow() {
        val due = 1_700_000_000_000L
        // 到期后第 10 天完成：下一次应该推到第 14 天
        assertEquals(due + 14 * day, ReminderRules.nextDueAt(due, 7, due + 10 * day))
        // 刚好在到期时刻完成：推到 7 天后
        assertEquals(due + 7 * day, ReminderRules.nextDueAt(due, 7, due))
        // 逾期很久（30 天）完成，30 天周期 → 推到 60 天
        assertEquals(due + 60 * day, ReminderRules.nextDueAt(due, 30, due + 31 * day))
    }
}
