package com.xiaojunke.pawdiary.data.model

/** 本地账号（注册写入；断网时登录回退校验用）。 */
data class User(
    val id: Long = 0L,
    val username: String,
    val password: String,
    val createTime: Long = 0L
)
