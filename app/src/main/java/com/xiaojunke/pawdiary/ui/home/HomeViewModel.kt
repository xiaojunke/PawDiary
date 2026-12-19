package com.xiaojunke.pawdiary.ui.home

import android.app.Application
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.xiaojunke.pawdiary.PawApplication
import com.xiaojunke.pawdiary.R
import com.xiaojunke.pawdiary.data.model.Pet
import com.xiaojunke.pawdiary.data.model.Reminder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 首页 ViewModel：当前账号的宠物列表、选中的宠物、今日护理、最近提醒与最新体重。
 * 所有数据库读取都放 Dispatchers.IO，写完再回主线程更新 StateFlow。
 */
class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as PawApplication).container

    data class CareItemUi(
        val key: String,
        @param:StringRes val labelRes: Int,
        val done: Boolean
    )

    data class HomeUiState(
        val loading: Boolean = true,
        val pets: List<Pet> = emptyList(),
        val selectedIndex: Int = 0,
        val care: List<CareItemUi> = emptyList(),
        val reminders: List<Reminder> = emptyList(),
        val latestWeight: Double? = null
    ) {
        val selectedPet: Pet? get() = pets.getOrNull(selectedIndex)
    }

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state

    private var username: String = ""

    fun bind(user: String) {
        username = user
        refresh()
    }

    fun refresh() {
        if (username.isEmpty()) return
        viewModelScope.launch {
            val pets = withContext(Dispatchers.IO) { container.petRepository.listPets(username) }
            val index = _state.value.selectedIndex.coerceIn(0, maxOf(0, pets.lastIndex))
            _state.update { it.copy(pets = pets, selectedIndex = index, loading = false) }
            loadSelectedDetails()
        }
    }

    fun selectPet(index: Int) {
        if (index !in _state.value.pets.indices) return
        _state.update { it.copy(selectedIndex = index) }
        loadSelectedDetails()
    }

    /** 勾选后先改界面再落库，点按立即有反馈 */
    fun toggleCare(key: String, done: Boolean) {
        val pet = _state.value.selectedPet ?: return
        _state.update { st ->
            st.copy(care = st.care.map { if (it.key == key) it.copy(done = done) else it })
        }
        viewModelScope.launch(Dispatchers.IO) {
            container.petRepository.setCareDone(pet.id, key, done)
        }
    }

    private fun loadSelectedDetails() {
        val pet = _state.value.selectedPet
        if (pet == null) {
            _state.update { it.copy(care = emptyList(), reminders = emptyList(), latestWeight = null) }
            return
        }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                val done = container.petRepository.todayDoneKeys(pet.id)
                val reminders = container.reminderRepository.listByPet(pet.id).filter { it.enabled }.take(3)
                val weight = container.healthRepository.latestWeight(pet.id)?.weight
                Triple(done, reminders, weight)
            }
            // 快速切换宠物时旧请求可能晚到：确认当前仍是这只宠物再写入
            val current = _state.value.selectedPet
            if (current == null || current.id != pet.id) return@launch
            _state.update {
                it.copy(
                    care = CARE_KEYS.map { (key, labelRes) ->
                        CareItemUi(key, labelRes, result.first.contains(key))
                    },
                    reminders = result.second,
                    latestWeight = result.third
                )
            }
        }
    }

    companion object {
        /** 今日护理固定四项：key 与 care_log.item_key 对应，顺序就是界面显示顺序 */
        val CARE_KEYS: List<Pair<String, Int>> = listOf(
            "feed" to R.string.home_care_feed,
            "water" to R.string.home_care_water,
            "litter" to R.string.home_care_litter,
            "brush" to R.string.home_care_brush
        )
    }
}
