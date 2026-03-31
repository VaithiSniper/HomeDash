package com.example.homedash.data.db

import androidx.room.TypeConverter
import com.example.homedash.data.model.ServiceType

class Converters {
    @TypeConverter
    fun fromServiceType(value: ServiceType): String = value.name

    @TypeConverter
    fun toServiceType(value: String): ServiceType = ServiceType.valueOf(value)
}

