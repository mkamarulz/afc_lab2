package com.example

import com.example.data.local.Fare
import com.example.data.local.SeedData
import com.example.data.local.Station
import com.example.domain.FareCalculationResult
import com.example.domain.FareCalculator
import com.example.domain.MoneyFormatter
import com.example.model.FareType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FareCalculatorTest {

    private lateinit var calculator: FareCalculator

    @Before
    fun setUp() {
        calculator = FareCalculator(
            stations = SeedData.stations,
            fares = SeedData.fares,
        )
    }

    @Test
    fun normalJourney_returnsExpectedSampleFaresForAllFareTypes() {
        val cashToken = calculator.calculate("PY01", "PY41", FareType.CASH_TOKEN)
        val storedValue = calculator.calculate("PY01", "PY41", FareType.STORED_VALUE_CARD)
        val concession = calculator.calculate("PY01", "PY41", FareType.CONCESSION)

        assertTrue(cashToken is FareCalculationResult.Success)
        assertTrue(storedValue is FareCalculationResult.Success)
        assertTrue(concession is FareCalculationResult.Success)

        cashToken as FareCalculationResult.Success
        storedValue as FareCalculationResult.Success
        concession as FareCalculationResult.Success

        assertEquals(520, cashToken.amountSen)
        assertEquals("RM 5.20", cashToken.formattedRm)
        assertEquals(9, cashToken.stopsCount)
        assertFalse(cashToken.isReversedLookup)
        assertTrue(cashToken.isSampleTeachingData)

        assertEquals(430, storedValue.amountSen)
        assertEquals("RM 4.30", storedValue.formattedRm)
        assertFalse(storedValue.isReversedLookup)
        assertTrue(storedValue.isSampleTeachingData)

        assertEquals(260, concession.amountSen)
        assertEquals("RM 2.60", concession.formattedRm)
        assertFalse(concession.isReversedLookup)
        assertTrue(concession.isSampleTeachingData)
    }

    @Test
    fun reversedJourney_matchesForwardFareAndFlagsReversedLookup() {
        for (fareType in FareType.entries) {
            val forward = calculator.calculate("PY04", "PY23", fareType)
            val reversed = calculator.calculate("PY23", "PY04", fareType)

            assertTrue(forward is FareCalculationResult.Success)
            assertTrue(reversed is FareCalculationResult.Success)

            forward as FareCalculationResult.Success
            reversed as FareCalculationResult.Success

            assertFalse(forward.isReversedLookup)
            assertTrue(reversed.isReversedLookup)
            assertEquals(forward.amountSen, reversed.amountSen)
            assertEquals(forward.formattedRm, reversed.formattedRm)
            assertEquals(forward.stopsCount, reversed.stopsCount)
            assertTrue(reversed.isSampleTeachingData)
        }
    }

    @Test
    fun sameStation_returnsZeroSenSameStationResult() {
        for (fareType in FareType.entries) {
            val result = calculator.calculate("PY23", "PY23", fareType)

            assertTrue(result is FareCalculationResult.SameStation)
            result as FareCalculationResult.SameStation
            assertEquals("PY23", result.station.code)
            assertEquals(0, result.amountSen)
            assertEquals("RM 0.00", result.formattedRm)
            assertTrue(result.isSampleTeachingData)
        }
    }

    @Test
    fun unknownOrigin_returnsUnknownStationResult() {
        val result = calculator.calculate("PY99", "PY23", FareType.CASH_TOKEN)

        assertTrue(result is FareCalculationResult.UnknownStation)
        result as FareCalculationResult.UnknownStation
        assertEquals(listOf("PY99"), result.unknownCodes)
    }

    @Test
    fun unknownDestination_returnsUnknownStationResult() {
        val result = calculator.calculate("PY01", "XX00", FareType.STORED_VALUE_CARD)

        assertTrue(result is FareCalculationResult.UnknownStation)
        result as FareCalculationResult.UnknownStation
        assertEquals(listOf("XX00"), result.unknownCodes)
    }

    @Test
    fun bothStationsUnknown_listsBothCodes() {
        val result = calculator.calculate("UNKNOWN_A", "UNKNOWN_B", FareType.CONCESSION)

        assertTrue(result is FareCalculationResult.UnknownStation)
        result as FareCalculationResult.UnknownStation
        assertEquals(listOf("UNKNOWN_A", "UNKNOWN_B"), result.unknownCodes)
    }

    @Test
    fun blankStationCodes_areReportedAsUnknown() {
        val result = calculator.calculate("  ", "PY01", FareType.CASH_TOKEN)

        assertTrue(result is FareCalculationResult.UnknownStation)
        result as FareCalculationResult.UnknownStation
        assertEquals(listOf("<empty>"), result.unknownCodes)
    }

    @Test
    fun stationCodesAreTrimmedAndCaseInsensitive() {
        val result = calculator.calculate("  py01 ", "py17", FareType.STORED_VALUE_CARD)

        assertTrue(result is FareCalculationResult.Success)
        result as FareCalculationResult.Success
        assertEquals("PY01", result.origin.code)
        assertEquals("PY17", result.destination.code)
        assertEquals(230, result.amountSen)
        assertEquals("RM 2.30", result.formattedRm)
    }

    @Test
    fun missingFareRow_returnsFareNotFound() {
        val customCalculator = FareCalculator(
            stations = listOf(
                Station("PY01", "Kwasa Damansara", 0, "Sungai Buloh"),
                Station("PY04", "Sungai Buloh", 1, "Sungai Buloh"),
            ),
            fares = listOf(
                Fare("PY01", "PY04", FareType.CASH_TOKEN, 120, isSampleTeachingData = true),
            ),
        )

        val result = customCalculator.calculate("PY01", "PY04", FareType.CONCESSION)
        assertTrue(result is FareCalculationResult.FareNotFound)
    }

    @Test
    fun calculateAllTypes_returnsAllThreeCategoriesInOrder() {
        val results = calculator.calculateAllTypes("PY01", "PY04")

        assertEquals(3, results.size)
        assertEquals(
            listOf(FareType.CASH_TOKEN, FareType.STORED_VALUE_CARD, FareType.CONCESSION),
            results.map { (it as FareCalculationResult.Success).fareType },
        )
    }

    @Test
    fun seedData_meetsMinimumStationsAndMarksAllFaresAsSampleTeachingData() {
        assertTrue("Expected at least 8 Putrajaya Line stations", SeedData.stations.size >= 8)
        assertTrue(SeedData.fares.isNotEmpty())
        assertTrue(
            "Every fare row must be marked as sample teaching data",
            SeedData.fares.all { it.isSampleTeachingData },
        )
        assertTrue(
            "All fare amounts must be positive integer sen",
            SeedData.fares.all { it.amountSen > 0 },
        )
    }

    @Test
    fun moneyFormatter_formatsIntegerSenWithoutFloatingPointDrift() {
        assertEquals("RM 0.00", MoneyFormatter.formatSenAsRm(0))
        assertEquals("RM 0.05", MoneyFormatter.formatSenAsRm(5))
        assertEquals("RM 0.80", MoneyFormatter.formatSenAsRm(80))
        assertEquals("RM 1.20", MoneyFormatter.formatSenAsRm(120))
        assertEquals("RM 4.30", MoneyFormatter.formatSenAsRm(430))
        assertEquals("RM 12.99", MoneyFormatter.formatSenAsRm(1299))
        assertEquals("-RM 1.05", MoneyFormatter.formatSenAsRm(-105))
    }
}
