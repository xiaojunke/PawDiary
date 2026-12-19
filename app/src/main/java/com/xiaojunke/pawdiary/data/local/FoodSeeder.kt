package com.xiaojunke.pawdiary.data.local

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.xiaojunke.pawdiary.data.model.Food

/**
 * 食物百科种子数据：只读，首次启动从 assets/foods.json 导入。
 * 打上 @Synchronized，避免首次进入首页和工具页同时触发重复导入。
 */
class FoodSeeder(private val context: Context, private val foodDao: FoodDao) {

    @Synchronized
    fun ensureSeeded(): Int {
        if (foodDao.count() > 0) return 0
        val json = context.assets.open(ASSET_NAME).bufferedReader().use { it.readText() }
        val type = object : TypeToken<List<Food>>() {}.type
        val foods: List<Food> = Gson().fromJson(json, type) ?: emptyList()
        return foodDao.insertAll(foods)
    }

    companion object {
        private const val ASSET_NAME = "foods.json"
    }
}
