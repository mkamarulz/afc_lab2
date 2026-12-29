package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FareDao {
    @Query("SELECT * FROM fares ORDER BY origin_code ASC, destination_code ASC, fare_type ASC")
    fun getAllFares(): Flow<List<Fare>>

    @Query("SELECT COUNT(*) FROM fares")
    suspend fun countFares(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(fares: List<Fare>)
}
