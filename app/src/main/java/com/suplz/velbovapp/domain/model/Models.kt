package com.suplz.velbovapp.domain.model

import java.time.LocalDateTime

data class User(
    val id: Long,
    val name: String,
    val email: String,
    val phone: String
)

data class Category(
    val id: Long,
    val name: String
)

data class Service(
    val id: Long,
    val categoryId: Long,
    val name: String,
    val shortDescription: String,
    val fullDescription: String,
    val price: Double,
    val durationMinutes: Int,
    val categoryName: String = ""
)

data class Master(
    val id: Long,
    val name: String,
    val categoryId: Long
)

data class Booking(
    val id: Long,
    val userId: Long,
    val masterName: String,
    val serviceName: String,
    val servicePrice: Double,
    val bookingTime: LocalDateTime,
    val durationMinutes: Int,
    val status: BookingStatus
)

enum class BookingStatus(val label: String) {
    ACTIVE("Активно"),
    COMPLETED("Завершено"),
    CANCELED("Отменено")
}