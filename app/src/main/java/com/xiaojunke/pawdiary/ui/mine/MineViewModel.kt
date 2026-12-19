package com.xiaojunke.pawdiary.ui.mine

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.xiaojunke.pawdiary.PawApplication
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** “我的”页统计：当前账号名下的宠物数与健康记录数（体重 + 开销）。 */
class MineViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as PawApplication).container

    data class MineStats(
        val loading: Boolean = true,
        val petCount: Int = 0,
        val recordCount: Int = 0
    )

    private val _stats = MutableStateFlow(MineStats())
    val stats: StateFlow<MineStats> = _stats

    fun load(username: String) {
        viewModelScope.launch {
            val stats = withContext(Dispatchers.IO) {
                val pets = container.petRepository.listPets(username)
                var records = 0
                for (pet in pets) {
                    records += container.healthRepository.weights(pet.id).size
                    records += container.healthRepository.expenses(pet.id).size
                }
                MineStats(loading = false, petCount = pets.size, recordCount = records)
            }
            _stats.value = stats
        }
    }
}
