package com.xiaojunke.pawdiary.ui.health

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xiaojunke.pawdiary.R
import com.xiaojunke.pawdiary.data.model.Reminder

/**
 * 提醒编辑页：
 * 类型（疫苗 / 驱虫 / 其他）、标题、到期日期 + 时间、重复周期（一次 / 7 / 30 / 90 / 365 天）、
 * 备注、启用开关。保存时写库并排闹钟；编辑已有提醒可删除。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderEditScreen(
    reminderId: Long,
    onBack: () -> Unit,
    vm: ReminderEditViewModel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(reminderId) { vm.load(reminderId) }
    LaunchedEffect(state.saved, state.deleted) {
        if (state.saved || state.deleted) onBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (state.isEdit) R.string.remind_edit_title else R.string.remind_add_title
                        )
                    )
                },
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
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            if (state.petName.isNotBlank()) {
                Text(
                    text = stringResource(R.string.remind_belong_pet, state.petName),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            FormLabel(stringResource(R.string.remind_type_label))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                com.xiaojunke.pawdiary.ui.components.SelectChip(
                    text = stringResource(R.string.remind_type_vaccine),
                    selected = state.type == Reminder.TYPE_VACCINE,
                    onClick = { vm.setType(Reminder.TYPE_VACCINE) }
                )
                com.xiaojunke.pawdiary.ui.components.SelectChip(
                    text = stringResource(R.string.remind_type_deworm),
                    selected = state.type == Reminder.TYPE_DEWORM,
                    onClick = { vm.setType(Reminder.TYPE_DEWORM) }
                )
                com.xiaojunke.pawdiary.ui.components.SelectChip(
                    text = stringResource(R.string.remind_type_other),
                    selected = state.type == Reminder.TYPE_OTHER,
                    onClick = { vm.setType(Reminder.TYPE_OTHER) }
                )
            }

            OutlinedTextField(
                value = state.title,
                onValueChange = { vm.setTitle(it) },
                label = { Text(stringResource(R.string.remind_title_label)) },
                singleLine = true,
                isError = state.error == ReminderEditViewModel.FormError.TITLE_EMPTY,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            )
            if (state.error == ReminderEditViewModel.FormError.TITLE_EMPTY) {
                FormErrorText(stringResource(R.string.remind_error_title))
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                OutlinedTextField(
                    value = state.dateText,
                    onValueChange = { vm.setDate(it) },
                    label = { Text(stringResource(R.string.remind_date_label)) },
                    placeholder = { Text("2026-12-31") },
                    singleLine = true,
                    isError = state.error == ReminderEditViewModel.FormError.DATE_INVALID,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = state.timeText,
                    onValueChange = { vm.setTime(it) },
                    label = { Text(stringResource(R.string.remind_time_label)) },
                    placeholder = { Text("09:00") },
                    singleLine = true,
                    isError = state.error == ReminderEditViewModel.FormError.TIME_INVALID,
                    modifier = Modifier.weight(1f)
                )
            }
            if (state.error == ReminderEditViewModel.FormError.DATE_INVALID) {
                FormErrorText(stringResource(R.string.remind_error_date))
            } else if (state.error == ReminderEditViewModel.FormError.TIME_INVALID) {
                FormErrorText(stringResource(R.string.remind_error_time))
            }

            FormLabel(stringResource(R.string.remind_repeat_label))
            val repeats = listOf(
                0 to R.string.remind_repeat_once,
                7 to R.string.remind_repeat_7,
                30 to R.string.remind_repeat_30,
                90 to R.string.remind_repeat_90,
                365 to R.string.remind_repeat_365
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeats.take(3).forEach { (days, labelRes) ->
                    com.xiaojunke.pawdiary.ui.components.SelectChip(
                        text = stringResource(labelRes),
                        selected = state.repeatDays == days,
                        onClick = { vm.setRepeatDays(days) }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeats.drop(3).forEach { (days, labelRes) ->
                    com.xiaojunke.pawdiary.ui.components.SelectChip(
                        text = stringResource(labelRes),
                        selected = state.repeatDays == days,
                        onClick = { vm.setRepeatDays(days) }
                    )
                }
            }

            OutlinedTextField(
                value = state.note,
                onValueChange = { vm.setNote(it) },
                label = { Text(stringResource(R.string.remind_note_label)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            ) {
                Text(
                    text = stringResource(R.string.remind_enabled_label),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Switch(checked = state.enabled, onCheckedChange = { vm.setEnabled(it) })
            }
            Text(
                text = stringResource(R.string.remind_repeat_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )

            Button(
                onClick = { vm.save() },
                enabled = !state.saving,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp)
            ) {
                Text(stringResource(R.string.common_save))
            }

            if (state.isEdit) {
                TextButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.remind_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.remind_delete_confirm_title)) },
            text = { Text(stringResource(R.string.remind_delete_confirm_text)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    vm.delete()
                }) {
                    Text(stringResource(R.string.common_confirm), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        )
    }
}

@Composable
private fun FormLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 14.dp, bottom = 4.dp)
    )
}

@Composable
private fun FormErrorText(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.padding(top = 4.dp)
    )
}
