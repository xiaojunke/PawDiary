package com.xiaojunke.pawdiary.util

import com.xiaojunke.pawdiary.data.model.Food
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** FoodFilter 纯函数测试：分类筛选 + 中英文关键字匹配。 */
class FoodFilterTest {

    private val foods = listOf(
        Food(id = 1, name = "苹果", alias = "Apple", category = "水果", safety = Food.SAFETY_SAFE),
        Food(id = 2, name = "葡萄", alias = "Grape", category = "水果", safety = Food.SAFETY_FORBIDDEN),
        Food(id = 3, name = "洋葱", alias = "Onion", category = "蔬菜", safety = Food.SAFETY_FORBIDDEN),
        Food(id = 4, name = "熟鸡蛋", alias = "Cooked egg", category = "肉蛋", safety = Food.SAFETY_SAFE)
    )

    @Test
    fun matches_byNameOrAliasIgnoringCase() {
        assertTrue(FoodFilter.matches(foods[0], "苹果", null))
        assertTrue(FoodFilter.matches(foods[0], "app", null))
        assertTrue(FoodFilter.matches(foods[0], "APPLE", null))
        assertTrue(FoodFilter.matches(foods[3], "EGG", null))
        assertFalse(FoodFilter.matches(foods[1], "苹果", null))
    }

    @Test
    fun matches_combinesCategoryAndKeyword() {
        assertFalse(FoodFilter.matches(foods[0], "apple", "蔬菜"))
        assertTrue(FoodFilter.matches(foods[0], "apple", "水果"))
        // 空分类/空关键字视为不筛选
        assertTrue(FoodFilter.matches(foods[2], "", null))
        assertTrue(FoodFilter.matches(foods[2], "", ""))
    }

    @Test
    fun filter_returnsExpectedSubset() {
        assertEquals(2, FoodFilter.filter(foods, "", "水果").size)
        assertEquals(1, FoodFilter.filter(foods, "onion", null).size)
        assertEquals(0, FoodFilter.filter(foods, "不存在", null).size)
        assertEquals(4, FoodFilter.filter(foods, "  ", null).size)
        assertEquals(3, FoodFilter.filter(foods, "e", null).size)
    }
}
