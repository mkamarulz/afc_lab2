package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.example.model.FareType

/**
 * Room entity representing a single sample teaching fare between two stations.
 * Money is stored strictly as integer sen (1 RM = 100 sen) to avoid floating-point errors.
 * Every seeded row is explicitly flagged with [isSampleTeachingData] = true.
 */
@Entity(
    tableName = "fares",
    primaryKeys = ["origin_code", "destination_code", "fare_type"],
    foreignKeys = [
        ForeignKey(
            entity = Station::class,
            parentColumns = ["code"],
            childColumns = ["origin_code"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = Station::class,
            parentColumns = ["code"],
            childColumns = ["destination_code"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["origin_code"]),
        Index(value = ["destination_code"]),
    ],
)
data class Fare(
    @ColumnInfo(name = "origin_code")
    val originCode: String,
    @ColumnInfo(name = "destination_code")
    val destinationCode: String,
    @ColumnInfo(name = "fare_type")
    val fareType: FareType,
    @ColumnInfo(name = "amount_sen")
    val amountSen: Int,
    @ColumnInfo(name = "is_sample_teaching_data")
    val isSampleTeachingData: Boolean = true,
)
