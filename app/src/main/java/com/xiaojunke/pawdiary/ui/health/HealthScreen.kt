package com.xiaojunke.pawdiary.ui.health

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.xiaojunke.pawdiary.R
import com.xiaojunke.pawdiary.ui.common.PlaceholderScreen

/** 健康页（沈世涛 · P1）：提醒 / 体重两个子页签。 */
@Composable
fun HealthScreen() {
    PlaceholderScreen(
        title = stringResource(R.string.health_title),
        description = stringResource(R.string.health_placeholder),
        icon = Icons.Filled.Favorite
    )
}
