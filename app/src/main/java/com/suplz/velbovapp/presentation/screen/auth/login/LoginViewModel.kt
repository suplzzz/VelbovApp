package com.suplz.velbovapp.presentation.screen.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suplz.velbovapp.domain.usecase.auth.LoginUserUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUserUseCase: LoginUserUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(LoginState())
    val state = _state.asStateFlow()

    private val _effect = Channel<LoginEffect>()
    val effect = _effect.receiveAsFlow()

    fun processCommand(command: LoginCommand) {
        when (command) {
            is LoginCommand.InputEmail -> _state.update { it.copy(email = command.email) }
            is LoginCommand.InputPassword -> _state.update { it.copy(password = command.password) }
            LoginCommand.LoginClick -> login()
        }
    }

    private fun login() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val result = loginUserUseCase(state.value.email, state.value.password)
            result.onSuccess {
                _state.update { it.copy(isLoading = false) }
                _effect.send(LoginEffect.NavigateToCatalog)
            }.onFailure { error ->
                _state.update { it.copy(isLoading = false, error = error.message) }
            }
        }
    }
}

data class LoginState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed interface LoginCommand {
    data class InputEmail(val email: String) : LoginCommand
    data class InputPassword(val password: String) : LoginCommand
    data object LoginClick : LoginCommand
}

sealed interface LoginEffect {
    data object NavigateToCatalog : LoginEffect
}