package com.xiaojunke.pawdiary.data.remote

import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

/** 课程提供的登录接口返回体：{code, msg}，200 成功 / 401 用户名不存在 / 402 密码错误。 */
data class LoginResponse(
    val code: Int? = null,
    val msg: String? = null
)

interface AuthApi {

    @FormUrlEncoded
    @POST("Json/user_login.php")
    suspend fun login(
        @Field("username") username: String,
        @Field("pwd") password: String
    ): LoginResponse
}
