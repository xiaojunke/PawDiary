package com.xiaojunke.pawdiary.data.local

import android.content.ContentValues
import android.database.Cursor
import com.xiaojunke.pawdiary.data.model.WeightRecord

/** 体重记录表 weight_record 的读写。 */
class WeightDao(private val helper: DbHelper) {

    /** 按记录时间升序返回，折线图直接按这个顺序画点 */
    fun listByPet(petId: Long): List<WeightRecord> {
        val list = ArrayList<WeightRecord>()
        val c = helper.readableDatabase.query(
            "weight_record", null, "pet_id=?", arrayOf(petId.toString()), null, null, "recorded_at ASC"
        )
        c.use {
            while (it.moveToNext()) list.add(readWeight(it))
        }
        return list
    }

    fun latest(petId: Long): WeightRecord? {
        val c = helper.readableDatabase.query(
            "weight_record", null, "pet_id=?", arrayOf(petId.toString()), null, null, "recorded_at DESC", "1"
        )
        c.use {
            if (!it.moveToFirst()) return null
            return readWeight(it)
        }
    }

    fun insert(record: WeightRecord): Long {
        val values = ContentValues().apply {
            put("pet_id", record.petId)
            put("weight", record.weight)
            put("recorded_at", record.recordedAt)
            put("note", record.note)
        }
        return helper.writableDatabase.insert("weight_record", null, values)
    }

    fun delete(id: Long): Int {
        return helper.writableDatabase.delete("weight_record", "id=?", arrayOf(id.toString()))
    }

    fun deleteByPet(petId: Long): Int {
        return helper.writableDatabase.delete("weight_record", "pet_id=?", arrayOf(petId.toString()))
    }

    private fun readWeight(c: Cursor): WeightRecord {
        return WeightRecord(
            id = c.getLong(c.getColumnIndexOrThrow("id")),
            petId = c.getLong(c.getColumnIndexOrThrow("pet_id")),
            weight = c.getDouble(c.getColumnIndexOrThrow("weight")),
            recordedAt = c.getLong(c.getColumnIndexOrThrow("recorded_at")),
            note = c.getString(c.getColumnIndexOrThrow("note"))
        )
    }
}
