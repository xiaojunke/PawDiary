package com.xiaojunke.pawdiary.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * 数据库：pawdiary.db（版本 1）。
 *
 * P0 阶段就把 6 张表与索引定好并冻结：之后只加字段不改名；
 * 真要改表结构，同时改 onCreate 与 onUpgrade，并提升版本号。
 * 各表对应的 DAO 由模块负责人在 P1 实现，这里只管建表。
 */
class DbHelper(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        // 本地账号（注册写入，断网回退校验用）
        db.execSQL(
            """
            CREATE TABLE user (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL UNIQUE,
                password TEXT NOT NULL,
                create_time INTEGER NOT NULL
            )
            """.trimIndent()
        )

        // 宠物档案：species 1 猫 / 2 狗 / 3 其他；gender 0 未知 / 1 公 / 2 母
        db.execSQL(
            """
            CREATE TABLE pet (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL,
                name TEXT NOT NULL,
                species INTEGER NOT NULL DEFAULT 1,
                breed TEXT NOT NULL DEFAULT '',
                gender INTEGER NOT NULL DEFAULT 0,
                birthday TEXT NOT NULL DEFAULT '',
                avatar TEXT NOT NULL DEFAULT '',
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_pet_user ON pet(username)")

        // 今日护理打卡：item_key 取 feed / water / litter / brush，date 为 YYYY-MM-DD
        db.execSQL(
            """
            CREATE TABLE care_log (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                pet_id INTEGER NOT NULL,
                item_key TEXT NOT NULL,
                date TEXT NOT NULL,
                done_at INTEGER NOT NULL,
                UNIQUE (pet_id, item_key, date)
            )
            """.trimIndent()
        )

        // 健康提醒：type 1 疫苗 / 2 驱虫 / 3 其他；repeat_days = 0 表示一次
        db.execSQL(
            """
            CREATE TABLE reminder (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                pet_id INTEGER NOT NULL,
                type INTEGER NOT NULL DEFAULT 1,
                title TEXT NOT NULL,
                due_at INTEGER NOT NULL,
                repeat_days INTEGER NOT NULL DEFAULT 0,
                enabled INTEGER NOT NULL DEFAULT 1,
                note TEXT NOT NULL DEFAULT '',
                last_done_at INTEGER,
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_reminder_pet ON reminder(pet_id, due_at)")

        // 体重记录（kg）
        db.execSQL(
            """
            CREATE TABLE weight_record (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                pet_id INTEGER NOT NULL,
                weight REAL NOT NULL,
                recorded_at INTEGER NOT NULL,
                note TEXT NOT NULL DEFAULT ''
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_weight_pet ON weight_record(pet_id, recorded_at)")

        // 能不能吃：只读预置数据，首次启动由 FoodSeeder 写入约 20 条
        db.execSQL(
            """
            CREATE TABLE food (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                alias TEXT NOT NULL DEFAULT '',
                category TEXT NOT NULL DEFAULT '',
                safety INTEGER NOT NULL DEFAULT 1,
                summary TEXT NOT NULL DEFAULT '',
                detail TEXT NOT NULL DEFAULT ''
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // 版本 1 暂无升级逻辑；后续需要迁移时在这里按版本号逐级处理，不要直接 DROP
    }

    companion object {
        const val DB_NAME = "pawdiary.db"
        const val DB_VERSION = 1
    }
}
