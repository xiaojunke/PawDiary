package com.xiaojunke.pawdiary.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * 数据库：pawdiary.db。
 *
 * 版本 1（P0）：user、pet、care_log、reminder、weight_record、food 六张表；
 * 版本 2（P1）：新增 expense（开销记录）表，其余表结构与 model 保持冻结不变。
 *
 * 各表对应的 DAO 在 data/local 下各自实现，这里只负责建表与升级。
 */
class DbHelper(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        createV1Tables(db)
        createV2Tables(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // 只做加法：v1 → v2 补 expense 表，已有数据一条不动
        if (oldVersion < 2) {
            createV2Tables(db)
        }
    }

    // ------------------------------------------------------------------
    // 建表语句
    // ------------------------------------------------------------------

    private fun createV1Tables(db: SQLiteDatabase) {
        // 本地账号（注册写入，断网回退校验用）
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS user (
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
            CREATE TABLE IF NOT EXISTS pet (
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
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_pet_user ON pet(username)")

        // 今日护理打卡：item_key 取 feed / water / litter / brush，date 为 YYYY-MM-DD
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS care_log (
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
            CREATE TABLE IF NOT EXISTS reminder (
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
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_reminder_pet ON reminder(pet_id, due_at)")

        // 体重记录（kg）
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS weight_record (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                pet_id INTEGER NOT NULL,
                weight REAL NOT NULL,
                recorded_at INTEGER NOT NULL,
                note TEXT NOT NULL DEFAULT ''
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_weight_pet ON weight_record(pet_id, recorded_at)")

        // 能不能吃：只读预置数据，首次启动由 FoodSeeder 从 assets/foods.json 写入
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS food (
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

    private fun createV2Tables(db: SQLiteDatabase) {
        // 开销记录：category 1 主粮零食 / 2 医疗保健 / 3 用品玩具 / 4 洗护美容 / 5 其他
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS expense (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                pet_id INTEGER NOT NULL,
                category INTEGER NOT NULL DEFAULT 1,
                amount REAL NOT NULL,
                note TEXT NOT NULL DEFAULT '',
                spent_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_expense_pet ON expense(pet_id, spent_at)")
        // 旧库升级时补上 v1 索引（新建库在 v1 建表后统一补）
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_care_log_item ON care_log(pet_id, date)")
    }

    companion object {
        const val DB_NAME = "pawdiary.db"
        const val DB_VERSION = 2
    }
}
