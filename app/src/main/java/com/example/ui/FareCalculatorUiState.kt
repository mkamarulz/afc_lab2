package com.example.ui

import com.example.data.local.Station
import com.example.domain.FareCalculationResult
import com.example.model.FareType

/**
 * Compact display row grouping the three sample teaching fare types for one station pair.
 */
data class SampleFareRow(
    val origin: Station,
    val destination: Station,
    val cashTokenSen: Int,
    val storedValueSen: Int,
    val concessionSen: Int,
    val isSampleTeachingData: Boolean,
)

/**
 * Sealed UI state exposed by [FareCalculatorViewModel].
 */
sealed interface FareCalculatorUiState {
    data object Loading : FareCalculatorUiState

    data class Ready(
        val stations: List<Station>,
        val originCode: String,
        val destinationCode: String,
        val selectedFareType: FareType,
        val result: FareCalculationResult,
        val comparisonResults: List<FareCalculationResult>,
        val sampleFareRows: List<SampleFareRow>,
        val isFareTableSheetVisible: Boolean = false,
        val tableFilterStationCode: String? = null,
    ) : FareCalculatorUiState

    data class Error(val message: String) : FareCalculatorUiState
}
