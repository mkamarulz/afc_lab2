package com.example.data.local

import androidx.room.TypeConverter
import com.example.model.FareType

class Converters {
    @TypeConverter
    fun fromFareType(fareType: FareType): String = fareType.storageKey

    @TypeConverter
    fun toFareType(storageKey: String): FareType = FareType.fromStorageKey(storageKey)
}
