package com.yasminhosam.brandora.feature.settings.data.remote

import com.yasminhosam.brandora.core.model.PatchField
import com.yasminhosam.brandora.feature.settings.domain.model.UpdateSettingsInput
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsDtoJsonTest {

    @Test
    fun `clear fields are explicit nulls and unchanged fields are omitted`() {
        val json = UpdateSettingsInput(
            acceptsCash = true,
            returnPolicy = PatchField.Clear,
            deliveryFee = PatchField.Set("0.00")
        ).toJsonObject()

        assertEquals(JsonNull, json["returnPolicy"])
        assertEquals("0.00", json["deliveryFee"]?.jsonPrimitive?.content)
        assertTrue(json["acceptsCash"]!!.jsonPrimitive.content.toBoolean())
        assertFalse(json.containsKey("paymentNotes"))
        assertFalse(json.containsKey("deliveryNotes"))
        assertFalse(json.containsKey("pickupEnabled"))
    }
}
