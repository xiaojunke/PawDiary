package com.xiaojunke.pawdiary.ui.food

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.xiaojunke.pawdiary.PawApplication
import com.xiaojunke.pawdiary.data.model.Food
import com.xiaojunke.pawdiary.util.FoodFilter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 能不能吃列表 ViewModel：一次性读出全部食物，把关键字与分类过滤放在内存里做，
 * 输入即时过滤，不用每次输入都查库。
 */
class FoodsViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as PawApplication).container

    data class FoodsUiState(
        val loading: Boolean = true,
        val all: List<Food> = emptyList(),
        val keyword: String = "",
        val category: String? = null
    ) {
        val filtered: List<Food> get() = FoodFilter.filter(all, keyword, category)
    }

    private val _state = MutableStateFlow(FoodsUiState())
    val state: StateFlow<FoodsUiState> = _state

    init {
        viewModelScope.launch {
            val all = withContext(Dispatchers.IO) { container.foodRepository.listAll() }
            _state.update { it.copy(all = all, loading = false) }
        }
    }

    fun setKeyword(value: String) = _state.update { it.copy(keyword = value) }

    fun setCategory(value: String?) = _state.update { it.copy(category = value) }
}
