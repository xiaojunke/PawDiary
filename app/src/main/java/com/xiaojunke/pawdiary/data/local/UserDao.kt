package com.xiaojunke.pawdiary.data.local

import android.content.ContentValues
import com.xiaojunke.pawdiary.data.model.User

/** 本地账号表 user 的读写。注册只写本地；登录成功（网络或本地）也会把账号补进这张表。 */
class UserDao(private val helper: DbHelper) {

    fun findByUsername(username: String): User? {
        val c = helper.readableDatabase.query(
            "user", null, "username=?", arrayOf(username), null, null, null
        )
        c.use {
            if (!it.moveToFirst()) return null
            return User(
                id = it.getLong(it.getColumnIndexOrThrow("id")),
                username = it.getString(it.getColumnIndexOrThrow("username")),
                password = it.getString(it.getColumnIndexOrThrow("password")),
                createTime = it.getLong(it.getColumnIndexOrThrow("create_time"))
            )
        }
    }

    fun findByUsernameAndPassword(username: String, password: String): User? {
        val c = helper.readableDatabase.query(
            "user", null, "username=? AND password=?", arrayOf(username, password), null, null, null
        )
        c.use {
            if (!it.moveToFirst()) return null
            return User(
                id = it.getLong(it.getColumnIndexOrThrow("id")),
                username = it.getString(it.getColumnIndexOrThrow("username")),
                password = it.getString(it.getColumnIndexOrThrow("password")),
                createTime = it.getLong(it.getColumnIndexOrThrow("create_time"))
            )
        }
    }

    /** 返回新行 id；用户名重复时返回 -1 */
    fun insert(username: String, password: String, createTime: Long = System.currentTimeMillis()): Long {
        val values = ContentValues().apply {
            put("username", username)
            put("password", password)
            put("create_time", createTime)
        }
        return helper.writableDatabase.insert("user", null, values)
    }

    /** 网络登录成功后把账号补进本地表：已存在就更新密码，不存在就新增 */
    fun upsert(username: String, password: String) {
        val existing = findByUsername(username)
        if (existing == null) {
            insert(username, password)
        } else {
            val values = ContentValues().apply { put("password", password) }
            helper.writableDatabase.update("user", values, "username=?", arrayOf(username))
        }
    }
}
