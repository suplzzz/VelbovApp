package com.suplz.velbovapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.suplz.velbovapp.data.local.entity.BookingEntity
import com.suplz.velbovapp.data.local.model.BookingTuple
import com.suplz.velbovapp.domain.model.BookingStatus
import java.time.LocalDateTime

@Dao
interface BookingDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertBooking(booking: BookingEntity)

    @Transaction
    @Query("SELECT * FROM bookings WHERE userId = :userId")
    suspend fun getUserBookings(userId: Long): List<BookingTuple>

    @Transaction
    @Query("SELECT * FROM bookings WHERE masterId = :masterId AND startTime BETWEEN :startOfDay AND :endOfDay AND status != 'CANCELED'")
    suspend fun getBookingsForMaster(masterId: Long, startOfDay: LocalDateTime, endOfDay: LocalDateTime): List<BookingTuple>

    @Query("UPDATE bookings SET status = :status WHERE id = :bookingId")
    suspend fun updateStatus(bookingId: Long, status: BookingStatus)

    @Query("UPDATE bookings SET status = 'COMPLETED' WHERE startTime < :currentTime AND status = 'ACTIVE'")
    suspend fun autoCancelPastBookings(currentTime: LocalDateTime)
}