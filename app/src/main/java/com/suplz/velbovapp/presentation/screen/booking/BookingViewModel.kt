package com.suplz.velbovapp.presentation.screen.booking

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suplz.velbovapp.domain.model.Master
import com.suplz.velbovapp.domain.model.Service
import com.suplz.velbovapp.domain.usecase.booking.CreateBookingUseCase
import com.suplz.velbovapp.domain.usecase.booking.GetAvailableSlotsUseCase
import com.suplz.velbovapp.domain.usecase.catalog.GetCatalogUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject

@HiltViewModel
class BookingViewModel @Inject constructor(
    private val getCatalogUseCase: GetCatalogUseCase,
    private val getAvailableSlotsUseCase: GetAvailableSlotsUseCase,
    private val createBookingUseCase: CreateBookingUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val serviceId: Long = checkNotNull(savedStateHandle["serviceId"]).toString().toLong()

    private val _state = MutableStateFlow(BookingState())
    val state = _state.asStateFlow()

    private val _effect = Channel<BookingEffect>()
    val effect = _effect.receiveAsFlow()

    init {
        loadInitialData()
    }

    fun processCommand(command: BookingCommand) {
        when (command) {
            is BookingCommand.SelectMaster -> selectMaster(command.masterId)
            is BookingCommand.SelectDate -> selectDate(command.date)
            is BookingCommand.SelectTime -> _state.update { it.copy(selectedTime = command.time) }
            BookingCommand.ConfirmBooking -> confirmBooking()
        }
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            val service = getCatalogUseCase.getServiceDetails(serviceId) ?: return@launch
            val masters = getAvailableSlotsUseCase.getMasters(service.categoryId)
            _state.update {
                it.copy(
                    service = service,
                    masters = masters,
                    selectedDate = LocalDate.now()
                )
            }
        }
    }

    private fun selectMaster(masterId: Long) {
        _state.update { it.copy(selectedMasterId = masterId, selectedTime = null, slots = emptyList()) }
        loadSlots()
    }

    private fun selectDate(date: LocalDate) {
        _state.update { it.copy(selectedDate = date, selectedTime = null, slots = emptyList()) }
        loadSlots()
    }

    private fun loadSlots() {
        val s = state.value
        if (s.selectedMasterId != null && s.selectedDate != null && s.service != null) {
            viewModelScope.launch {
                val slots = getAvailableSlotsUseCase.getSlots(
                    masterId = s.selectedMasterId,
                    date = s.selectedDate,
                    serviceDurationMinutes = s.service.durationMinutes
                )
                _state.update { it.copy(slots = slots) }
            }
        }
    }

    private fun confirmBooking() {
        val s = state.value
        if (s.selectedMasterId != null && s.selectedDate != null && s.selectedTime != null) {
            viewModelScope.launch {
                val result = createBookingUseCase(
                    masterId = s.selectedMasterId,
                    serviceId = serviceId,
                    date = s.selectedDate,
                    time = s.selectedTime
                )
                if (result.isSuccess) {
                    _effect.send(BookingEffect.BookingSuccess)
                }
            }
        }
    }
}

data class BookingState(
    val service: Service? = null,
    val masters: List<Master> = emptyList(),
    val slots: List<LocalTime> = emptyList(),
    val selectedMasterId: Long? = null,
    val selectedDate: LocalDate? = null,
    val selectedTime: LocalTime? = null
)

sealed interface BookingCommand {
    data class SelectMaster(val masterId: Long) : BookingCommand
    data class SelectDate(val date: LocalDate) : BookingCommand
    data class SelectTime(val time: LocalTime) : BookingCommand
    data object ConfirmBooking : BookingCommand
}

sealed interface BookingEffect {
    data object BookingSuccess : BookingEffect
}