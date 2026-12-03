package com.yasminhosam.brandora.feature.settings.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsRulesTest {

    @Test
    fun `empty fee means unspecified`() {
        assertTrue(SettingsRules.isValidDeliveryFee(""))
        assertTrue(SettingsRules.isValidDeliveryFee("   "))
    }

    @Test
    fun `zero is a valid free delivery fee`() {
        assertTrue(SettingsRules.isValidDeliveryFee("0"))
        assertTrue(SettingsRules.isValidDeliveryFee("0.00"))
    }

    @Test
    fun `fee accepts up to two decimals and rejects more`() {
        assertTrue(SettingsRules.isValidDeliveryFee("35"))
        assertTrue(SettingsRules.isValidDeliveryFee("35.5"))
        assertTrue(SettingsRules.isValidDeliveryFee("35.50"))
        assertFalse(SettingsRules.isValidDeliveryFee("35.500"))
        assertFalse(SettingsRules.isValidDeliveryFee("35."))
        assertFalse(SettingsRules.isValidDeliveryFee(".5"))
    }

    @Test
    fun `fee rejects negatives and non-numeric values`() {
        assertFalse(SettingsRules.isValidDeliveryFee("-1"))
        assertFalse(SettingsRules.isValidDeliveryFee("1e3"))
        assertFalse(SettingsRules.isValidDeliveryFee("abc"))
    }

    @Test
    fun `fee is normalized to two decimals`() {
        assertEquals("35.00", SettingsRules.normalizeDeliveryFee("35"))
        assertEquals("35.50", SettingsRules.normalizeDeliveryFee("35.5"))
        assertEquals("0.00", SettingsRules.normalizeDeliveryFee("0"))
    }

    @Test
    fun `new FAQ position appends at the total and is capped`() {
        assertEquals(5, SettingsRules.faqPosition(5))
        assertEquals(10_000, SettingsRules.faqPosition(10_001))
        assertEquals(0, SettingsRules.faqPosition(-1))
    }
}
