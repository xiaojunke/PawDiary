package com.xiaojunke.pawdiary.ui.home

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.xiaojunke.pawdiary.R
import com.xiaojunke.pawdiary.ui.common.PlaceholderScreen

/** 首页（付朝炜 · P1）：宠物卡片切换、今日护理打卡。 */
@Composable
fun HomeScreen() {
    PlaceholderScreen(
        title = stringResource(R.string.home_title),
        description = stringResource(R.string.home_placeholder),
        icon = Icons.Filled.Home
    )
}
