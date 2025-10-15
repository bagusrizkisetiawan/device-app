package com.example.ptsolusitigabersama.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {
    // Untuk emulator
    private const val BASE_URL_EMULATOR = "http://10.0.2.2:3001/"
    private const val BASE_URL_DEVICE = "http://192.168.1.11:3001/"

    val api: DeviceApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL_DEVICE)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(DeviceApiService::class.java)
    }
}