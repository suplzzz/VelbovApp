package com.suplz.velbovapp.domain.usecase.booking

import com.suplz.velbovapp.domain.repository.AuthRepository
import com.suplz.velbovapp.domain.repository.BookingRepository
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject

class CreateBookingUseCase @Inject constructor(
    private val bookingRepository: BookingRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(masterId: Long, serviceId: Long, date: LocalDate, time: LocalTime): Result<Unit> {
        val user = authRepository.getCurrentUser() ?: return Result.failure(Exception("Пользователь не авторизован"))
        val dateTime = date.atTime(time)
        return bookingRepository.createBooking(user.id, masterId, serviceId, dateTime)
    }
}