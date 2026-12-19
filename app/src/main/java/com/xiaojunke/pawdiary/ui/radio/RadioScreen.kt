package com.xiaojunke.pawdiary.ui.radio

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.xiaojunke.pawdiary.R
import com.xiaojunke.pawdiary.service.RadioPlayer
import com.xiaojunke.pawdiary.service.RadioService
import com.xiaojunke.pawdiary.ui.components.PawCard
import com.xiaojunke.pawdiary.ui.components.SectionTitle
import com.xiaojunke.pawdiary.ui.components.SelectChip
import kotlinx.coroutines.delay

/**
 * 安抚电台页：
 * - 页面可见期间 bindService 拿 Binder（服务由 RadioService 管理播放与通知）；
 * - 4 条音轨点选即切换播放，播放 / 暂停 / 停止走服务动作；
 * - 定时关闭可选 15 / 30 / 60 分钟或不定时，剩余时间每秒刷新。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RadioScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val state by RadioPlayer.state.collectAsStateWithLifecycle()
    var selectedTimer by rememberSaveable { mutableIntStateOf(0) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // 绑定服务：屏幕在的时候保持连接；离开页面只是解绑，正在播放的前台服务不受影响
    DisposableEffect(Unit) {
        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {}
            override fun onServiceDisconnected(name: ComponentName?) {}
        }
        val intent = Intent(context, RadioService::class.java)
        context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
        onDispose {
            runCatching { context.unbindService(connection) }
        }
    }

    // 定时关闭倒计时：每秒刷新一次剩余时间；定时结束后服务会把 timerEndAt 清 0
    LaunchedEffect(state.timerEndAt) {
        val endAt = state.timerEndAt
        if (endAt <= 0L) {
            selectedTimer = 0
        }
        now = System.currentTimeMillis()
        while (endAt > System.currentTimeMillis()) {
            now = System.currentTimeMillis()
            delay(1000)
        }
        now = System.currentTimeMillis()
    }

    val track = RadioPlayer.tracks[state.trackIndex.coerceIn(RadioPlayer.tracks.indices)]
    val remainingSec = if (state.timerEndAt > now) ((state.timerEndAt - now) / 1000).toInt() else 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.radio_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 正在播放卡片
            PawCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.MusicNote,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(46.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = stringResource(track.nameRes),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                    Text(
                        text = stringResource(
                            if (state.isPlaying) R.string.radio_status_playing else R.string.radio_status_paused
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (state.isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        modifier = Modifier.padding(top = 14.dp)
                    ) {
                        FilledIconButton(
                            onClick = { RadioService.send(context, RadioService.ACTION_TOGGLE) },
                            modifier = Modifier.size(60.dp)
                        ) {
                            Icon(
                                imageVector = if (state.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = stringResource(
                                    if (state.isPlaying) R.string.radio_action_pause else R.string.radio_action_play
                                ),
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        OutlinedIconButton(
                            onClick = { RadioService.send(context, RadioService.ACTION_STOP) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Stop,
                                contentDescription = stringResource(R.string.radio_action_stop)
                            )
                        }
                    }
                }
            }

            SectionTitle(text = stringResource(R.string.radio_tracks_title))
            RadioPlayer.tracks.forEachIndexed { index, t ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            RadioService.send(context, RadioService.ACTION_PLAY, trackIndex = index)
                        },
                    shape = MaterialTheme.shapes.medium,
                    color = if (index == state.trackIndex) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(t.nameRes),
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (index == state.trackIndex) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (index == state.trackIndex) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = stringResource(R.string.radio_current),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            SectionTitle(text = stringResource(R.string.radio_timer_title))
            val timerOptions = listOf(
                0 to R.string.radio_timer_off,
                15 to R.string.radio_timer_15,
                30 to R.string.radio_timer_30,
                60 to R.string.radio_timer_60
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                timerOptions.take(2).forEach { (minutes, labelRes) ->
                    SelectChip(
                        text = stringResource(labelRes),
                        selected = selectedTimer == minutes,
                        onClick = {
                            selectedTimer = minutes
                            RadioService.send(context, RadioService.ACTION_SET_TIMER, minutes = minutes)
                        }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                timerOptions.drop(2).forEach { (minutes, labelRes) ->
                    SelectChip(
                        text = stringResource(labelRes),
                        selected = selectedTimer == minutes,
                        onClick = {
                            selectedTimer = minutes
                            RadioService.send(context, RadioService.ACTION_SET_TIMER, minutes = minutes)
                        }
                    )
                }
            }
            if (state.timerEndAt > now) {
                Text(
                    text = stringResource(
                        R.string.radio_timer_remaining,
                        String.format(java.util.Locale.US, "%02d:%02d", remainingSec / 60, remainingSec % 60)
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = stringResource(R.string.radio_tip),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}
