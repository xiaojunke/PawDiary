package com.xiaojunke.pawdiary.ui.login

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.xiaojunke.pawdiary.PawApplication
import com.xiaojunke.pawdiary.data.SessionStore
import com.xiaojunke.pawdiary.data.repo.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * 登录 / 注册 ViewModel：
 * - 错误只用枚举回传，界面按枚举取本地化文案（语言切换后提示也跟着变）；
 * - 登录成功写 DataStore 会话（用户名 + 通道）；勾选“记住密码”时额外写 SharedPreferences。
 */
class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as PawApplication).container
    private val settings = container.settings

    data class AuthState(
        val loading: Boolean = false,
        val error: ErrorKind? = null,
        val serverMsg: String? = null
    )

    enum class ErrorKind {
        EMPTY_USERNAME, EMPTY_PASSWORD,
        USER_NOT_FOUND, WRONG_PASSWORD, OFFLINE_NOT_LOCAL, SERVER_ERROR,
        USERNAME_TAKEN
    }

    private val _loginState = MutableStateFlow(AuthState())
    val loginState: StateFlow<AuthState> = _loginState

    private val _registerState = MutableStateFlow(AuthState())
    val registerState: StateFlow<AuthState> = _registerState

    /** 首次进入登录页时的初始值（记住密码勾选状态与账号密码） */
    val rememberDefault: Boolean = settings.isRemember()
    val rememberedUsername: String = if (settings.isRemember()) settings.rememberedUsername() else ""
    val rememberedPassword: String = if (settings.isRemember()) settings.rememberedPassword() else ""

    fun login(username: String, password: String, remember: Boolean) {
        if (_loginState.value.loading) return
        val u = username.trim()
        // 密码不做 trim：首尾空格也是密码的一部分，只拦截全空
        val p = password
        if (u.isEmpty()) {
            _loginState.value = AuthState(error = ErrorKind.EMPTY_USERNAME)
            return
        }
        if (p.isBlank()) {
            _loginState.value = AuthState(error = ErrorKind.EMPTY_PASSWORD)
            return
        }
        _loginState.value = AuthState(loading = true)
        viewModelScope.launch {
            when (val result = container.authRepository.login(u, p)) {
                is AuthRepository.LoginResult.Success -> {
                    if (remember) settings.saveAccount(u, p) else settings.clearRemembered()
                    _loginState.value = AuthState()
                    val channel = if (result.channel == AuthRepository.Channel.NETWORK) {
                        SessionStore.CHANNEL_NETWORK
                    } else {
                        SessionStore.CHANNEL_LOCAL
                    }
                    container.session.setSession(result.username, channel)
                }

                is AuthRepository.LoginResult.Failure -> {
                    _loginState.value = AuthState(error = result.kind.toError(), serverMsg = result.serverMsg)
                }
            }
        }
    }

    /** 取消勾选“记住密码”时立即清掉已保存的账号密码，不用等到下次登录成功 */
    fun onRememberChanged(remember: Boolean) {
        if (!remember) settings.clearRemembered()
    }

    fun register(username: String, password: String) {
        if (_registerState.value.loading) return
        val u = username.trim()
        val p = password
        if (u.isEmpty()) {
            _registerState.value = AuthState(error = ErrorKind.EMPTY_USERNAME)
            return
        }
        if (p.isBlank()) {
            _registerState.value = AuthState(error = ErrorKind.EMPTY_PASSWORD)
            return
        }
        _registerState.value = AuthState(loading = true)
        viewModelScope.launch {
            when (container.authRepository.register(u, p)) {
                AuthRepository.RegisterResult.Success -> {
                    _registerState.value = AuthState()
                    // 注册成功直接进入，通道记为本地
                    container.session.setSession(u, SessionStore.CHANNEL_LOCAL)
                }

                AuthRepository.RegisterResult.UsernameTaken -> {
                    _registerState.value = AuthState(error = ErrorKind.USERNAME_TAKEN)
                }
            }
        }
    }

    fun consumeLoginError() {
        if (_loginState.value.error != null) _loginState.value = _loginState.value.copy(error = null)
    }

    fun consumeRegisterError() {
        if (_registerState.value.error != null) _registerState.value = _registerState.value.copy(error = null)
    }

    private fun AuthRepository.LoginResult.Kind.toError(): ErrorKind = when (this) {
        AuthRepository.LoginResult.Kind.USER_NOT_FOUND -> ErrorKind.USER_NOT_FOUND
        AuthRepository.LoginResult.Kind.WRONG_PASSWORD -> ErrorKind.WRONG_PASSWORD
        AuthRepository.LoginResult.Kind.OFFLINE_NOT_LOCAL -> ErrorKind.OFFLINE_NOT_LOCAL
        AuthRepository.LoginResult.Kind.SERVER_ERROR -> ErrorKind.SERVER_ERROR
    }
}
