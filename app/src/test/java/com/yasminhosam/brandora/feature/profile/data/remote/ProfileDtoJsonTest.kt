package com.yasminhosam.brandora.feature.profile.data.remote

import com.yasminhosam.brandora.core.model.PatchField
import com.yasminhosam.brandora.feature.profile.domain.model.UpdateProfileInput
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ProfileDtoJsonTest {

    @Test
    fun `clear fields are explicit nulls and unchanged fields are omitted`() {
        val json = UpdateProfileInput(
            name = PatchField.Set("New name"),
            phone = PatchField.Clear
        ).toJsonObject()

        assertEquals("New name", json["name"]?.jsonPrimitive?.content)
        assertEquals(JsonNull, json["phone"])
        assertFalse(json.containsKey("category"))
        assertFalse(json.containsKey("address"))
        assertFalse(json.containsKey("description"))
    }
}
