package com.suplz.velbovapp.data.mapper

import com.suplz.velbovapp.data.local.entity.CategoryEntity
import com.suplz.velbovapp.data.local.entity.MasterEntity
import com.suplz.velbovapp.data.local.entity.ServiceEntity
import com.suplz.velbovapp.data.local.entity.UserEntity
import com.suplz.velbovapp.data.local.model.BookingTuple
import com.suplz.velbovapp.domain.model.Booking
import com.suplz.velbovapp.domain.model.Category
import com.suplz.velbovapp.domain.model.Master
import com.suplz.velbovapp.domain.model.Service
import com.suplz.velbovapp.domain.model.User

fun UserEntity.toDomain() = User(
    id = id,
    name = name,
    email = email,
    phone = phone
)

fun CategoryEntity.toDomain() = Category(
    id = id,
    name = name
)

fun MasterEntity.toDomain() = Master(
    id = id,
    name = name,
    categoryId = categoryId
)

fun ServiceEntity.toDomain(categoryName: String = "") = Service(
    id = id,
    categoryId = categoryId,
    name = name,
    shortDescription = shortDescription,
    fullDescription = fullDescription,
    price = price,
    durationMinutes = durationMinutes,
    categoryName = categoryName
)

fun BookingTuple.toDomain() = Booking(
    id = booking.id,
    userId = booking.userId,
    masterName = master.name,
    serviceName = service.name,
    servicePrice = service.price,
    bookingTime = booking.startTime,
    durationMinutes = service.durationMinutes,
    status = booking.status
)