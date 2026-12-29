package com.example

import android.content.Context
import com.example.data.local.PyFareDatabase
import com.example.data.repository.FareRepository

/**
 * Simple manual dependency injection container for the application.
 */
class AppContainer(context: Context) {
    private val database: PyFareDatabase by lazy {
        PyFareDatabase.getInstance(context)
    }

    val fareRepository: FareRepository by lazy {
        FareRepository(
            stationDao = database.stationDao(),
            fareDao = database.fareDao(),
        )
    }
}
