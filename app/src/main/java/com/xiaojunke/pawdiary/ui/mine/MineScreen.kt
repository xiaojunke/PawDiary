package com.xiaojunke.pawdiary.ui.mine

import android.app.Activity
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
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xiaojunke.pawdiary.PawApplication
import com.xiaojunke.pawdiary.R
import com.xiaojunke.pawdiary.data.SessionStore
import com.xiaojunke.pawdiary.data.SettingsStore
import com.xiaojunke.pawdiary.ui.AppViewModel
import com.xiaojunke.pawdiary.ui.components.ClickableRow
import com.xiaojunke.pawdiary.ui.components.PawCard

/**
 * “我的”页：账号卡片（用户名 + 登录通道）、宠物数 / 记录数统计、
 * 语言切换（中文 / English）、主题（跟随系统 / 浅色 / 深色）、关于、退出登录。
 */
@Composable
fun MineScreen(
    username: String,
    channel: String,
    appVm: AppViewModel = viewModel(),
    vm: MineViewModel = viewModel()
) {
    val context = LocalContext.current
    val settings = remember {
        (context.applicationContext as PawApplication).container.settings
    }
    val themeMode by appVm.themeMode.collectAsStateWithLifecycle()
    val stats by vm.stats.collectAsStateWithLifecycle()
    val language = remember { settings.language() }

    var showLanguageDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(username) { vm.load(username) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.mine_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        // 账号卡片
        PawCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 14.dp)
                ) {
                    Text(
                        text = username,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(
                            if (channel == SessionStore.CHANNEL_NETWORK) R.string.mine_channel_network
                            else R.string.mine_channel_local
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }

        // 统计卡片
        PawCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stats.petCount.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.mine_stat_pets),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stats.recordCount.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.mine_stat_records),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Text(
            text = stringResource(R.string.mine_settings_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 4.dp)
        )

        ClickableRow(
            title = stringResource(R.string.setting_language),
            trailing = if (language == SettingsStore.LANG_EN) stringResource(R.string.setting_language_en)
            else stringResource(R.string.setting_language_zh),
            onClick = { showLanguageDialog = true }
        )
        ClickableRow(
            title = stringResource(R.string.setting_theme),
            trailing = when (themeMode) {
                SettingsStore.THEME_LIGHT -> stringResource(R.string.setting_theme_light)
                SettingsStore.THEME_DARK -> stringResource(R.string.setting_theme_dark)
                else -> stringResource(R.string.setting_theme_system)
            },
            onClick = { showThemeDialog = true }
        )
        ClickableRow(
            title = stringResource(R.string.setting_about),
            onClick = { showAboutDialog = true }
        )
        ClickableRow(
            title = stringResource(R.string.setting_logout),
            onClick = { showLogoutDialog = true }
        )
    }

    if (showLanguageDialog) {
        val options = listOf(
            SettingsStore.LANG_ZH to stringResource(R.string.setting_language_zh),
            SettingsStore.LANG_EN to stringResource(R.string.setting_language_en)
        )
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(stringResource(R.string.setting_language)) },
            text = {
                Column {
                    options.forEach { (lang, label) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showLanguageDialog = false
                                    if (lang != settings.language()) {
                                        appVm.setLanguage(lang)
                                        // 语言资源在 attachBaseContext 时生效，重建 Activity 让界面立刻切换
                                        (context as? Activity)?.recreate()
                                    }
                                }
                                .padding(vertical = 6.dp)
                        ) {
                            RadioButton(
                                selected = language == lang,
                                onClick = null
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        )
    }

    if (showThemeDialog) {
        val options = listOf(
            SettingsStore.THEME_SYSTEM to stringResource(R.string.setting_theme_system),
            SettingsStore.THEME_LIGHT to stringResource(R.string.setting_theme_light),
            SettingsStore.THEME_DARK to stringResource(R.string.setting_theme_dark)
        )
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text(stringResource(R.string.setting_theme)) },
            text = {
                Column {
                    options.forEach { (mode, label) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showThemeDialog = false
                                    appVm.setThemeMode(mode)
                                }
                                .padding(vertical = 6.dp)
                        ) {
                            RadioButton(selected = themeMode == mode, onClick = null)
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text(stringResource(R.string.about_title)) },
            text = { Text(stringResource(R.string.about_text)) },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text(stringResource(R.string.common_ok))
                }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(stringResource(R.string.setting_logout)) },
            text = { Text(stringResource(R.string.setting_logout_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    appVm.logout()
                }) {
                    Text(stringResource(R.string.common_confirm), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        )
    }
}
