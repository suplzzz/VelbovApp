package com.suplz.velbovapp.data.repository

import com.suplz.velbovapp.data.local.dao.ServiceDao
import com.suplz.velbovapp.data.mapper.toDomain
import com.suplz.velbovapp.domain.model.Category
import com.suplz.velbovapp.domain.model.Master
import com.suplz.velbovapp.domain.model.Service
import com.suplz.velbovapp.domain.repository.CatalogRepository
import javax.inject.Inject

class CatalogRepositoryImpl @Inject constructor(
    private val serviceDao: ServiceDao
) : CatalogRepository {

    override suspend fun getCategories(): List<Category> {
        return serviceDao.getAllCategories().map { it.toDomain() }
    }

    override suspend fun getServicesByCategory(categoryId: Long): List<Service> {
        val catName = serviceDao.getCategoryName(categoryId)
        return serviceDao.getServicesByCategory(categoryId).map { it.toDomain(catName) }
    }

    override suspend fun getServiceById(serviceId: Long): Service? {
        val entity = serviceDao.getServiceById(serviceId) ?: return null
        val catName = serviceDao.getCategoryName(entity.categoryId)
        return entity.toDomain(catName)
    }

    override suspend fun getMastersForCategory(categoryId: Long): List<Master> {
        return serviceDao.getMastersByCategory(categoryId).map { it.toDomain() }
    }
}