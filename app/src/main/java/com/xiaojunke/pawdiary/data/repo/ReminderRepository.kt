package com.xiaojunke.pawdiary.data.repo

import com.xiaojunke.pawdiary.data.local.ReminderDao
import com.xiaojunke.pawdiary.data.model.Reminder
import com.xiaojunke.pawdiary.util.ReminderRules

/**
 * 健康提醒仓库。
 * 完成打卡规则：写 last_done_at；重复提醒把 due_at 推到 now 之后的下一周期；
 * 一次性提醒把 enabled 置为 false（列表里保留，显示为已完成）。
 */
class ReminderRepository(private val reminderDao: ReminderDao) {

    fun listByPet(petId: Long): List<Reminder> = reminderDao.listByPet(petId)

    fun getById(id: Long): Reminder? = reminderDao.getById(id)

    /** id 为 0 视为新增；返回保存后的 id */
    fun save(reminder: Reminder): Long {
        return if (reminder.id == 0L) {
            reminderDao.insert(reminder.copy(createdAt = System.currentTimeMillis()))
        } else {
            reminderDao.update(reminder)
            reminder.id
        }
    }

    fun delete(id: Long): Int = reminderDao.delete(id)

    fun setEnabled(id: Long, enabled: Boolean): Int = reminderDao.setEnabled(id, enabled)

    /** 全库提醒 id（不分账号），退出登录取消闹钟时使用 */
    fun listAllIds(): List<Long> = reminderDao.listAllIds()

    /** 指定用户启用的提醒，登录后重挂闹钟时使用 */
    fun listEnabledByUser(username: String): List<Reminder> = reminderDao.listEnabledByUser(username)

    /**
     * 点击“完成”：一次性提醒直接停用；重复提醒把到期时间推到下一次。
     * 返回更新后的提醒（找不到则返回 null）。
     */
    fun markDone(id: Long, now: Long = System.currentTimeMillis()): Reminder? {
        val old = reminderDao.getById(id) ?: return null
        val repeat = old.repeatDays
        val nextDue = ReminderRules.nextDueAt(old.dueAt, repeat, now)
        val stillEnabled = repeat > 0
        reminderDao.updateDone(id, now, nextDue, stillEnabled)
        return old.copy(lastDoneAt = now, dueAt = nextDue, enabled = stillEnabled)
    }
}
