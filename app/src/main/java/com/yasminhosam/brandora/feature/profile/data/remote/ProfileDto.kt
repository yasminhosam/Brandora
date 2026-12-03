package com.yasminhosam.brandora.feature.profile.data.remote

import com.yasminhosam.brandora.core.model.PatchField
import com.yasminhosam.brandora.feature.business.data.remote.BusinessProfileDto
import com.yasminhosam.brandora.feature.profile.domain.model.BusinessProfileDetail
import com.yasminhosam.brandora.feature.profile.domain.model.LogoResult
import com.yasminhosam.brandora.feature.profile.domain.model.UpdateProfileInput
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Serializable
internal data class LogoResponseDto(
    val logoUrl: String? = null,
    val cleanupPending: Boolean? = null
)

internal fun BusinessProfileDto.toProfileDetail(): BusinessProfileDetail =
    BusinessProfileDetail(
        id = id,
        name = name,
        description = description,
        category = category,
        phone = phone,
        address = address,
        logoUrl = logoUrl
    )

internal fun LogoResponseDto.toDomain(): LogoResult =
    LogoResult(
        logoUrl = logoUrl
    )

/** Only changed fields are emitted; [PatchField.Clear] becomes an explicit JSON null. */
internal fun UpdateProfileInput.toJsonObject(): JsonObject = buildJsonObject {
    putPatch("name", name)
    putPatch("description", description)
    putPatch("category", category)
    putPatch("phone", phone)
    putPatch("address", address)
}

private fun kotlinx.serialization.json.JsonObjectBuilder.putPatch(
    name: String,
    field: PatchField<String>,
) {
    when (field) {
        PatchField.Unchanged -> Unit
        PatchField.Clear -> put(name, JsonNull)
        is PatchField.Set -> put(name, field.value)
    }
}
