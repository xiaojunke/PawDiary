package com.xiaojunke.pawdiary.ui.food

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xiaojunke.pawdiary.R
import com.xiaojunke.pawdiary.data.model.Food
import com.xiaojunke.pawdiary.ui.components.EmptyHint
import com.xiaojunke.pawdiary.ui.components.SafetyBadge
import com.xiaojunke.pawdiary.ui.components.SelectChip
import com.xiaojunke.pawdiary.ui.components.foodCategoryText

/**
 * 能不能吃列表页：搜索框 + 分类胶囊（全部 / 水果 / 蔬菜 / 肉蛋 / 谷物 / 坚果 / 饮品 / 零食 / 其他）
 * + 结果列表，点击进入详情。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodsScreen(
    onBack: () -> Unit,
    onOpenDetail: (Long) -> Unit,
    vm: FoodsViewModel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()

    // null 表示“全部”，其余与数据库 food.category 的中文键一一对应
    val categories: List<Pair<String?, Int>> = listOf(
        null to R.string.food_cat_all,
        "水果" to R.string.food_cat_fruit,
        "蔬菜" to R.string.food_cat_vegetable,
        "肉蛋" to R.string.food_cat_meat,
        "谷物" to R.string.food_cat_grain,
        "坚果" to R.string.food_cat_nut,
        "饮品" to R.string.food_cat_drink,
        "零食" to R.string.food_cat_snack,
        "其他" to R.string.food_cat_other
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.food_list_title)) },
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
        ) {
            OutlinedTextField(
                value = state.keyword,
                onValueChange = { vm.setKeyword(it) },
                placeholder = { Text(stringResource(R.string.food_search_hint)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories.size) { index ->
                    val (key, labelRes) = categories[index]
                    SelectChip(
                        text = stringResource(labelRes),
                        selected = state.category == key,
                        onClick = { vm.setCategory(key) }
                    )
                }
            }

            when {
                state.loading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }

                state.filtered.isEmpty() -> EmptyHint(
                    text = stringResource(R.string.food_empty),
                    modifier = Modifier.fillMaxWidth().padding(top = 24.dp)
                )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.filtered, key = { it.id }) { food ->
                        FoodRow(food = food, onClick = { onOpenDetail(food.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun FoodRow(food: Food, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = food.name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (food.alias.isNotBlank()) {
                        Text(
                            text = "  ${food.alias}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Text(
                    text = "${foodCategoryText(food.category)} · ${food.summary}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            SafetyBadge(safety = food.safety, modifier = Modifier.padding(start = 8.dp))
        }
    }
}
