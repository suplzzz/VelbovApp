package com.suplz.velbovapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.suplz.velbovapp.data.local.dao.BookingDao
import com.suplz.velbovapp.data.local.dao.ServiceDao
import com.suplz.velbovapp.data.local.dao.UserDao
import com.suplz.velbovapp.data.local.entity.BookingEntity
import com.suplz.velbovapp.data.local.entity.CategoryEntity
import com.suplz.velbovapp.data.local.entity.MasterEntity
import com.suplz.velbovapp.data.local.entity.ServiceEntity
import com.suplz.velbovapp.data.local.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        CategoryEntity::class,
        MasterEntity::class,
        ServiceEntity::class,
        BookingEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun serviceDao(): ServiceDao
    abstract fun bookingDao(): BookingDao
}