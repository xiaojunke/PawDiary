package com.xiaojunke.pawdiary.ui.health

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xiaojunke.pawdiary.R
import com.xiaojunke.pawdiary.data.model.ExpenseRecord
import com.xiaojunke.pawdiary.data.model.Reminder
import com.xiaojunke.pawdiary.data.model.WeightRecord
import com.xiaojunke.pawdiary.ui.components.CategoryBar
import com.xiaojunke.pawdiary.ui.components.EmptyHint
import com.xiaojunke.pawdiary.ui.components.ExpenseDonut
import com.xiaojunke.pawdiary.ui.components.PawCard
import com.xiaojunke.pawdiary.ui.components.SectionTitle
import com.xiaojunke.pawdiary.ui.components.SelectChip
import com.xiaojunke.pawdiary.ui.components.WeightLineChart
import com.xiaojunke.pawdiary.ui.components.dueText
import com.xiaojunke.pawdiary.ui.components.expenseCategoryText
import com.xiaojunke.pawdiary.ui.components.expenseColor
import com.xiaojunke.pawdiary.ui.components.reminderTypeText
import com.xiaojunke.pawdiary.util.DateUtils
import com.xiaojunke.pawdiary.util.StatsCalculator
import java.util.Locale

/**
 * 健康页：顶部选宠物 + 三个子页签（提醒 / 体重 / 开销）。
 * 提醒页首次进入时申请通知权限；右下角 FAB 按当前页签执行“新增提醒 / 记体重 / 记一笔”。
 */
@Composable
fun HealthScreen(
    initialTab: Int?,
    onTabConsumed: () -> Unit,
    onAddReminder: () -> Unit,
    onEditReminder: (Long) -> Unit,
    vm: HealthViewModel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showWeightDialog by rememberSaveable { mutableStateOf(false) }
    var showExpenseDialog by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(Unit) { vm.bind() }
    LaunchedEffect(initialTab) {
        if (initialTab != null) {
            selectedTab = initialTab.coerceIn(0, 2)
            onTabConsumed()
        }
    }

    // 首页快捷入口跳过来时如果带了初始页签，bind 之后再刷新一次数据即可（数据始终跟当前宠物走）

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            val pet = state.selectedPet
            if (pet == null) {
                if (!state.loading) {
                    EmptyHint(text = stringResource(R.string.health_no_pet))
                }
            } else {
                if (state.pets.size > 1) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.pets.size) { index ->
                            SelectChip(
                                text = state.pets[index].name,
                                selected = index == state.selectedPetIndex,
                                onClick = { vm.selectPet(index) }
                            )
                        }
                    }
                }

                TabRow(selectedTabIndex = selectedTab) {
                    val titles = listOf(
                        R.string.health_tab_reminder,
                        R.string.health_tab_weight,
                        R.string.health_tab_expense
                    )
                    titles.forEachIndexed { index, titleRes ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(stringResource(titleRes)) }
                        )
                    }
                }

                when (selectedTab) {
                    0 -> ReminderTab(
                        reminders = state.reminders,
                        onDone = { vm.markReminderDone(it) },
                        onClick = onEditReminder
                    )

                    1 -> WeightTab(
                        weights = state.weights,
                        onDelete = { vm.deleteWeight(it) }
                    )

                    else -> ExpenseTab(
                        expenses = state.expenses,
                        onDelete = { vm.deleteExpense(it) }
                    )
                }
            }
        }

        if (state.selectedPet != null) {
            FloatingActionButton(
                onClick = {
                    when (selectedTab) {
                        0 -> onAddReminder()
                        1 -> showWeightDialog = true
                        else -> showExpenseDialog = true
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(
                        when (selectedTab) {
                            0 -> R.string.health_fab_reminder
                            1 -> R.string.health_fab_weight
                            else -> R.string.health_fab_expense
                        }
                    )
                )
            }
        }
    }

    if (showWeightDialog) {
        AddWeightDialog(
            onDismiss = { showWeightDialog = false },
            onConfirm = { weight, note ->
                vm.addWeight(weight, note)
                showWeightDialog = false
            }
        )
    }
    if (showExpenseDialog) {
        AddExpenseDialog(
            onDismiss = { showExpenseDialog = false },
            onConfirm = { amount, category, note ->
                vm.addExpense(amount, category, note)
                showExpenseDialog = false
            }
        )
    }
}

