package com.example.model

/**
 * Fare categories supported by the PY Fare Calculator teaching model.
 */
enum class FareType(val storageKey: String, val displayLabel: String) {
    CASH_TOKEN(storageKey = "CASH_TOKEN", displayLabel = "Cash Token"),
    STORED_VALUE_CARD(storageKey = "STORED_VALUE_CARD", displayLabel = "Stored-Value Card"),
    CONCESSION(storageKey = "CONCESSION", displayLabel = "Concession");

    companion object {
        fun fromStorageKey(key: String): FareType =
            entries.firstOrNull { it.storageKey == key }
                ?: error("Unknown FareType storage key: $key")
    }
}
