package com.xiaojunke.pawdiary.ui.food

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.xiaojunke.pawdiary.PawApplication
import com.xiaojunke.pawdiary.data.model.Food
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** 食物详情 ViewModel：按 id 读一条 */
class FoodDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as PawApplication).container

    data class DetailUiState(
        val loading: Boolean = true,
        val food: Food? = null
    )

    private val _state = MutableStateFlow(DetailUiState())
    val state: StateFlow<DetailUiState> = _state

    fun load(foodId: Long) {
        viewModelScope.launch {
            val food = withContext(Dispatchers.IO) { container.foodRepository.getById(foodId) }
            _state.update { it.copy(loading = false, food = food) }
        }
    }
}
