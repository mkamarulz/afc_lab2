package com.example.data.repository

import com.example.data.local.Fare
import com.example.data.local.FareDao
import com.example.data.local.SeedData
import com.example.data.local.Station
import com.example.data.local.StationDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * Repository abstracting Room DAO access for stations and sample teaching fares.
 */
class FareRepository(
    private val stationDao: StationDao,
    private val fareDao: FareDao,
) {
    val stations: Flow<List<Station>> = stationDao.getAllStations()
    val fares: Flow<List<Fare>> = fareDao.getAllFares()

    /**
     * Ensures the local database contains the teaching seed dataset.
     * Safe to call repeatedly — only inserts when either table is empty.
     */
    suspend fun ensureSeeded() {
        withContext(Dispatchers.IO) {
            if (stationDao.countStations() < SeedData.stations.size) {
                stationDao.insertAll(SeedData.stations)
            }
            if (fareDao.countFares() < SeedData.fares.size) {
                fareDao.insertAll(SeedData.fares)
            }
        }
    }
}
