package com.example.ptsolusitigabersama.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ptsolusitigabersama.data.model.Device
import com.example.ptsolusitigabersama.data.repository.DeviceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DeviceViewModel(private val repository: DeviceRepository) : ViewModel() {

    val devices: StateFlow<List<Device>> = repository.devices
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val favoriteDevices: StateFlow<List<Device>> = repository.favoriteDevices
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // Track apakah data sudah pernah di-load
    private var hasLoadedData = false

    fun loadDevices(forceRefresh: Boolean = false) {
        // Skip jika sudah pernah load dan tidak force refresh
        if (hasLoadedData && !forceRefresh) return

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                repository.refreshDevices()
                hasLoadedData = true
            } catch (e: Exception) {
                _error.value = e.message ?: "Unknown error occurred"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggleFavorite(device: Device) {
        viewModelScope.launch {
            try {
                repository.toggleFavorite(device)
            } catch (e: Exception) {
                _error.value = "Failed to update favorite: ${e.message}"
            }
        }
    }
}