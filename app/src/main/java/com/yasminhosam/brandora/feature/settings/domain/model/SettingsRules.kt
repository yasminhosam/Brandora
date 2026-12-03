package com.yasminhosam.brandora.feature.settings.domain.model

import java.math.BigDecimal
import java.math.RoundingMode

/** Field limits used by the app. Policy/notes use 5,000 because the current contract does not expose tighter bounds. */
object SettingsLimits {
    const val DELIVERY_FEE = 13 // 10 integer digits + '.' + 2 decimals
    const val POLICY = 5_000
    const val NOTES = 5_000
    const val FAQ_QUESTION = 300
    const val FAQ_ANSWER = 3_000
    const val FAQ_POSITION_MAX = 10_000
}

object SettingsRules {
    private val deliveryFeePattern = Regex("^\\d{1,10}(\\.\\d{1,2})?$")

    /** Empty is valid and means "unspecified". */
    fun isValidDeliveryFee(raw: String): Boolean =
        raw.isBlank() || deliveryFeePattern.matches(raw.trim())

    /**
     * Normalizes a valid fee to two decimals ("0" -> "0.00", "12.5" -> "12.50").
     * Call only after [isValidDeliveryFee] accepted the input.
     */
    fun normalizeDeliveryFee(raw: String): String =
        BigDecimal(raw.trim()).setScale(2, RoundingMode.UNNECESSARY).toPlainString()

    fun faqPosition(totalCount: Int): Int = totalCount.coerceIn(0, SettingsLimits.FAQ_POSITION_MAX)
}
