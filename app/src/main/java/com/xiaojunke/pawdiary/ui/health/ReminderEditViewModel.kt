package com.xiaojunke.pawdiary.ui.health

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.xiaojunke.pawdiary.PawApplication
import com.xiaojunke.pawdiary.data.model.Reminder
import com.xiaojunke.pawdiary.util.DateUtils
import com.xiaojunke.pawdiary.util.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 提醒编辑 ViewModel：新增 / 编辑共用。
 * 保存时把日期与时间拼成到期时间戳，写库后立刻用 ReminderScheduler 排闹钟；
 * 删除时取消对应闹钟。
 */
class ReminderEditViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as PawApplication).container

    data class ReminderFormState(
        val loading: Boolean = true,
        val reminderId: Long = 0L,
        val petId: Long = 0L,
        val petName: String = "",
        val type: Int = Reminder.TYPE_VACCINE,
        val title: String = "",
        val dateText: String = "",
        val timeText: String = "09:00",
        val repeatDays: Int = 0,
        val note: String = "",
        val enabled: Boolean = true,
        val error: FormError? = null,
        val saving: Boolean = false,
        val saved: Boolean = false,
        val deleted: Boolean = false
    ) {
        val isEdit: Boolean get() = reminderId != 0L
    }

    enum class FormError { TITLE_EMPTY, DATE_INVALID, TIME_INVALID }

    private val _state = MutableStateFlow(ReminderFormState())
    val state: StateFlow<ReminderFormState> = _state

    private var createdAt: Long = 0L
    private var lastDoneAt: Long? = null

    fun load(reminderId: Long) {
        viewModelScope.launch {
            if (reminderId == 0L) {
                val username = container.session.session.filterNotNull().first().username
                val pet = withContext(Dispatchers.IO) { container.petRepository.listPets(username).firstOrNull() }
                _state.value = ReminderFormState(
                    loading = false,
                    petId = pet?.id ?: 0L,
                    petName = pet?.name ?: "",
                    dateText = DateUtils.today()
                )
            } else {
                val reminder = withContext(Dispatchers.IO) { container.reminderRepository.getById(reminderId) }
                if (reminder == null) {
                    _state.value = ReminderFormState(loading = false)
                } else {
                    val pet = withContext(Dispatchers.IO) { container.petRepository.getPet(reminder.petId) }
                    createdAt = reminder.createdAt
                    lastDoneAt = reminder.lastDoneAt
                    _state.value = ReminderFormState(
                        loading = false,
                        reminderId = reminder.id,
                        petId = reminder.petId,
                        petName = pet?.name ?: "",
                        type = reminder.type,
                        title = reminder.title,
                        dateText = DateUtils.formatDate(reminder.dueAt),
                        timeText = DateUtils.formatTime(reminder.dueAt),
                        repeatDays = reminder.repeatDays,
                        note = reminder.note,
                        enabled = reminder.enabled
                    )
                }
            }
        }
    }

    fun setType(value: Int) = _state.update { it.copy(type = value) }

    fun setTitle(value: String) = _state.update { it.copy(title = value, error = null) }

    fun setDate(value: String) = _state.update { it.copy(dateText = value, error = null) }

    fun setTime(value: String) = _state.update { it.copy(timeText = value, error = null) }

    fun setRepeatDays(value: Int) = _state.update { it.copy(repeatDays = value) }

    fun setNote(value: String) = _state.update { it.copy(note = value) }

    fun setEnabled(value: Boolean) = _state.update { it.copy(enabled = value) }

    fun save() {
        val current = _state.value
        if (current.saving) return
        val title = current.title.trim()
        if (title.isEmpty()) {
            _state.update { it.copy(error = FormError.TITLE_EMPTY) }
            return
        }
        val date = current.dateText.trim()
        // 先校验日期部分，再校验时间部分，错误提示分开给
        if (DateUtils.parseDateTime(date, "00:00") == null) {
            _state.update { it.copy(error = FormError.DATE_INVALID) }
            return
        }
        val dueAt = DateUtils.parseDateTime(date, current.timeText.trim())
        if (dueAt == null) {
            _state.update { it.copy(error = FormError.TIME_INVALID) }
            return
        }
        if (current.petId == 0L) return

        _state.update { it.copy(saving = true, error = null) }
        viewModelScope.launch {
            val saved = withContext(Dispatchers.IO) {
                val reminder = Reminder(
                    id = current.reminderId,
                    petId = current.petId,
                    type = current.type,
                    title = title,
                    dueAt = dueAt,
                    repeatDays = current.repeatDays,
                    enabled = current.enabled,
                    note = current.note.trim(),
                    lastDoneAt = lastDoneAt,
                    createdAt = createdAt
                )
                val id = container.reminderRepository.save(reminder)
                val withId = reminder.copy(id = if (id > 0) id else reminder.id)
                if (withId.enabled) ReminderScheduler.schedule(getApplication(), withId)
                else ReminderScheduler.cancel(getApplication(), withId.id)
                withId
            }
            if (saved.id > 0) {
                _state.update { it.copy(saving = false, saved = true) }
            }
        }
    }

    fun delete() {
        val id = _state.value.reminderId
        if (id == 0L) return
        viewModelScope.launch {
            withContext(Dispatchers.IO) { container.reminderRepository.delete(id) }
            ReminderScheduler.cancel(getApplication(), id)
            _state.update { it.copy(deleted = true) }
        }
    }
}
