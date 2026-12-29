package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing a Putrajaya Line (PY) station in the sample teaching dataset.
 */
@Entity(tableName = "stations")
data class Station(
    @PrimaryKey
    @ColumnInfo(name = "code")
    val code: String,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "sequence_order")
    val sequenceOrder: Int,
    @ColumnInfo(name = "area")
    val area: String,
)
