package com.xiaojunke.pawdiary.service

import android.Manifest
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.xiaojunke.pawdiary.PawApplication
import com.xiaojunke.pawdiary.util.NotificationHelper

/**
 * 提醒到点广播：AlarmManager 触发后查一次数据库确认提醒仍启用，再发通知。
 * 提醒在到点前被删掉或停用就不发。
 */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(EXTRA_REMINDER_ID, -1L)
        if (id <= 0L) return

        val app = context.applicationContext as PawApplication
        val container = app.container
        val reminder = container.reminderRepository.getById(id) ?: return
        if (!reminder.enabled) return

        // Android 13+ 没有通知权限时直接放弃，避免 SecurityException
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        NotificationHelper.ensureChannels(context)
        val petName = container.petRepository.getPet(reminder.petId)?.name ?: ""
        val notification = NotificationHelper.buildReminder(context, reminder, petName)
        NotificationManagerCompat.from(context).notify(reminder.id.toInt(), notification)
    }

    companion object {
        const val EXTRA_REMINDER_ID = "extra_reminder_id"
    }
}
