package com.yasminhosam.brandora.feature.orders.domain.model

/** Limits enforced by the orders backend, shared by the create/edit form and dialogs. */
object OrderRules {
    const val MAX_LINES = 50
    const val MIN_QUANTITY = 1
    const val MAX_QUANTITY = 100
    const val MAX_NOTES = 500
    const val MAX_REJECT_REASON = 500
    const val MAX_CANCEL_REASON = 500

    /**
     * Nonnegative decimal string: at most 10 integer digits and at most 2 fractional digits.
     * An empty field means the catalog price and is handled by the caller before validation.
     */
    private val CUSTOM_PRICE_REGEX = Regex("""^\d{1,10}(\.\d{1,2})?$""")

    fun isValidCustomPrice(value: String): Boolean = CUSTOM_PRICE_REGEX.matches(value)
}
