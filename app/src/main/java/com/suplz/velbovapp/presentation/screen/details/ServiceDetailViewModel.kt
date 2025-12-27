package com.suplz.velbovapp.presentation.screen.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suplz.velbovapp.domain.model.Service
import com.suplz.velbovapp.domain.usecase.catalog.GetCatalogUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ServiceDetailViewModel @Inject constructor(
    private val getCatalogUseCase: GetCatalogUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val serviceId: Long = checkNotNull(savedStateHandle["serviceId"]).toString().toLong()

    private val _state = MutableStateFlow(ServiceDetailState())
    val state = _state.asStateFlow()

    init {
        loadService()
    }

    private fun loadService() {
        viewModelScope.launch {
            val service = getCatalogUseCase.getServiceDetails(serviceId)
            _state.update { it.copy(service = service) }
        }
    }
}

data class ServiceDetailState(
    val service: Service? = null
)