@Composable
private fun ReminderTab(
    reminders: List<Reminder>,
    onDone: (Long) -> Unit,
    onClick: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (reminders.isEmpty()) {
            item { EmptyHint(text = stringResource(R.string.remind_empty)) }
        }
        items(reminders, key = { it.id }) { reminder ->
            PawCard(modifier = Modifier.clickable { onClick(reminder.id) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = reminder.title,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = if (reminder.enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            textDecoration = if (reminder.enabled) TextDecoration.None else TextDecoration.LineThrough,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val days = DateUtils.dueDays(reminder.dueAt)
                        val dueColor = when {
                            !reminder.enabled -> MaterialTheme.colorScheme.outline
                            days < 0 -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        Text(
                            text = "${reminderTypeText(reminder.type)} · ${dueText(reminder.dueAt)} · ${DateUtils.formatDate(reminder.dueAt)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = dueColor
                        )
                        if (reminder.note.isNotBlank()) {
                            Text(
                                text = reminder.note,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (reminder.enabled) {
                        TextButton(onClick = { onDone(reminder.id) }) {
                            Text(stringResource(R.string.remind_done))
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.remind_disabled_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeightTab(
    weights: List<WeightRecord>,
    onDelete: (Long) -> Unit
) {
    if (weights.isEmpty()) {
        EmptyHint(
            text = stringResource(R.string.weight_empty),
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp)
        )
        return
    }
    val trend = StatsCalculator.weightTrend(weights)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            PawCard {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = stringResource(
                            R.string.weight_latest_value,
                            StatsCalculator.formatWeight(trend.latest?.weight ?: 0.0)
                        ),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    val deltaText = trend.deltaText()
                    if (deltaText != null) {
                        Text(
                            text = stringResource(R.string.weight_delta, deltaText),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                WeightLineChart(records = weights, modifier = Modifier.padding(top = 10.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = DateUtils.formatDate(weights.first().recordedAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = stringResource(
                            R.string.weight_range,
                            StatsCalculator.formatWeight(weights.minOf { it.weight }),
                            StatsCalculator.formatWeight(weights.maxOf { it.weight })
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        item { SectionTitle(text = stringResource(R.string.weight_list_title)) }
        items(weights.reversed(), key = { it.id }) { record ->
            PawCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${StatsCalculator.formatWeight(record.weight)} kg",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = DateUtils.formatDateTime(record.recordedAt) +
                                if (record.note.isBlank()) "" else " · ${record.note}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { onDelete(record.id) }) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = stringResource(R.string.common_delete),
                            tint = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpenseTab(
    expenses: List<ExpenseRecord>,
    onDelete: (Long) -> Unit
) {
    if (expenses.isEmpty()) {
        EmptyHint(
            text = stringResource(R.string.expense_empty),
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp)
        )
        return
    }

    val month = DateUtils.monthRange()
    val summary = StatsCalculator.summarizeExpenses(expenses, month.first, month.last + 1)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            PawCard {
                Text(
                    text = stringResource(R.string.expense_month_title),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "¥ ${StatsCalculator.formatMoney(summary.total)}",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 2.dp)
                )
                if (summary.total > 0.0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 12.dp)
                    ) {
                        ExpenseDonut(
                            slices = ExpenseRecord.CATEGORIES
                                .filter { (summary.byCategory[it] ?: 0.0) > 0.0 }
                                .map { expenseColor(it) to (summary.byCategory[it] ?: 0.0).toFloat() / summary.total.toFloat() },
                            modifier = Modifier.padding(end = 14.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            ExpenseRecord.CATEGORIES.forEach { category ->
                                val amount = summary.byCategory[category] ?: 0.0
                                if (amount > 0.0) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .background(expenseColor(category), CircleShape)
                                        )
                                        Text(
                                            text = expenseCategoryText(category),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(start = 6.dp)
                                        )
                                        Text(
                                            text = String.format(Locale.US, "%.0f%%", summary.ratio(category) * 100f),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        item { SectionTitle(text = stringResource(R.string.expense_list_title)) }
        items(expenses, key = { it.id }) { record ->
            PawCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = expenseCategoryText(record.category),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "  ¥ ${StatsCalculator.formatMoney(record.amount)}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = DateUtils.formatDateTime(record.spentAt) +
                                if (record.note.isBlank()) "" else " · ${record.note}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { onDelete(record.id) }) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = stringResource(R.string.common_delete),
                            tint = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddWeightDialog(
    onDismiss: () -> Unit,
    onConfirm: (Double, String) -> Unit
) {
    var weightText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.weight_add_title)) },
        text = {
            Column {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = {
                        weightText = it
                        error = false
                    },
                    label = { Text(stringResource(R.string.weight_input_label)) },
                    singleLine = true,
                    isError = error,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(stringResource(R.string.common_note)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                )
                if (error) {
                    Text(
                        text = stringResource(R.string.weight_error),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val value = weightText.trim().toDoubleOrNull()
                if (value == null || value <= 0.0 || value > 200.0) {
                    error = true
                } else {
                    onConfirm(value, note)
                }
            }) { Text(stringResource(R.string.common_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) }
        }
    )
}

@Composable
private fun AddExpenseDialog(
    onDismiss: () -> Unit,
    onConfirm: (Double, Int, String) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var category by remember { mutableIntStateOf(ExpenseRecord.CATEGORY_FOOD) }
    var error by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.expense_add_title)) },
        text = {
            Column {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        error = false
                    },
                    label = { Text(stringResource(R.string.expense_amount_label)) },
                    singleLine = true,
                    isError = error,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = stringResource(R.string.expense_category_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ExpenseRecord.CATEGORIES.take(3).forEach { cat ->
                        SelectChip(
                            text = expenseCategoryText(cat),
                            selected = category == cat,
                            onClick = { category = cat }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ExpenseRecord.CATEGORIES.drop(3).forEach { cat ->
                        SelectChip(
                            text = expenseCategoryText(cat),
                            selected = category == cat,
                            onClick = { category = cat }
                        )
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(stringResource(R.string.common_note)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                )
                if (error) {
                    Text(
                        text = stringResource(R.string.expense_error),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val value = amountText.trim().toDoubleOrNull()
                if (value == null || value <= 0.0) {
                    error = true
                } else {
                    onConfirm(value, category, note)
                }
            }) { Text(stringResource(R.string.common_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) }
        }
    )
}
