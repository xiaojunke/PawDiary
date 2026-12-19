package com.xiaojunke.pawdiary.ui.health

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.xiaojunke.pawdiary.PawApplication
import com.xiaojunke.pawdiary.data.model.ExpenseRecord
import com.xiaojunke.pawdiary.data.model.Pet
import com.xiaojunke.pawdiary.data.model.Reminder
import com.xiaojunke.pawdiary.data.model.WeightRecord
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
 * 健康页 ViewModel：提醒 / 体重 / 开销三个子页签共用当前选中的宠物。
 * 所有写操作（完成提醒、记体重、记开销、删除）完成后都会重新读一次当前宠物的数据。
 */
class HealthViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as PawApplication).container

    data class HealthUiState(
        val loading: Boolean = true,
        val pets: List<Pet> = emptyList(),
        val selectedPetIndex: Int = 0,
        val reminders: List<Reminder> = emptyList(),
        val weights: List<WeightRecord> = emptyList(),
        val expenses: List<ExpenseRecord> = emptyList()
    ) {
        val selectedPet: Pet? get() = pets.getOrNull(selectedPetIndex)
    }

    private val _state = MutableStateFlow(HealthUiState())
    val state: StateFlow<HealthUiState> = _state

    private var username: String = ""

    fun bind() {
        viewModelScope.launch {
            val user = container.session.session.filterNotNull().first().username
            username = user
            val pets = withContext(Dispatchers.IO) { container.petRepository.listPets(username) }
            val index = _state.value.selectedPetIndex.coerceIn(0, maxOf(0, pets.lastIndex))
            _state.update { it.copy(pets = pets, selectedPetIndex = index, loading = false) }
            loadSelectedDetails()
        }
    }

    fun refresh() {
        viewModelScope.launch {
            val pets = withContext(Dispatchers.IO) { container.petRepository.listPets(username) }
            val index = _state.value.selectedPetIndex.coerceIn(0, maxOf(0, pets.lastIndex))
            _state.update { it.copy(pets = pets, selectedPetIndex = index) }
            loadSelectedDetails()
        }
    }

    fun selectPet(index: Int) {
        if (index !in _state.value.pets.indices) return
        _state.update { it.copy(selectedPetIndex = index) }
        loadSelectedDetails()
    }

    private fun loadSelectedDetails() {
        val pet = _state.value.selectedPet
        if (pet == null) {
            _state.update { it.copy(reminders = emptyList(), weights = emptyList(), expenses = emptyList()) }
            return
        }
        viewModelScope.launch {
            val data = withContext(Dispatchers.IO) {
                val reminders = container.reminderRepository.listByPet(pet.id)
                val weights = container.healthRepository.weights(pet.id)
                val expenses = container.healthRepository.expenses(pet.id)
                Triple(reminders, weights, expenses)
            }
            val current = _state.value.selectedPet
            if (current == null || current.id != pet.id) return@launch
            _state.update {
                it.copy(
                    reminders = data.first.sortedWith(compareBy<Reminder> { !it.enabled }.thenBy { it.dueAt }),
                    weights = data.second,
                    expenses = data.third
                )
            }
        }
    }

    // ------------------------------------------------------------------
    // 提醒
    // ------------------------------------------------------------------

    fun markReminderDone(id: Long) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val updated = container.reminderRepository.markDone(id)
                // 完成后的闹钟同步：重复提醒挂到下一次到期，一次性提醒取消
                if (updated != null) {
                    if (updated.enabled) {
                        ReminderScheduler.schedule(getApplication(), updated)
                    } else {
                        ReminderScheduler.cancel(getApplication(), id)
                    }
                }
            }
            loadSelectedDetails()
        }
    }

    // ------------------------------------------------------------------
    // 体重 / 开销
    // ------------------------------------------------------------------

    fun addWeight(weight: Double, note: String) {
        val pet = _state.value.selectedPet ?: return
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                container.healthRepository.addWeight(
                    WeightRecord(
                        petId = pet.id,
                        weight = weight,
                        recordedAt = System.currentTimeMillis(),
                        note = note.trim()
                    )
                )
            }
            loadSelectedDetails()
        }
    }

    fun deleteWeight(id: Long) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { container.healthRepository.deleteWeight(id) }
            loadSelectedDetails()
        }
    }

    fun addExpense(amount: Double, category: Int, note: String) {
        val pet = _state.value.selectedPet ?: return
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                container.healthRepository.addExpense(
                    ExpenseRecord(
                        petId = pet.id,
                        category = category,
                        amount = amount,
                        note = note.trim(),
                        spentAt = System.currentTimeMillis()
                    )
                )
            }
            loadSelectedDetails()
        }
    }

    fun deleteExpense(id: Long) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { container.healthRepository.deleteExpense(id) }
            loadSelectedDetails()
        }
    }
}
