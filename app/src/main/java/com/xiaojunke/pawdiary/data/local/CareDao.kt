package com.xiaojunke.pawdiary.data.local

import android.content.ContentValues

/**
 * 今日护理打卡表 care_log 的读写。
 * item_key 固定四个：feed 喂食 / water 换水 / litter 铲屎或遛狗 / brush 梳毛。
 */
class CareDao(private val helper: DbHelper) {

    /** 某只宠物某天的打卡项集合（date 为 YYYY-MM-DD） */
    fun doneKeys(petId: Long, date: String): Set<String> {
        val set = HashSet<String>()
        val c = helper.readableDatabase.query(
            "care_log", arrayOf("item_key"), "pet_id=? AND date=?",
            arrayOf(petId.toString(), date), null, null, null
        )
        c.use {
            while (it.moveToNext()) set.add(it.getString(0))
        }
        return set
    }

    /** 勾选写一条（重复勾选不会重复写，靠 UNIQUE 约束 + CONFLICT_IGNORE）；取消勾选删掉这条 */
    fun setDone(petId: Long, itemKey: String, date: String, done: Boolean) {
        val db = helper.writableDatabase
        if (done) {
            val values = ContentValues().apply {
                put("pet_id", petId)
                put("item_key", itemKey)
                put("date", date)
                put("done_at", System.currentTimeMillis())
            }
            db.insertWithOnConflict("care_log", null, values, android.database.sqlite.SQLiteDatabase.CONFLICT_IGNORE)
        } else {
            db.delete("care_log", "pet_id=? AND item_key=? AND date=?", arrayOf(petId.toString(), itemKey, date))
        }
    }

    /** 删除宠物时顺带清掉它的打卡记录 */
    fun deleteByPet(petId: Long): Int {
        return helper.writableDatabase.delete("care_log", "pet_id=?", arrayOf(petId.toString()))
    }
}
