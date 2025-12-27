package com.suplz.velbovapp.presentation.screen.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suplz.velbovapp.domain.model.Category
import com.suplz.velbovapp.domain.model.Service
import com.suplz.velbovapp.domain.usecase.catalog.GetCatalogUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CatalogViewModel @Inject constructor(
    private val getCatalogUseCase: GetCatalogUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(CatalogState())
    val state = _state.asStateFlow()

    init {
        loadData()
    }

    fun processCommand(command: CatalogCommand) {
        when (command) {
            is CatalogCommand.SelectCategory -> selectCategory(command.categoryId)
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val categories = getCatalogUseCase.getCategories()
            if (categories.isNotEmpty()) {
                val firstCat = categories.first()
                val services = getCatalogUseCase.getServices(firstCat.id)
                _state.update {
                    it.copy(
                        isLoading = false,
                        categories = categories,
                        selectedCategoryId = firstCat.id,
                        services = services
                    )
                }
            } else {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun selectCategory(id: Long) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, selectedCategoryId = id) }
            val services = getCatalogUseCase.getServices(id)
            _state.update { it.copy(isLoading = false, services = services) }
        }
    }
}

data class CatalogState(
    val isLoading: Boolean = false,
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: Long? = null,
    val services: List<Service> = emptyList()
)

sealed interface CatalogCommand {
    data class SelectCategory(val categoryId: Long) : CatalogCommand
}