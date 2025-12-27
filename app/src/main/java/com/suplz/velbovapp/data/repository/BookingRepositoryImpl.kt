package com.suplz.velbovapp.data.repository

import com.suplz.velbovapp.data.local.dao.BookingDao
import com.suplz.velbovapp.data.local.entity.BookingEntity
import com.suplz.velbovapp.data.mapper.toDomain
import com.suplz.velbovapp.domain.model.Booking
import com.suplz.velbovapp.domain.model.BookingStatus
import com.suplz.velbovapp.domain.repository.BookingRepository
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import javax.inject.Inject

class BookingRepositoryImpl @Inject constructor(
    private val bookingDao: BookingDao
) : BookingRepository {

    override suspend fun getBookingsForMaster(masterId: Long, date: LocalDate): List<Booking> {
        val start = date.atStartOfDay()
        val end = date.atTime(LocalTime.MAX)
        return bookingDao.getBookingsForMaster(masterId, start, end).map { it.toDomain() }
    }

    override suspend fun createBooking(
        userId: Long,
        masterId: Long,
        serviceId: Long,
        dateTime: LocalDateTime
    ): Result<Unit> {
        return try {
            val booking = BookingEntity(
                userId = userId,
                masterId = masterId,
                serviceId = serviceId,
                startTime = dateTime,
                status = BookingStatus.ACTIVE
            )
            bookingDao.insertBooking(booking)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getUserBookings(userId: Long): List<Booking> {
        return bookingDao.getUserBookings(userId).map { it.toDomain() }
    }

    override suspend fun cancelBooking(bookingId: Long): Result<Unit> {
        return try {
            bookingDao.updateStatus(bookingId, BookingStatus.CANCELED)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updatePastBookingsStatus() {
        bookingDao.autoCancelPastBookings(LocalDateTime.now())
    }
}