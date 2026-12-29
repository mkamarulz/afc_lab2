package com.example.domain

import kotlin.math.abs

/**
 * Formats integer sen values into Malaysian Ringgit (RM) strings using exact integer math.
 * Avoids floating-point rounding drift completely (100 sen = RM 1.00).
 */
object MoneyFormatter {
    fun formatSenAsRm(amountSen: Int): String {
        val sign = if (amountSen < 0) "-" else ""
        val absSen = abs(amountSen.toLong())
        val ringgit = absSen / 100L
        val senRemainder = absSen % 100L
        val senPadded = senRemainder.toString().padStart(2, '0')
        return "${sign}RM $ringgit.$senPadded"
    }
}
