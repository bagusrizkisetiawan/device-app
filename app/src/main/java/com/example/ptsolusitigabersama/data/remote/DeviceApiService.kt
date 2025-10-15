package com.example.ptsolusitigabersama.data.remote


import com.example.ptsolusitigabersama.data.model.Device
import retrofit2.http.GET

interface DeviceApiService {
    @GET("/devices")
    suspend fun getDevices(): List<Device>
}
