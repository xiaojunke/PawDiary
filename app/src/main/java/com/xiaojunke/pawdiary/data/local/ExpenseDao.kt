package com.xiaojunke.pawdiary.data.local

import android.content.ContentValues
import android.database.Cursor
import com.xiaojunke.pawdiary.data.model.ExpenseRecord

/** 开销记录表 expense（v2 新增）的读写。 */
class ExpenseDao(private val helper: DbHelper) {

    /** 按花费时间倒序返回，列表最新一笔在最上面 */
    fun listByPet(petId: Long): List<ExpenseRecord> {
        val list = ArrayList<ExpenseRecord>()
        val c = helper.readableDatabase.query(
            "expense", null, "pet_id=?", arrayOf(petId.toString()), null, null, "spent_at DESC"
        )
        c.use {
            while (it.moveToNext()) list.add(readExpense(it))
        }
        return list
    }

    fun insert(record: ExpenseRecord): Long {
        val values = ContentValues().apply {
            put("pet_id", record.petId)
            put("category", record.category)
            put("amount", record.amount)
            put("note", record.note)
            put("spent_at", record.spentAt)
        }
        return helper.writableDatabase.insert("expense", null, values)
    }

    fun delete(id: Long): Int {
        return helper.writableDatabase.delete("expense", "id=?", arrayOf(id.toString()))
    }

    fun deleteByPet(petId: Long): Int {
        return helper.writableDatabase.delete("expense", "pet_id=?", arrayOf(petId.toString()))
    }

    private fun readExpense(c: Cursor): ExpenseRecord {
        return ExpenseRecord(
            id = c.getLong(c.getColumnIndexOrThrow("id")),
            petId = c.getLong(c.getColumnIndexOrThrow("pet_id")),
            category = c.getInt(c.getColumnIndexOrThrow("category")),
            amount = c.getDouble(c.getColumnIndexOrThrow("amount")),
            note = c.getString(c.getColumnIndexOrThrow("note")),
            spentAt = c.getLong(c.getColumnIndexOrThrow("spent_at"))
        )
    }
}
