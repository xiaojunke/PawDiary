package com.xiaojunke.pawdiary.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.xiaojunke.pawdiary.data.model.Reminder
import com.xiaojunke.pawdiary.service.ReminderReceiver

/**
 * 提醒闹钟排程：保存提醒时排下一次 due_at，关闭/删除时取消。
 * 用 setAndAllowWhileIdle（非精确闹钟），不需要 SCHEDULE_EXACT_ALARM 权限；
 * 设备重启后不会自动恢复闹钟（写入报告已知限制）。
 */
object ReminderScheduler {

    fun schedule(context: Context, reminder: Reminder) {
        if (!reminder.enabled) {
            cancel(context, reminder.id)
            return
        }
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = pendingIntent(context, reminder.id)
        try {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminder.dueAt, pending)
        } catch (e: SecurityException) {
            // 个别 ROM 限制后台闹钟时退回普通 set，保证不崩
            alarmManager.set(AlarmManager.RTC_WAKEUP, reminder.dueAt, pending)
        }
    }

    fun cancel(context: Context, reminderId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent(context, reminderId))
    }

    private fun pendingIntent(context: Context, reminderId: Long): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_REMINDER_ID, reminderId)
            // 用 action 区分不同提醒，避免 PendingIntent extras 被复用
            action = "com.xiaojunke.pawdiary.REMINDER_$reminderId"
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            PendingIntent.getBroadcast(context, reminderId.toInt(), intent, flags)
        } else {
            PendingIntent.getBroadcast(context, reminderId.toInt(), intent, flags)
        }
    }
}
