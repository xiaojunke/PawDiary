package com.xiaojunke.pawdiary.data.repo

import com.xiaojunke.pawdiary.data.local.FoodDao
import com.xiaojunke.pawdiary.data.local.FoodSeeder
import com.xiaojunke.pawdiary.data.model.Food

/** 能不能吃百科：首次访问时确保种子数据已导入，之后只读查询。 */
class FoodRepository(
    private val foodDao: FoodDao,
    private val seeder: FoodSeeder
) {

    fun ensureSeeded() {
        seeder.ensureSeeded()
    }

    fun listAll(): List<Food> {
        seeder.ensureSeeded()
        return foodDao.listAll()
    }

    fun getById(id: Long): Food? {
        seeder.ensureSeeded()
        return foodDao.getById(id)
    }
}
