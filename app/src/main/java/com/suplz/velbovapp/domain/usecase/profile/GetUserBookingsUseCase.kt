package com.suplz.velbovapp.domain.usecase.profile

import com.suplz.velbovapp.domain.model.Booking
import com.suplz.velbovapp.domain.model.BookingStatus
import com.suplz.velbovapp.domain.repository.AuthRepository
import com.suplz.velbovapp.domain.repository.BookingRepository
import javax.inject.Inject

class GetUserBookingsUseCase @Inject constructor(
    private val bookingRepository: BookingRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Pair<List<Booking>, List<Booking>> {
        val user = authRepository.getCurrentUser() ?: return Pair(emptyList(), emptyList())

        // Ensure statuses are up to date
        bookingRepository.updatePastBookingsStatus()

        val allBookings = bookingRepository.getUserBookings(user.id)

        val active = allBookings.filter { it.status == BookingStatus.ACTIVE }
        val history = allBookings.filter { it.status != BookingStatus.ACTIVE }
            .sortedByDescending { it.bookingTime }

        return Pair(active, history)
    }
}