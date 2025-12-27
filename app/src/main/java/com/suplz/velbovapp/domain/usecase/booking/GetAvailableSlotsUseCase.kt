package com.suplz.velbovapp.domain.usecase.booking

import com.suplz.velbovapp.domain.model.Master
import com.suplz.velbovapp.domain.repository.BookingRepository
import com.suplz.velbovapp.domain.repository.CatalogRepository
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject

class GetAvailableSlotsUseCase @Inject constructor(
    private val bookingRepository: BookingRepository,
    private val catalogRepository: CatalogRepository
) {
    suspend fun getMasters(categoryId: Long): List<Master> {
        return catalogRepository.getMastersForCategory(categoryId)
    }

    suspend fun getSlots(masterId: Long, date: LocalDate, serviceDurationMinutes: Int): List<LocalTime> {
        val bookings = bookingRepository.getBookingsForMaster(masterId, date)

        val workStart = LocalTime.of(9, 0)
        val workEnd = LocalTime.of(20, 0)

        val slots = mutableListOf<LocalTime>()
        var currentTime = workStart

        while (currentTime.plusMinutes(serviceDurationMinutes.toLong()).isBefore(workEnd) ||
            currentTime.plusMinutes(serviceDurationMinutes.toLong()) == workEnd) {

            val slotEnd = currentTime.plusMinutes(serviceDurationMinutes.toLong())

            val isBusy = bookings.any { booking ->
                val bStart = booking.bookingTime.toLocalTime()
                val bEnd = bStart.plusMinutes(booking.durationMinutes.toLong())

                (currentTime.isBefore(bEnd) && slotEnd.isAfter(bStart))
            }

            if (!isBusy) {
                // Cannot book in the past for today
                if (date.isAfter(LocalDate.now()) || (date.isEqual(LocalDate.now()) && currentTime.isAfter(LocalTime.now()))) {
                    slots.add(currentTime)
                }
            }

            currentTime = currentTime.plusMinutes(30)
        }

        return slots
    }
}