package com.xiaojunke.pawdiary.util

import com.xiaojunke.pawdiary.data.model.Food

/**
 * 能不能吃列表的筛选规则（纯函数，可单元测试）。
 * - 分类：null 或空串表示“全部”，否则按 food.category 精确匹配；
 * - 关键字：对 name 与 alias 做不区分大小写的包含匹配，空关键字不筛选。
 */
object FoodFilter {

    fun matches(food: Food, keyword: String, category: String?): Boolean {
        if (!category.isNullOrEmpty() && food.category != category) return false
        val q = keyword.trim()
        if (q.isEmpty()) return true
        return food.name.contains(q, ignoreCase = true) ||
            food.alias.contains(q, ignoreCase = true)
    }

    fun filter(foods: List<Food>, keyword: String, category: String?): List<Food> =
        foods.filter { matches(it, keyword, category) }
}
