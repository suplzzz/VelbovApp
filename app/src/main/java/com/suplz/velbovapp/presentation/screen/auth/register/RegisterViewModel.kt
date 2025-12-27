package com.suplz.velbovapp.presentation.screen.auth.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suplz.velbovapp.domain.usecase.auth.RegisterUserUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUserUseCase: RegisterUserUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterState())
    val state = _state.asStateFlow()

    private val _effect = Channel<RegisterEffect>()
    val effect = _effect.receiveAsFlow()

    fun processCommand(command: RegisterCommand) {
        when (command) {
            is RegisterCommand.InputName -> _state.update { it.copy(name = command.value, error = null) }
            is RegisterCommand.InputEmail -> _state.update { it.copy(email = command.value, error = null) }
            is RegisterCommand.InputPhone -> _state.update { it.copy(phone = command.value, error = null) }
            is RegisterCommand.InputPassword -> _state.update { it.copy(password = command.value, error = null) }
            is RegisterCommand.InputConfirm -> _state.update { it.copy(confirm = command.value, error = null) }
            RegisterCommand.RegisterClick -> register()
        }
    }

    private fun register() {
        val s = state.value
        if (s.name.isBlank() || s.email.isBlank() || s.phone.isBlank() || s.password.isBlank() || s.confirm.isBlank()) {
            _state.update { it.copy(error = "Все поля обязательны для заполнения") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val result = registerUserUseCase(
                name = s.name,
                email = s.email,
                phone = s.phone,
                password = s.password,
                passwordConfirm = s.confirm
            )
            result.onSuccess {
                _state.update { it.copy(isLoading = false) }
                _effect.send(RegisterEffect.NavigateToCatalog)
            }.onFailure { error ->
                _state.update { it.copy(isLoading = false, error = error.message) }
            }
        }
    }
}

data class RegisterState(
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val confirm: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed interface RegisterCommand {
    data class InputName(val value: String) : RegisterCommand
    data class InputEmail(val value: String) : RegisterCommand
    data class InputPhone(val value: String) : RegisterCommand
    data class InputPassword(val value: String) : RegisterCommand
    data class InputConfirm(val value: String) : RegisterCommand
    data object RegisterClick : RegisterCommand
}

sealed interface RegisterEffect {
    data object NavigateToCatalog : RegisterEffect
}