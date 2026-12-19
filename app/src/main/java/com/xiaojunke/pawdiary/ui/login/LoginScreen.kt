package com.xiaojunke.pawdiary.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.xiaojunke.pawdiary.R
import com.xiaojunke.pawdiary.ui.navigation.Routes

/**
 * 登录门：未登录时显示的二级路由（login / register）。
 * 登录成功由 AuthViewModel 写入 DataStore 会话，根 Composable 自动切到主界面。
 */
@Composable
fun AuthFlow() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Routes.LOGIN) {
        composable(Routes.LOGIN) {
            LoginScreen(onGoRegister = { navController.navigate(Routes.REGISTER) })
        }
        composable(Routes.REGISTER) {
            RegisterScreen(onBack = { navController.popBackStack() })
        }
    }
}

@Composable
fun LoginScreen(
    onGoRegister: () -> Unit,
    vm: AuthViewModel = viewModel()
) {
    val state by vm.loginState.collectAsStateWithLifecycle()
    var username by rememberSaveable { mutableStateOf(vm.rememberedUsername) }
    var password by rememberSaveable { mutableStateOf(vm.rememberedPassword) }
    var remember by rememberSaveable { mutableStateOf(vm.rememberDefault) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Pets,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(64.dp)
        )
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 12.dp)
        )
        Text(
            text = stringResource(R.string.login_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp, bottom = 24.dp)
        )

        OutlinedTextField(
            value = username,
            onValueChange = {
                username = it
                vm.consumeLoginError()
            },
            label = { Text(stringResource(R.string.login_username)) },
            singleLine = true,
            isError = state.error == AuthViewModel.ErrorKind.EMPTY_USERNAME ||
                state.error == AuthViewModel.ErrorKind.USER_NOT_FOUND,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                vm.consumeLoginError()
            },
            label = { Text(stringResource(R.string.login_password)) },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            isError = state.error == AuthViewModel.ErrorKind.EMPTY_PASSWORD ||
                state.error == AuthViewModel.ErrorKind.WRONG_PASSWORD,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = remember,
                onCheckedChange = {
                    remember = it
                    vm.onRememberChanged(it)
                }
            )
            Text(
                text = stringResource(R.string.login_remember),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        val errorText = loginErrorText(state.error)
        if (errorText != null) {
            Text(
                text = errorText,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 4.dp)
            )
        }

        Button(
            onClick = { vm.login(username, password, remember) },
            enabled = !state.loading,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
                .height(52.dp)
        ) {
            if (state.loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = LocalContentColor.current
                )
            } else {
                Text(stringResource(R.string.login_button))
            }
        }

        TextButton(
            onClick = onGoRegister,
            modifier = Modifier.padding(top = 4.dp)
        ) {
            Text(stringResource(R.string.login_go_register))
        }

        Text(
            text = stringResource(R.string.login_tip),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.outline,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}

@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    vm: AuthViewModel = viewModel()
) {
    val state by vm.registerState.collectAsStateWithLifecycle()
    var username by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        IconButton(onClick = onBack, modifier = Modifier.padding(top = 8.dp)) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.back)
            )
        }
        Text(
            text = stringResource(R.string.register_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 8.dp)
        )
        Text(
            text = stringResource(R.string.register_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 6.dp, bottom = 24.dp)
        )

        OutlinedTextField(
            value = username,
            onValueChange = {
                username = it
                vm.consumeRegisterError()
            },
            label = { Text(stringResource(R.string.login_username)) },
            singleLine = true,
            isError = state.error == AuthViewModel.ErrorKind.EMPTY_USERNAME ||
                state.error == AuthViewModel.ErrorKind.USERNAME_TAKEN,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                vm.consumeRegisterError()
            },
            label = { Text(stringResource(R.string.login_password)) },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            isError = state.error == AuthViewModel.ErrorKind.EMPTY_PASSWORD,
            modifier = Modifier.fillMaxWidth()
        )

        val errorText = registerErrorText(state.error)
        if (errorText != null) {
            Text(
                text = errorText,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Button(
            onClick = { vm.register(username, password) },
            enabled = !state.loading,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
                .height(52.dp)
        ) {
            if (state.loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = LocalContentColor.current
                )
            } else {
                Text(stringResource(R.string.register_button))
            }
        }
        Text(
            text = stringResource(R.string.register_tip),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.outline,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}

@Composable
private fun loginErrorText(kind: AuthViewModel.ErrorKind?): String? = when (kind) {
    null -> null
    AuthViewModel.ErrorKind.EMPTY_USERNAME -> stringResource(R.string.login_err_username_empty)
    AuthViewModel.ErrorKind.EMPTY_PASSWORD -> stringResource(R.string.login_err_password_empty)
    AuthViewModel.ErrorKind.USER_NOT_FOUND -> stringResource(R.string.login_err_user_not_found)
    AuthViewModel.ErrorKind.WRONG_PASSWORD -> stringResource(R.string.login_err_wrong_password)
    AuthViewModel.ErrorKind.OFFLINE_NOT_LOCAL -> stringResource(R.string.login_err_offline)
    AuthViewModel.ErrorKind.SERVER_ERROR -> stringResource(R.string.login_err_server)
    AuthViewModel.ErrorKind.USERNAME_TAKEN -> stringResource(R.string.register_err_taken)
}

@Composable
private fun registerErrorText(kind: AuthViewModel.ErrorKind?): String? = when (kind) {
    null -> null
    AuthViewModel.ErrorKind.EMPTY_USERNAME -> stringResource(R.string.login_err_username_empty)
    AuthViewModel.ErrorKind.EMPTY_PASSWORD -> stringResource(R.string.login_err_password_empty)
    AuthViewModel.ErrorKind.USERNAME_TAKEN -> stringResource(R.string.register_err_taken)
    else -> stringResource(R.string.login_err_server)
}
