package com.suplz.velbovapp.presentation.screen.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suplz.velbovapp.domain.model.Booking
import com.suplz.velbovapp.domain.model.User
import com.suplz.velbovapp.domain.repository.AuthRepository
import com.suplz.velbovapp.domain.repository.BookingRepository
import com.suplz.velbovapp.domain.usecase.profile.GetUserBookingsUseCase
import com.suplz.velbovapp.domain.usecase.profile.UpdateUserUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val getUserBookingsUseCase: GetUserBookingsUseCase,
    private val bookingRepository: BookingRepository,
    private val updateUserUseCase: UpdateUserUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state = _state.asStateFlow()

    private val _effect = Channel<ProfileEffect>()
    val effect = _effect.receiveAsFlow()

    init {
        loadProfile()
    }

    fun processCommand(command: ProfileCommand) {
        when (command) {
            ProfileCommand.Logout -> logout()
            ProfileCommand.Refresh -> loadProfile()
            is ProfileCommand.CancelBooking -> cancelBooking(command.id)

            ProfileCommand.EnterEditMode -> enterEditMode()
            ProfileCommand.CancelEditMode -> cancelEditMode()
            is ProfileCommand.InputEditName -> _state.update { it.copy(editName = command.value, editError = null) }
            is ProfileCommand.InputEditPhone -> _state.update { it.copy(editPhone = command.value, editError = null) }
            ProfileCommand.SaveProfile -> saveProfile()
        }
    }

    private fun loadProfile() {
        viewModelScope.launch {
            val user = authRepository.getCurrentUser()
            if (user != null) {
                val (active, history) = getUserBookingsUseCase()
                _state.update {
                    it.copy(
                        user = user,
                        activeBookings = active,
                        historyBookings = history,
                        editName = user.name,
                        editPhone = user.phone,
                        isEditing = false,
                        editError = null
                    )
                }
            }
        }
    }

    private fun enterEditMode() {
        _state.value.user?.let { user ->
            _state.update {
                it.copy(
                    isEditing = true,
                    editName = user.name,
                    editPhone = user.phone,
                    editError = null
                )
            }
        }
    }

    private fun cancelEditMode() {
        _state.update { it.copy(isEditing = false, editError = null) }
    }

    private fun saveProfile() {
        val s = state.value

        if (s.editName.isBlank()) {
            _state.update { it.copy(editError = "Имя не может быть пустым") }
            return
        }

        viewModelScope.launch {
            val result = updateUserUseCase(s.editName, s.editPhone)
            if (result.isSuccess) {
                loadProfile()
            } else {
                _state.update { it.copy(editError = result.exceptionOrNull()?.message ?: "Ошибка сохранения") }
            }
        }
    }

    private fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _effect.send(ProfileEffect.NavigateToLogin)
        }
    }

    private fun cancelBooking(id: Long) {
        viewModelScope.launch {
            bookingRepository.cancelBooking(id)
            loadProfile()
        }
    }
}

data class ProfileState(
    val user: User? = null,
    val activeBookings: List<Booking> = emptyList(),
    val historyBookings: List<Booking> = emptyList(),

    val isEditing: Boolean = false,
    val editName: String = "",
    val editPhone: String = "",
    val editError: String? = null
)

sealed interface ProfileCommand {
    data object Logout : ProfileCommand
    data object Refresh : ProfileCommand
    data class CancelBooking(val id: Long) : ProfileCommand

    data object EnterEditMode : ProfileCommand
    data object CancelEditMode : ProfileCommand
    data object SaveProfile : ProfileCommand
    data class InputEditName(val value: String) : ProfileCommand
    data class InputEditPhone(val value: String) : ProfileCommand
}

sealed interface ProfileEffect {
    data object NavigateToLogin : ProfileEffect
}