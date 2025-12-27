package com.suplz.velbovapp.domain.repository

import com.suplz.velbovapp.domain.model.Category
import com.suplz.velbovapp.domain.model.Master
import com.suplz.velbovapp.domain.model.Service

interface CatalogRepository {
    suspend fun getCategories(): List<Category>
    suspend fun getServicesByCategory(categoryId: Long): List<Service>
    suspend fun getServiceById(serviceId: Long): Service?
    suspend fun getMastersForCategory(categoryId: Long): List<Master>
}