package com.example.ptsolusitigabersama.data.repository

import com.example.ptsolusitigabersama.data.local.DeviceDao
import com.example.ptsolusitigabersama.data.model.Device
import com.example.ptsolusitigabersama.data.remote.DeviceApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class DeviceRepository(
    private val deviceApiService: DeviceApiService,
    private val deviceDao: DeviceDao
) {
    val devices: Flow<List<Device>> = deviceDao.getAllDevices()
    val favoriteDevices: Flow<List<Device>> = deviceDao.getFavoriteDevices()

    /**
     * Refresh devices dari API, tapi pertahankan status favorite yang sudah ada
     */
    suspend fun refreshDevices() {
        try {
            // 1. Ambil data dari API
            val devicesFromApi = deviceApiService.getDevices()

            // 2. Ambil data lokal yang ada (untuk cek status favorite)
            val localDevices = deviceDao.getAllDevices().first()

            val localDeviceMap = localDevices.associateBy { it.id }

            // Merge
            val mergedDevices = devicesFromApi.map { apiDevice ->
                val localDevice = localDeviceMap[apiDevice.id]
                if (localDevice != null) {
                    // Jika device sudah ada di lokal, pertahankan status favorite-nya
                    apiDevice.copy(isFavorite = localDevice.isFavorite)
                } else {
                    // Device baru dari API, default isFavorite = false
                    apiDevice
                }
            }

            // 5. Simpan hasil merge ke database
            deviceDao.insertAll(mergedDevices)
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    suspend fun toggleFavorite(device: Device) {
        val updatedDevice = device.copy(isFavorite = !device.isFavorite)
        deviceDao.updateDevice(updatedDevice)
    }
}