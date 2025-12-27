package com.suplz.velbovapp.domain.usecase.catalog

import com.suplz.velbovapp.domain.model.Category
import com.suplz.velbovapp.domain.model.Service
import com.suplz.velbovapp.domain.repository.CatalogRepository
import javax.inject.Inject

class GetCatalogUseCase @Inject constructor(
    private val repository: CatalogRepository
) {
    suspend fun getCategories(): List<Category> {
        return repository.getCategories()
    }

    suspend fun getServices(categoryId: Long): List<Service> {
        return repository.getServicesByCategory(categoryId)
    }

    suspend fun getServiceDetails(serviceId: Long): Service? {
        return repository.getServiceById(serviceId)
    }
}