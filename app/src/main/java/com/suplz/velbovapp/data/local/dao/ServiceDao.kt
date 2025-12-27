package com.suplz.velbovapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.suplz.velbovapp.data.local.entity.CategoryEntity
import com.suplz.velbovapp.data.local.entity.MasterEntity
import com.suplz.velbovapp.data.local.entity.ServiceEntity

@Dao
interface ServiceDao {
    @Query("SELECT * FROM categories")
    suspend fun getAllCategories(): List<CategoryEntity>

    @Query("SELECT * FROM services WHERE categoryId = :categoryId")
    suspend fun getServicesByCategory(categoryId: Long): List<ServiceEntity>

    @Query("SELECT * FROM services WHERE id = :serviceId LIMIT 1")
    suspend fun getServiceById(serviceId: Long): ServiceEntity?

    @Query("SELECT name FROM categories WHERE id = :categoryId LIMIT 1")
    suspend fun getCategoryName(categoryId: Long): String

    @Query("SELECT * FROM masters WHERE categoryId = :categoryId")
    suspend fun getMastersByCategory(categoryId: Long): List<MasterEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServices(services: List<ServiceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMasters(masters: List<MasterEntity>)
}