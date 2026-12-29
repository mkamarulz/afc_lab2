package com.example.domain

import com.example.data.local.Fare
import com.example.data.local.Station
import com.example.model.FareType
import kotlin.math.abs

/**
 * Strongly typed result returned by [FareCalculator.calculate].
 */
sealed class FareCalculationResult {
    data class Success(
        val origin: Station,
        val destination: Station,
        val fareType: FareType,
        val amountSen: Int,
        val stopsCount: Int,
        val isReversedLookup: Boolean,
        val isSampleTeachingData: Boolean,
    ) : FareCalculationResult() {
        val formattedRm: String
            get() = MoneyFormatter.formatSenAsRm(amountSen)
    }

    data class SameStation(
        val station: Station,
        val fareType: FareType,
        val amountSen: Int = 0,
        val isSampleTeachingData: Boolean = true,
    ) : FareCalculationResult() {
        val formattedRm: String
            get() = MoneyFormatter.formatSenAsRm(amountSen)
    }

    data class UnknownStation(
        val unknownCodes: List<String>,
    ) : FareCalculationResult()

    data class FareNotFound(
        val origin: Station,
        val destination: Station,
        val fareType: FareType,
    ) : FareCalculationResult()
}

/**
 * Pure domain fare lookup engine completely separated from Android UI and Room APIs.
 *
 * Accepts stations and sample teaching fares (in integer sen) and supports:
 * - Normal directional lookup (origin -> destination)
 * - Reversed lookup (destination -> origin) when only one canonical direction is stored
 * - Same-station journeys (0 sen sample teaching rule)
 * - Unknown-station validation with exact unrecognized code reporting
 */
class FareCalculator(
    stations: List<Station>,
    fares: List<Fare>,
) {
    private data class FareKey(
        val originCode: String,
        val destinationCode: String,
        val fareType: FareType,
    )

    private val stationsByCode: Map<String, Station> =
        stations.associateBy { normalizeCode(it.code) }

    private val faresByKey: Map<FareKey, Fare> =
        fares.associateBy {
            FareKey(
                originCode = normalizeCode(it.originCode),
                destinationCode = normalizeCode(it.destinationCode),
                fareType = it.fareType,
            )
        }

    fun calculate(
        originCode: String,
        destinationCode: String,
        fareType: FareType,
    ): FareCalculationResult {
        val normalizedOrigin = normalizeCode(originCode)
        val normalizedDestination = normalizeCode(destinationCode)

        val origin = stationsByCode[normalizedOrigin]
        val destination = stationsByCode[normalizedDestination]

        if (origin == null || destination == null) {
            val missing = buildList {
                if (origin == null) add(originCode.trim().ifEmpty { "<empty>" })
                if (destination == null && normalizedDestination != normalizedOrigin) {
                    add(destinationCode.trim().ifEmpty { "<empty>" })
                }
            }
            return FareCalculationResult.UnknownStation(unknownCodes = missing)
        }

        if (origin.code == destination.code) {
            return FareCalculationResult.SameStation(
                station = origin,
                fareType = fareType,
                amountSen = 0,
                isSampleTeachingData = true,
            )
        }

        val directKey = FareKey(normalizedOrigin, normalizedDestination, fareType)
        val directFare = faresByKey[directKey]
        if (directFare != null) {
            return FareCalculationResult.Success(
                origin = origin,
                destination = destination,
                fareType = fareType,
                amountSen = directFare.amountSen,
                stopsCount = abs(destination.sequenceOrder - origin.sequenceOrder),
                isReversedLookup = false,
                isSampleTeachingData = directFare.isSampleTeachingData,
            )
        }

        val reversedKey = FareKey(normalizedDestination, normalizedOrigin, fareType)
        val reversedFare = faresByKey[reversedKey]
        if (reversedFare != null) {
            return FareCalculationResult.Success(
                origin = origin,
                destination = destination,
                fareType = fareType,
                amountSen = reversedFare.amountSen,
                stopsCount = abs(destination.sequenceOrder - origin.sequenceOrder),
                isReversedLookup = true,
                isSampleTeachingData = reversedFare.isSampleTeachingData,
            )
        }

        return FareCalculationResult.FareNotFound(
            origin = origin,
            destination = destination,
            fareType = fareType,
        )
    }

    fun calculateAllTypes(
        originCode: String,
        destinationCode: String,
    ): List<FareCalculationResult> =
        FareType.entries.map { fareType ->
            calculate(
                originCode = originCode,
                destinationCode = destinationCode,
                fareType = fareType,
            )
        }

    private fun normalizeCode(code: String): String = code.trim().uppercase()
}
