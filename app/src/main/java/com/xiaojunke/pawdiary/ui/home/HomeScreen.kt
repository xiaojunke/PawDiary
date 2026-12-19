package com.xiaojunke.pawdiary.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xiaojunke.pawdiary.R
import com.xiaojunke.pawdiary.data.model.Pet
import com.xiaojunke.pawdiary.data.model.Reminder
import com.xiaojunke.pawdiary.ui.components.EmptyHint
import com.xiaojunke.pawdiary.ui.components.PawCard
import com.xiaojunke.pawdiary.ui.components.PetAvatar
import com.xiaojunke.pawdiary.ui.components.SectionTitle
import com.xiaojunke.pawdiary.ui.components.SelectChip
import com.xiaojunke.pawdiary.ui.components.ageText
import com.xiaojunke.pawdiary.ui.components.dueText
import com.xiaojunke.pawdiary.ui.components.reminderTypeText
import com.xiaojunke.pawdiary.ui.components.speciesText
import com.xiaojunke.pawdiary.util.StatsCalculator

/**
 * 首页：问候语、当前宠物卡片（左右切换 / 点选）、今日护理打卡、最近提醒、快捷入口。
 * 没有宠物时显示引导卡片；卡片与提醒都带跳转回调，由 MainScaffold 统一路由。
 */
@Composable
fun HomeScreen(
    username: String,
    onAddPet: () -> Unit,
    onEditPet: (Long) -> Unit,
    onOpenHealth: (Int) -> Unit,
    onOpenFoods: () -> Unit,
    onOpenRadio: () -> Unit,
    vm: HomeViewModel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()

    // 每次进入/返回首页都重新读库（从宠物编辑页保存返回后能立刻看到变化）
    LaunchedEffect(username) { vm.bind(username) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.home_greeting, username),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = stringResource(R.string.home_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        val pet = state.selectedPet
        if (pet == null) {
            item {
                PawCard {
                    EmptyHint(
                        text = stringResource(R.string.home_no_pet),
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Pets,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                    )
                    Button(onClick = onAddPet, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(stringResource(R.string.home_add_pet), modifier = Modifier.padding(start = 6.dp))
                    }
                }
            }
        } else {
            item {
                PetCard(
                    pets = state.pets,
                    selectedIndex = state.selectedIndex,
                    latestWeight = state.latestWeight,
                    onSelect = { vm.selectPet(it) },
                    onEdit = { onEditPet(pet.id) }
                )
            }
            item {
                CareCard(
                    care = state.care,
                    onToggle = { key, done -> vm.toggleCare(key, done) }
                )
            }
            item {
                RemindersCard(
                    reminders = state.reminders,
                    onClick = { onOpenHealth(0) }
                )
            }
            item {
                QuickActions(
                    onOpenHealth = onOpenHealth,
                    onOpenFoods = onOpenFoods,
                    onOpenRadio = onOpenRadio
                )
            }
        }
    }
}

@Composable
private fun PetCard(
    pets: List<Pet>,
    selectedIndex: Int,
    latestWeight: Double?,
    onSelect: (Int) -> Unit,
    onEdit: () -> Unit
) {
    val pet = pets[selectedIndex]
    PawCard(modifier = Modifier.clickable(onClick = onEdit)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PetAvatar(path = pet.avatar, size = 64.dp)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = pet.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = stringResource(R.string.pet_edit_title),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                val breedText = if (pet.breed.isBlank()) speciesText(pet.species) else "${speciesText(pet.species)} · ${pet.breed}"
                Text(
                    text = breedText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val age = ageText(pet.birthday)
                if (age != null) {
                    Text(
                        text = age,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (pets.size > 1) {
                IconButton(onClick = { onSelect((selectedIndex - 1 + pets.size) % pets.size) }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.home_prev_pet)
                    )
                }
                IconButton(onClick = { onSelect((selectedIndex + 1) % pets.size) }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.home_next_pet)
                    )
                }
            }
        }
        if (latestWeight != null) {
            Text(
                text = stringResource(R.string.home_latest_weight, StatsCalculator.formatWeight(latestWeight)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
        if (pets.size > 1) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 10.dp)
            ) {
                items(pets.size) { index ->
                    SelectChip(
                        text = pets[index].name,
                        selected = index == selectedIndex,
                        onClick = { onSelect(index) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CareCard(
    care: List<HomeViewModel.CareItemUi>,
    onToggle: (String, Boolean) -> Unit
) {
    PawCard {
        SectionTitle(text = stringResource(R.string.home_care_title))
        care.forEach { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle(item.key, !item.done) }
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(checked = item.done, onCheckedChange = { onToggle(item.key, it) })
                Text(
                    text = stringResource(item.labelRes),
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (item.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )
            }
        }
        val doneCount = care.count { it.done }
        Text(
            text = stringResource(R.string.home_care_progress, doneCount, care.size),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
private fun RemindersCard(
    reminders: List<Reminder>,
    onClick: () -> Unit
) {
    PawCard(modifier = Modifier.clickable(onClick = onClick)) {
        SectionTitle(text = stringResource(R.string.home_reminders_title))
        if (reminders.isEmpty()) {
            Text(
                text = stringResource(R.string.home_no_reminders),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            reminders.forEach { reminder ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Notifications,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 10.dp)
                    ) {
                        Text(
                            text = reminder.title,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${reminderTypeText(reminder.type)} · ${dueText(reminder.dueAt)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = dueColor(reminder.dueAt)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun dueColor(dueAt: Long): Color {
    val days = com.xiaojunke.pawdiary.util.DateUtils.dueDays(dueAt)
    return if (days < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
}

@Composable
private fun QuickActions(
    onOpenHealth: (Int) -> Unit,
    onOpenFoods: () -> Unit,
    onOpenRadio: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickAction(
                icon = Icons.Filled.MonitorWeight,
                label = stringResource(R.string.home_quick_weight),
                onClick = { onOpenHealth(1) },
                modifier = Modifier.weight(1f)
            )
            QuickAction(
                icon = Icons.Filled.Savings,
                label = stringResource(R.string.home_quick_expense),
                onClick = { onOpenHealth(2) },
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickAction(
                icon = Icons.Filled.Restaurant,
                label = stringResource(R.string.home_quick_food),
                onClick = onOpenFoods,
                modifier = Modifier.weight(1f)
            )
            QuickAction(
                icon = Icons.Filled.MusicNote,
                label = stringResource(R.string.home_quick_radio),
                onClick = onOpenRadio,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun QuickAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 1.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(34.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.height(0.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = 6.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
