package com.xiaojunke.pawdiary.data.local

import android.content.ContentValues
import android.database.Cursor
import com.xiaojunke.pawdiary.data.model.Food

/** 能不能吃只读表 food 的读写（写入只发生在首次启动的 FoodSeeder）。 */
class FoodDao(private val helper: DbHelper) {

    fun count(): Int {
        val c = helper.readableDatabase.rawQuery("SELECT COUNT(*) FROM food", null)
        c.use {
            return if (it.moveToFirst()) it.getInt(0) else 0
        }
    }

    fun listAll(): List<Food> {
        val list = ArrayList<Food>()
        val c = helper.readableDatabase.query("food", null, null, null, null, null, "id ASC")
        c.use {
            while (it.moveToNext()) list.add(readFood(it))
        }
        return list
    }

    fun getById(id: Long): Food? {
        val c = helper.readableDatabase.query("food", null, "id=?", arrayOf(id.toString()), null, null, null)
        c.use {
            if (!it.moveToFirst()) return null
            return readFood(it)
        }
    }

    /** 批量写入种子数据，返回写入条数 */
    fun insertAll(foods: List<Food>): Int {
        val db = helper.writableDatabase
        var count = 0
        db.beginTransaction()
        try {
            for (food in foods) {
                val values = ContentValues().apply {
                    put("name", food.name)
                    put("alias", food.alias)
                    put("category", food.category)
                    put("safety", food.safety)
                    put("summary", food.summary)
                    put("detail", food.detail)
                }
                if (db.insert("food", null, values) != -1L) count++
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        return count
    }

    private fun readFood(c: Cursor): Food {
        return Food(
            id = c.getLong(c.getColumnIndexOrThrow("id")),
            name = c.getString(c.getColumnIndexOrThrow("name")),
            alias = c.getString(c.getColumnIndexOrThrow("alias")),
            category = c.getString(c.getColumnIndexOrThrow("category")),
            safety = c.getInt(c.getColumnIndexOrThrow("safety")),
            summary = c.getString(c.getColumnIndexOrThrow("summary")),
            detail = c.getString(c.getColumnIndexOrThrow("detail"))
        )
    }
}
