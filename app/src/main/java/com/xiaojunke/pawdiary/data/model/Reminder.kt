package com.xiaojunke.pawdiary.data.model

/**
 * 健康提醒（疫苗 / 驱虫 / 其他）。
 * [dueAt] 是下一次到期时间（毫秒时间戳）；[repeatDays] 为 0 表示一次性。
 * 完成打卡时写 [lastDoneAt]：重复提醒把 dueAt 往后推，一次性提醒 enabled 置为 false。
 */
data class Reminder(
    val id: Long = 0L,
    val petId: Long,
    val type: Int = TYPE_VACCINE,
    val title: String,
    val dueAt: Long,
    val repeatDays: Int = 0,
    val enabled: Boolean = true,
    val note: String = "",
    val lastDoneAt: Long? = null,
    val createdAt: Long = 0L
) {
    companion object {
        const val TYPE_VACCINE = 1
        const val TYPE_DEWORM = 2
        const val TYPE_OTHER = 3
    }
}
