package com.xiaojunke.pawdiary.data.repo

import com.google.gson.GsonBuilder
import com.xiaojunke.pawdiary.data.local.UserDao
import com.xiaojunke.pawdiary.data.remote.AuthApi
import com.xiaojunke.pawdiary.data.remote.LoginResponse
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * 登录 / 注册仓库。
 * 登录顺序：网络优先（3 秒超时）；网络通过则把账号补进本地表；
 * 网络明确拒绝或不可达时，回退查本地 user 表，命中则算“本地”通道成功。
 */
class AuthRepository(private val userDao: UserDao) {

    /** 登录通道，界面“我的”页会显示 */
    enum class Channel { NETWORK, LOCAL }

    sealed interface LoginResult {
        data class Success(val username: String, val channel: Channel) : LoginResult
        data class Failure(val kind: Kind, val serverMsg: String? = null) : LoginResult
        enum class Kind { USER_NOT_FOUND, WRONG_PASSWORD, OFFLINE_NOT_LOCAL, SERVER_ERROR }
    }

    sealed interface RegisterResult {
        data object Success : RegisterResult
        data object UsernameTaken : RegisterResult
    }

    private val api: AuthApi by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(3, TimeUnit.SECONDS)
            .readTimeout(3, TimeUnit.SECONDS)
            .writeTimeout(3, TimeUnit.SECONDS)
            .build()
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(GsonBuilder().create()))
            .build()
            .create(AuthApi::class.java)
    }

    suspend fun login(username: String, password: String): LoginResult =
        withContext(Dispatchers.IO) {
            val localHit = userDao.findByUsernameAndPassword(username, password) != null

            val remote: LoginResponse? = try {
                api.login(username, password)
            } catch (e: CancellationException) {
                // 页面销毁导致的协程取消要原样抛出，不能当成网络失败去写库
                throw e
            } catch (e: Exception) {
                null
            }

            if (remote == null) {
                // 网络不可达 / 超时：只看本地
                when {
                    localHit -> LoginResult.Success(username, Channel.LOCAL)
                    // 本地有这个账号但密码对不上：提示密码错误，而不是“本地无此账号”
                    userDao.findByUsername(username) != null ->
                        LoginResult.Failure(LoginResult.Kind.WRONG_PASSWORD)
                    else -> LoginResult.Failure(LoginResult.Kind.OFFLINE_NOT_LOCAL)
                }
            } else {
                when (remote.code) {
                    200 -> {
                        // 网络通过：把账号写进本地表，下次断网也能登
                        userDao.upsert(username, password)
                        LoginResult.Success(username, Channel.NETWORK)
                    }
                    401, 402 -> {
                        // 服务器明确拒绝，但本地可能注册过同账号：本地命中仍放行
                        if (localHit) {
                            LoginResult.Success(username, Channel.LOCAL)
                        } else if (remote.code == 401) {
                            LoginResult.Failure(LoginResult.Kind.USER_NOT_FOUND, remote.msg)
                        } else {
                            LoginResult.Failure(LoginResult.Kind.WRONG_PASSWORD, remote.msg)
                        }
                    }
                    else -> {
                        if (localHit) {
                            LoginResult.Success(username, Channel.LOCAL)
                        } else {
                            LoginResult.Failure(LoginResult.Kind.SERVER_ERROR, remote.msg)
                        }
                    }
                }
            }
        }

    /** 注册只写本地 user 表（课程接口没有注册入口） */
    suspend fun register(username: String, password: String): RegisterResult =
        withContext(Dispatchers.IO) {
            if (userDao.findByUsername(username) != null) {
                RegisterResult.UsernameTaken
            } else {
                val id = userDao.insert(username, password)
                if (id == -1L) RegisterResult.UsernameTaken else RegisterResult.Success
            }
        }

    companion object {
        private const val BASE_URL = "https://www.crs811.com/"
    }
}
