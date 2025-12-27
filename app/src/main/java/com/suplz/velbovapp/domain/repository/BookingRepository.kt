package com.suplz.velbovapp.domain.repository

import com.suplz.velbovapp.domain.model.Booking
import java.time.LocalDate

interface BookingRepository {
    suspend fun getBookingsForMaster(masterId: Long, date: LocalDate): List<Booking>
    suspend fun createBooking(userId: Long, masterId: Long, serviceId: Long, dateTime: java.time.LocalDateTime): Result<Unit>
    suspend fun getUserBookings(userId: Long): List<Booking>
    suspend fun cancelBooking(bookingId: Long): Result<Unit>
    suspend fun updatePastBookingsStatus()
}