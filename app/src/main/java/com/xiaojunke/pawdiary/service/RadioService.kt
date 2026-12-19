package com.xiaojunke.pawdiary.service

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.media.AudioManager
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.xiaojunke.pawdiary.MainActivity
import com.xiaojunke.pawdiary.R
import com.xiaojunke.pawdiary.ui.navigation.Routes
import com.xiaojunke.pawdiary.util.LocaleHelper
import com.xiaojunke.pawdiary.util.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 安抚电台前台服务：
 * - 播放动作由 RadioPlayer 完成，这里负责 startForeground + 通知栏（音轨名、播放/暂停、关闭）；
 * - 定时关闭：到点自动暂停并清除定时；耳机拔出（ACTION_AUDIO_BECOMING_NOISY）自动暂停；
 * - 界面通过 LocalBinder 拿到服务实例调用方法，状态统一从 RadioPlayer.state 订阅。
 */
class RadioService : Service() {

    inner class LocalBinder : Binder() {
        fun getService(): RadioService = this@RadioService
    }

    private val binder = LocalBinder()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var timerJob: Job? = null
    private var isForeground = false

    // 耳机拔出时系统会发这个广播：自动暂停，避免外放吵到别人
    private val becomingNoisyReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) {
                RadioPlayer.pause()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        alive = true
        NotificationHelper.ensureChannels(this)
        ContextCompat.registerReceiver(
            this,
            becomingNoisyReceiver,
            IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        // 状态一变就刷新通知栏文字与按钮
        scope.launch {
            RadioPlayer.state.collect { state ->
                if (isForeground) {
                    NotificationManagerCompat.from(this@RadioService)
                        .notify(NOTIFICATION_ID, buildNotification(state))
                }
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        NotificationHelper.ensureChannels(this)
        when (intent?.action) {
            ACTION_STOP -> {
                stopPlayback()
                return START_NOT_STICKY
            }
            ACTION_PLAY -> {
                ensureForeground()
                playTrack(intent.getIntExtra(EXTRA_TRACK_INDEX, RadioPlayer.state.value.trackIndex))
            }
            ACTION_TOGGLE -> {
                ensureForeground()
                toggle()
            }
            ACTION_PAUSE -> {
                ensureForeground()
                RadioPlayer.pause()
            }
            ACTION_SET_TIMER -> {
                ensureForeground()
                setTimer(intent.getIntExtra(EXTRA_TIMER_MINUTES, 0))
            }
            else -> {
                // 只是 bindService 拉起来的，不需要做别的事
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        timerJob?.cancel()
        runCatching { unregisterReceiver(becomingNoisyReceiver) }
        scope.cancel()
        RadioPlayer.release()
        isForeground = false
        alive = false
        super.onDestroy()
    }

    // ------------------------------------------------------------------
    // 供界面 / 通知调用的控制方法
    // ------------------------------------------------------------------

    fun playTrack(index: Int) {
        ensureForeground()
        RadioPlayer.play(this, index)
    }

    fun toggle() {
        val state = RadioPlayer.state.value
        if (state.isPlaying) {
            RadioPlayer.pause()
        } else {
            RadioPlayer.play(this, state.trackIndex)
        }
    }

    fun pausePlayback() {
        RadioPlayer.pause()
    }

    /** minutes <= 0 表示取消定时；取消后保留当前播放 */
    fun setTimer(minutes: Int) {
        timerJob?.cancel()
        timerJob = null
        if (minutes <= 0) {
            RadioPlayer.setTimerEnd(0L)
            return
        }
        ensureForeground()
        val endAt = System.currentTimeMillis() + minutes * 60_000L
        RadioPlayer.setTimerEnd(endAt)
        timerJob = scope.launch {
            delay(minutes * 60_000L)
            RadioPlayer.pause()
            RadioPlayer.setTimerEnd(0L)
        }
    }

    fun stopPlayback() {
        timerJob?.cancel()
        timerJob = null
        RadioPlayer.stop()
        if (isForeground) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            isForeground = false
        }
        stopSelf()
    }

    // ------------------------------------------------------------------
    // 前台通知
    // ------------------------------------------------------------------

    private fun ensureForeground() {
        val notification = buildNotification(RadioPlayer.state.value)
        if (!isForeground) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
            isForeground = true
        } else {
            NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, notification)
        }
    }

    private fun buildNotification(state: RadioPlayer.RadioState): Notification {
        // 通知栏文案跟随应用语言设置，而不是系统语言
        val ctx = LocaleHelper.wrapForApp(this)
        val track = RadioPlayer.tracks[state.trackIndex.coerceIn(RadioPlayer.tracks.indices)]
        val trackName = ctx.getString(track.nameRes)

        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val toggleLabel = ctx.getString(if (state.isPlaying) R.string.radio_action_pause else R.string.radio_action_play)
        val toggleIcon = if (state.isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play

        val togglePending = PendingIntent.getService(
            this, REQ_TOGGLE,
            Intent(this, RadioService::class.java).setAction(ACTION_TOGGLE), flags
        )
        val stopPending = PendingIntent.getService(
            this, REQ_STOP,
            Intent(this, RadioService::class.java).setAction(ACTION_STOP), flags
        )
        val contentPending = PendingIntent.getActivity(
            this, REQ_OPEN,
            Intent(this, MainActivity::class.java).apply {
                putExtra(MainActivity.EXTRA_ROUTE, Routes.TOOLS)
                addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            },
            flags
        )

        val statusText = if (state.isPlaying) {
            ctx.getString(R.string.notif_radio_playing)
        } else {
            ctx.getString(R.string.notif_radio_paused)
        }

        return NotificationCompat.Builder(this, NotificationHelper.CHANNEL_RADIO)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle(trackName)
            .setContentText(statusText)
            .setContentIntent(contentPending)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(toggleIcon, toggleLabel, togglePending)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, ctx.getString(R.string.radio_action_stop), stopPending)
            .build()
    }

    companion object {
        const val ACTION_PLAY = "com.xiaojunke.pawdiary.action.RADIO_PLAY"
        const val ACTION_TOGGLE = "com.xiaojunke.pawdiary.action.RADIO_TOGGLE"
        const val ACTION_PAUSE = "com.xiaojunke.pawdiary.action.RADIO_PAUSE"
        const val ACTION_STOP = "com.xiaojunke.pawdiary.action.RADIO_STOP"
        const val ACTION_SET_TIMER = "com.xiaojunke.pawdiary.action.RADIO_SET_TIMER"
        const val EXTRA_TRACK_INDEX = "extra_track_index"
        const val EXTRA_TIMER_MINUTES = "extra_timer_minutes"

        private const val NOTIFICATION_ID = 1001
        private const val REQ_TOGGLE = 11
        private const val REQ_STOP = 12
        private const val REQ_OPEN = 13

        /** 服务存活标记：服务未启动时不要为了“停止”再把它拉起来 */
        @Volatile
        private var alive = false

        /** 退出登录时清理上一个账号的播放与通知；服务没跑就什么都不做 */
        fun stopIfRunning(context: Context) {
            if (alive) {
                context.applicationContext.startService(
                    Intent(context.applicationContext, RadioService::class.java).setAction(ACTION_STOP)
                )
            }
        }

        /** 从界面发起的控制统一走这里：界面处于前台，直接 startService 即可 */
        fun send(context: Context, action: String, trackIndex: Int? = null, minutes: Int? = null) {
            val intent = Intent(context.applicationContext, RadioService::class.java).setAction(action)
            if (trackIndex != null) intent.putExtra(EXTRA_TRACK_INDEX, trackIndex)
            if (minutes != null) intent.putExtra(EXTRA_TIMER_MINUTES, minutes)
            context.applicationContext.startService(intent)
        }
    }
}
