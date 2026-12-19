package com.xiaojunke.pawdiary.service

import android.content.Context
import android.media.MediaPlayer
import androidx.annotation.StringRes
import com.xiaojunke.pawdiary.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * 安抚电台播放器的全局单例：
 * - 持有 MediaPlayer 与 StateFlow<RadioState>，界面、通知、服务都订阅同一份状态；
 * - 切音轨时先释放旧的 MediaPlayer 再新建，不会两首叠着播；
 * - 白噪音素材放在 res/raw，setLooping(true) 循环播放。
 */
object RadioPlayer {

    data class Track(val resId: Int, @param:StringRes val nameRes: Int)

    data class RadioState(
        val trackIndex: Int = 0,
        val isPlaying: Boolean = false,
        /** 定时关闭的结束时间戳；0 表示没有开启定时 */
        val timerEndAt: Long = 0L
    )

    val tracks: List<Track> = listOf(
        Track(R.raw.rain, R.string.radio_track_rain),
        Track(R.raw.waves, R.string.radio_track_waves),
        Track(R.raw.fire, R.string.radio_track_fire),
        Track(R.raw.snore, R.string.radio_track_snore)
    )

    private var player: MediaPlayer? = null
    private var loadedIndex: Int = -1

    private val _state = MutableStateFlow(RadioState())
    val state: StateFlow<RadioState> = _state.asStateFlow()

    /** 播放指定音轨；索引非法时按 0 处理 */
    @Synchronized
    fun play(context: Context, index: Int) {
        val target = if (index in tracks.indices) index else 0
        if (player == null || loadedIndex != target) {
            releasePlayer()
            player = MediaPlayer.create(context.applicationContext, tracks[target].resId)?.apply {
                isLooping = true
            }
            loadedIndex = target
        }
        player?.start()
        _state.update { it.copy(trackIndex = target, isPlaying = true) }
    }

    @Synchronized
    fun pause() {
        player?.let { if (it.isPlaying) it.pause() }
        _state.update { it.copy(isPlaying = false) }
    }

    @Synchronized
    fun stop() {
        player?.let {
            if (it.isPlaying) it.pause()
            it.seekTo(0)
        }
        _state.update { it.copy(isPlaying = false, timerEndAt = 0L) }
    }

    /** 服务销毁或应用退出时释放播放器 */
    @Synchronized
    fun release() {
        releasePlayer()
        _state.update { it.copy(isPlaying = false) }
    }

    fun setTimerEnd(endAt: Long) {
        _state.update { it.copy(timerEndAt = endAt) }
    }

    private fun releasePlayer() {
        player?.release()
        player = null
        loadedIndex = -1
    }
}
