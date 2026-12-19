package com.xiaojunke.pawdiary.util

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.xiaojunke.pawdiary.MainActivity
import com.xiaojunke.pawdiary.R
import com.xiaojunke.pawdiary.data.model.Reminder
import com.xiaojunke.pawdiary.ui.navigation.Routes

/** 通知渠道与通知构建的集中处：健康提醒渠道 + 电台前台渠道。 */
object NotificationHelper {

    const val CHANNEL_REMINDER = "health_reminders"
    const val CHANNEL_RADIO = "radio_playback"

    /** 首次启动或每次发通知前调用，重复创建不会报错 */
    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val ctx = LocaleHelper.wrapForApp(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val reminder = NotificationChannel(
            CHANNEL_REMINDER,
            ctx.getString(R.string.notif_channel_reminder),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = ctx.getString(R.string.notif_channel_reminder_desc)
        }
        val radio = NotificationChannel(
            CHANNEL_RADIO,
            ctx.getString(R.string.notif_channel_radio),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = ctx.getString(R.string.notif_channel_radio_desc)
            setShowBadge(false)
        }
        manager.createNotificationChannel(reminder)
        manager.createNotificationChannel(radio)
    }

    /** 提醒到点通知：标题是提醒标题，副标题带宠物名与类型；点击进入健康页 */
    fun buildReminder(context: Context, reminder: Reminder, petName: String): Notification {
        val ctx = LocaleHelper.wrapForApp(context)
        val tapIntent = Intent(context, MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_ROUTE, Routes.HEALTH)
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        val pending = PendingIntent.getActivity(
            context,
            reminder.id.toInt(),
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val typeLabel = when (reminder.type) {
            Reminder.TYPE_VACCINE -> ctx.getString(R.string.remind_type_vaccine)
            Reminder.TYPE_DEWORM -> ctx.getString(R.string.remind_type_deworm)
            else -> ctx.getString(R.string.remind_type_other)
        }
        return NotificationCompat.Builder(context, CHANNEL_REMINDER)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(reminder.title)
            .setContentText(ctx.getString(R.string.notif_reminder_content, petName, typeLabel))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()
    }
}
