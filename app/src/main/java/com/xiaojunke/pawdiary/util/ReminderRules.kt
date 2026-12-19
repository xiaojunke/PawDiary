package com.xiaojunke.pawdiary.util

/**
 * 提醒完成后的“下一次到期时间”规则（纯函数，可单元测试）。
 * repeatDays <= 0：一次性提醒，dueAt 不变、enabled 置为 false（由调用方处理）；
 * repeatDays > 0：从原到期时间按周期往后推，直到落在 now 之后。
 */
object ReminderRules {

    fun nextDueAt(dueAt: Long, repeatDays: Int, now: Long): Long {
        if (repeatDays <= 0) return dueAt
        val step = repeatDays * DateUtils.DAY_MS
        if (dueAt > now) return dueAt
        // 先算出至少差多少步才能超过 now，再一次性推进，避免超长 for 循环
        val steps = (now - dueAt) / step + 1
        return dueAt + steps * step
    }
}
