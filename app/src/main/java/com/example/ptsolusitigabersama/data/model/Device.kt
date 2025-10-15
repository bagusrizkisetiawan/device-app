package com.example.ptsolusitigabersama.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import kotlinx.serialization.Serializable

@Entity(tableName = "devices")
@Serializable
@TypeConverters(Converters::class)
data class Device(
    @PrimaryKey val id: Int,
    val name: String,
    val type: DeviceType,
    val status: DeviceStatus,
    val ip: String,
    val location_name: String,
    val location: Location,
    val last_seen: String,
    val vendor: String,
    val model: String,
    val battery: Int?,
    val notes: String? = null,
    val isFavorite: Boolean = false
)

@Serializable
data class Location(
    val lat: Double,
    val lng: Double
)

@Serializable
enum class DeviceType {
    camera, drone, repeater
}

@Serializable
enum class DeviceStatus {
    online, offline
}


// Converter untuk Room Database
class Converters {
    // Location
    @TypeConverter
    fun fromLocation(location: Location): String {
        return "${location.lat},${location.lng}"
    }

    @TypeConverter
    fun toLocation(value: String): Location {
        val parts = value.split(",")
        return Location(parts[0].toDouble(), parts[1].toDouble())
    }

    // DeviceType
    @TypeConverter
    fun fromDeviceType(type: DeviceType): String {
        return type.name
    }

    @TypeConverter
    fun toDeviceType(value: String): DeviceType {
        return DeviceType.valueOf(value)
    }

    // DeviceStatus
    @TypeConverter
    fun fromDeviceStatus(status: DeviceStatus): String {
        return status.name
    }

    @TypeConverter
    fun toDeviceStatus(value: String): DeviceStatus {
        return DeviceStatus.valueOf(value)
    }
}