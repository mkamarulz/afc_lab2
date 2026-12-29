package com.example.data.local

import com.example.model.FareType

/**
 * Sample teaching seed dataset for 10 Putrajaya Line (PY) stations.
 *
 * IMPORTANT: All fare values generated here are **sample teaching data, not official fares**.
 * Monetary amounts are stored strictly as integer sen (100 sen = RM 1.00).
 * Only canonical pairs (origin.sequenceOrder < destination.sequenceOrder) are stored so that
 * reversed-direction lookups are explicitly handled by FareCalculator.
 */
object SeedData {

    const val SAMPLE_DATA_DISCLAIMER =
        "Sample teaching data only — not official Putrajaya Line fares."

    val stations: List<Station> = listOf(
        Station(code = "PY01", name = "Kwasa Damansara", sequenceOrder = 0, area = "Sungai Buloh"),
        Station(code = "PY04", name = "Sungai Buloh", sequenceOrder = 1, area = "Sungai Buloh"),
        Station(code = "PY09", name = "Sri Damansara Sentral", sequenceOrder = 2, area = "Sri Damansara"),
        Station(code = "PY13", name = "Kampung Batu", sequenceOrder = 3, area = "Kuala Lumpur North"),
        Station(code = "PY17", name = "Titiwangsa", sequenceOrder = 4, area = "City Centre"),
        Station(code = "PY20", name = "Ampang Park", sequenceOrder = 5, area = "City Centre"),
        Station(code = "PY21", name = "Persiaran KLCC", sequenceOrder = 6, area = "KLCC"),
        Station(code = "PY23", name = "Tun Razak Exchange", sequenceOrder = 7, area = "TRX"),
        Station(code = "PY24", name = "Chan Sow Lin", sequenceOrder = 8, area = "Cheras"),
        Station(code = "PY41", name = "Putrajaya Sentral", sequenceOrder = 9, area = "Putrajaya"),
    )

    val fares: List<Fare> by lazy { buildSampleTeachingFares(stations) }

    private fun buildSampleTeachingFares(stationList: List<Station>): List<Fare> {
        val result = mutableListOf<Fare>()
        for (i in stationList.indices) {
            for (j in i + 1 until stationList.size) {
                val origin = stationList[i]
                val destination = stationList[j]
                val stopDistance = destination.sequenceOrder - origin.sequenceOrder

                // Pure integer sen formulas for deterministic classroom teaching data:
                // Cash token: 120 sen base + 50 sen per additional stop step.
                val cashTokenSen = 120 + (stopDistance - 1) * 50
                // Stored-value card: 110 sen base + 40 sen per additional stop step.
                val storedValueSen = 110 + (stopDistance - 1) * 40
                // Concession: 50% of cash token, rounded to nearest 10 sen in integer arithmetic.
                val concessionSen = ((cashTokenSen + 10) / 20) * 10

                result.add(
                    Fare(
                        originCode = origin.code,
                        destinationCode = destination.code,
                        fareType = FareType.CASH_TOKEN,
                        amountSen = cashTokenSen,
                        isSampleTeachingData = true,
                    ),
                )
                result.add(
                    Fare(
                        originCode = origin.code,
                        destinationCode = destination.code,
                        fareType = FareType.STORED_VALUE_CARD,
                        amountSen = storedValueSen,
                        isSampleTeachingData = true,
                    ),
                )
                result.add(
                    Fare(
                        originCode = origin.code,
                        destinationCode = destination.code,
                        fareType = FareType.CONCESSION,
                        amountSen = concessionSen,
                        isSampleTeachingData = true,
                    ),
                )
            }
        }
        return result
    }
}
