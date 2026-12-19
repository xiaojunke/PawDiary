package com.xiaojunke.pawdiary.ui.tools

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.xiaojunke.pawdiary.R
import com.xiaojunke.pawdiary.ui.common.PlaceholderScreen

/** 工具页（龚晨曦 · P1）：能不能吃、安抚电台入口。 */
@Composable
fun ToolsScreen() {
    PlaceholderScreen(
        title = stringResource(R.string.tools_title),
        description = stringResource(R.string.tools_placeholder),
        icon = Icons.Filled.Build
    )
}
