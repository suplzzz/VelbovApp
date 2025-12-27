package com.suplz.velbovapp.data.local.model

import androidx.room.Embedded
import androidx.room.Relation
import com.suplz.velbovapp.data.local.entity.BookingEntity
import com.suplz.velbovapp.data.local.entity.MasterEntity
import com.suplz.velbovapp.data.local.entity.ServiceEntity

data class BookingTuple(
    @Embedded val booking: BookingEntity,

    @Relation(parentColumn = "masterId", entityColumn = "id")
    val master: MasterEntity,

    @Relation(parentColumn = "serviceId", entityColumn = "id")
    val service: ServiceEntity
)