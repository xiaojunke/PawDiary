package com.xiaojunke.pawdiary.data.local

import android.content.ContentValues
import android.database.Cursor
import com.xiaojunke.pawdiary.data.model.Pet

/** 宠物档案表 pet 的读写。所有查询都带 username，保证切换账号后看不到别人的宠物。 */
class PetDao(private val helper: DbHelper) {

    fun listByUser(username: String): List<Pet> {
        val list = ArrayList<Pet>()
        val c = helper.readableDatabase.query(
            "pet", null, "username=?", arrayOf(username), null, null, "created_at ASC, id ASC"
        )
        c.use {
            while (it.moveToNext()) list.add(readPet(it))
        }
        return list
    }

    fun getById(id: Long): Pet? {
        val c = helper.readableDatabase.query("pet", null, "id=?", arrayOf(id.toString()), null, null, null)
        c.use {
            if (!it.moveToFirst()) return null
            return readPet(it)
        }
    }

    fun insert(pet: Pet): Long {
        return helper.writableDatabase.insert("pet", null, toValues(pet, withCreateTime = true))
    }

    fun update(pet: Pet): Int {
        return helper.writableDatabase.update(
            "pet", toValues(pet, withCreateTime = false), "id=?", arrayOf(pet.id.toString())
        )
    }

    fun delete(id: Long): Int {
        return helper.writableDatabase.delete("pet", "id=?", arrayOf(id.toString()))
    }

    fun countByUser(username: String): Int {
        val c = helper.readableDatabase.rawQuery("SELECT COUNT(*) FROM pet WHERE username=?", arrayOf(username))
        c.use {
            return if (it.moveToFirst()) it.getInt(0) else 0
        }
    }

    private fun toValues(pet: Pet, withCreateTime: Boolean): ContentValues {
        return ContentValues().apply {
            put("username", pet.username)
            put("name", pet.name)
            put("species", pet.species)
            put("breed", pet.breed)
            put("gender", pet.gender)
            put("birthday", pet.birthday)
            put("avatar", pet.avatar)
            if (withCreateTime) put("created_at", pet.createdAt)
        }
    }

    private fun readPet(c: Cursor): Pet {
        return Pet(
            id = c.getLong(c.getColumnIndexOrThrow("id")),
            username = c.getString(c.getColumnIndexOrThrow("username")),
            name = c.getString(c.getColumnIndexOrThrow("name")),
            species = c.getInt(c.getColumnIndexOrThrow("species")),
            breed = c.getString(c.getColumnIndexOrThrow("breed")),
            gender = c.getInt(c.getColumnIndexOrThrow("gender")),
            birthday = c.getString(c.getColumnIndexOrThrow("birthday")),
            avatar = c.getString(c.getColumnIndexOrThrow("avatar")),
            createdAt = c.getLong(c.getColumnIndexOrThrow("created_at"))
        )
    }
}
