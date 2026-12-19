package com.xiaojunke.pawdiary.util

import android.content.Context
import androidx.core.app.NotificationManagerCompat
import com.xiaojunke.pawdiary.data.repo.ReminderRepository

/**
 * 提醒闹钟与登录会话对齐（不改数据库）：
 * - 退出登录：取消库里所有提醒的闹钟，并撤掉通知栏里残留的提醒通知；
 * - 登录 / 启动时：只为当前用户启用的提醒重挂闹钟，换号后不会收到上一个账号的提醒。
 * 单条提醒的排程与取消仍由 ReminderScheduler 负责，这里只做“按账号批量同步”。
 */
object ReminderAlarmSync {

    fun cancelAll(context: Context, repository: ReminderRepository) {
        val manager = NotificationManagerCompat.from(context)
        repository.listAllIds().forEach { id ->
            ReminderScheduler.cancel(context, id)
            manager.cancel(id.toInt())
        }
    }

    fun armForUser(context: Context, repository: ReminderRepository, username: String) {
        repository.listEnabledByUser(username).forEach { ReminderScheduler.schedule(context, it) }
    }
}
