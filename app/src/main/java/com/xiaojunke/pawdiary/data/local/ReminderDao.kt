package com.xiaojunke.pawdiary.data.local

import android.content.ContentValues
import android.database.Cursor
import com.xiaojunke.pawdiary.data.model.Reminder

/** 健康提醒表 reminder 的读写。完成打卡的推进规则放在 ReminderRepository 里。 */
class ReminderDao(private val helper: DbHelper) {

    fun listByPet(petId: Long): List<Reminder> {
        val list = ArrayList<Reminder>()
        val c = helper.readableDatabase.query(
            "reminder", null, "pet_id=?", arrayOf(petId.toString()), null, null, "due_at ASC"
        )
        c.use {
            while (it.moveToNext()) list.add(readReminder(it))
        }
        return list
    }

    fun getById(id: Long): Reminder? {
        val c = helper.readableDatabase.query("reminder", null, "id=?", arrayOf(id.toString()), null, null, null)
        c.use {
            if (!it.moveToFirst()) return null
            return readReminder(it)
        }
    }

    fun insert(r: Reminder): Long {
        return helper.writableDatabase.insert("reminder", null, toValues(r, includeCreateTime = true))
    }

    fun update(r: Reminder): Int {
        return helper.writableDatabase.update(
            "reminder", toValues(r, includeCreateTime = false), "id=?", arrayOf(r.id.toString())
        )
    }

    /** 写回完成状态：last_done_at、enabled 与推进后的 due_at 一起更新 */
    fun updateDone(id: Long, lastDoneAt: Long, dueAt: Long, enabled: Boolean): Int {
        val values = ContentValues().apply {
            put("last_done_at", lastDoneAt)
            put("due_at", dueAt)
            put("enabled", if (enabled) 1 else 0)
        }
        return helper.writableDatabase.update("reminder", values, "id=?", arrayOf(id.toString()))
    }

    fun setEnabled(id: Long, enabled: Boolean): Int {
        val values = ContentValues().apply { put("enabled", if (enabled) 1 else 0) }
        return helper.writableDatabase.update("reminder", values, "id=?", arrayOf(id.toString()))
    }

    fun delete(id: Long): Int {
        return helper.writableDatabase.delete("reminder", "id=?", arrayOf(id.toString()))
    }

    fun deleteByPet(petId: Long): Int {
        return helper.writableDatabase.delete("reminder", "pet_id=?", arrayOf(petId.toString()))
    }

    /** 所有提醒的 id：退出登录时批量取消闹钟与通知用 */
    fun listAllIds(): List<Long> {
        val ids = ArrayList<Long>()
        helper.readableDatabase.rawQuery("SELECT id FROM reminder", null).use {
            while (it.moveToNext()) ids.add(it.getLong(0))
        }
        return ids
    }

    /** 某个用户全部宠物下仍启用的提醒：登录后按账号重挂闹钟用 */
    fun listEnabledByUser(username: String): List<Reminder> {
        val list = ArrayList<Reminder>()
        val sql = """
            SELECT r.id, r.pet_id, r.type, r.title, r.due_at, r.repeat_days, r.enabled,
                   r.note, r.last_done_at, r.created_at
            FROM reminder r INNER JOIN pet p ON r.pet_id = p.id
            WHERE p.username = ? AND r.enabled = 1
        """.trimIndent()
        helper.readableDatabase.rawQuery(sql, arrayOf(username)).use {
            while (it.moveToNext()) list.add(readReminder(it))
        }
        return list
    }

    private fun toValues(r: Reminder, includeCreateTime: Boolean): ContentValues {
        return ContentValues().apply {
            put("pet_id", r.petId)
            put("type", r.type)
            put("title", r.title)
            put("due_at", r.dueAt)
            put("repeat_days", r.repeatDays)
            put("enabled", if (r.enabled) 1 else 0)
            put("note", r.note)
            if (r.lastDoneAt != null) put("last_done_at", r.lastDoneAt) else putNull("last_done_at")
            if (includeCreateTime) put("created_at", r.createdAt)
        }
    }

    private fun readReminder(c: Cursor): Reminder {
        val lastIndex = c.getColumnIndexOrThrow("last_done_at")
        return Reminder(
            id = c.getLong(c.getColumnIndexOrThrow("id")),
            petId = c.getLong(c.getColumnIndexOrThrow("pet_id")),
            type = c.getInt(c.getColumnIndexOrThrow("type")),
            title = c.getString(c.getColumnIndexOrThrow("title")),
            dueAt = c.getLong(c.getColumnIndexOrThrow("due_at")),
            repeatDays = c.getInt(c.getColumnIndexOrThrow("repeat_days")),
            enabled = c.getInt(c.getColumnIndexOrThrow("enabled")) != 0,
            note = c.getString(c.getColumnIndexOrThrow("note")),
            lastDoneAt = if (c.isNull(lastIndex)) null else c.getLong(lastIndex),
            createdAt = c.getLong(c.getColumnIndexOrThrow("created_at"))
        )
    }
}
