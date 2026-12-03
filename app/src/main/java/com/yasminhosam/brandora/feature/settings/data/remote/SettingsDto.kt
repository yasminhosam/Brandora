package com.yasminhosam.brandora.feature.settings.data.remote

import com.yasminhosam.brandora.core.model.PatchField
import com.yasminhosam.brandora.core.network.dto.PaginationDto
import com.yasminhosam.brandora.feature.settings.domain.model.BusinessSettings
import com.yasminhosam.brandora.feature.settings.domain.model.CreateFaqInput
import com.yasminhosam.brandora.feature.settings.domain.model.Faq
import com.yasminhosam.brandora.feature.settings.domain.model.FaqPage
import com.yasminhosam.brandora.feature.settings.domain.model.UpdateFaqInput
import com.yasminhosam.brandora.feature.settings.domain.model.UpdateSettingsInput
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Serializable
internal data class BusinessSettingsDto(
    val acceptsCash: Boolean = false,
    val acceptsOnlinePayment: Boolean = false,
    val deliveryEnabled: Boolean = false,
    val pickupEnabled: Boolean = false,
    val returnPolicy: String? = null,
    val paymentNotes: String? = null,
    val deliveryNotes: String? = null,
    val deliveryFee: String? = null
)

@Serializable
internal data class FaqDto(
    val id: String,
    val question: String,
    val answer: String,
    val position: Int = 0,
    val isActive: Boolean = true,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
internal data class CreateFaqRequestDto(
    val question: String,
    val answer: String,
    val position: Int? = null,
    val isActive: Boolean? = null
)

@Serializable
internal data class UpdateFaqRequestDto(
    val question: String? = null,
    val answer: String? = null,
    val position: Int? = null,
    val isActive: Boolean? = null
)

@Serializable
internal data class FaqListResponseDto(
    val items: List<FaqDto> = emptyList(),
    val pagination: PaginationDto = PaginationDto()
)

internal fun BusinessSettingsDto.toDomain(): BusinessSettings =
    BusinessSettings(
        acceptsCash = acceptsCash,
        acceptsOnlinePayment = acceptsOnlinePayment,
        deliveryEnabled = deliveryEnabled,
        pickupEnabled = pickupEnabled,
        returnPolicy = returnPolicy,
        paymentNotes = paymentNotes,
        deliveryNotes = deliveryNotes,
        deliveryFee = deliveryFee
    )

/** Only changed fields are emitted; [PatchField.Clear] becomes an explicit JSON null. */
internal fun UpdateSettingsInput.toJsonObject(): JsonObject = buildJsonObject {
    acceptsCash?.let { put("acceptsCash", it) }
    acceptsOnlinePayment?.let { put("acceptsOnlinePayment", it) }
    deliveryEnabled?.let { put("deliveryEnabled", it) }
    pickupEnabled?.let { put("pickupEnabled", it) }
    putPatch("returnPolicy", returnPolicy)
    putPatch("paymentNotes", paymentNotes)
    putPatch("deliveryNotes", deliveryNotes)
    putPatch("deliveryFee", deliveryFee)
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

internal fun FaqDto.toDomain(): Faq =
    Faq(
        id = id,
        question = question,
        answer = answer,
        position = position,
        isActive = isActive
    )

internal fun CreateFaqInput.toDto(): CreateFaqRequestDto =
    CreateFaqRequestDto(
        question = question,
        answer = answer,
        position = position,
        isActive = isActive
    )

internal fun UpdateFaqInput.toDto(): UpdateFaqRequestDto =
    UpdateFaqRequestDto(
        question = question,
        answer = answer,
        position = position,
        isActive = isActive
    )

internal fun FaqListResponseDto.toDomain(): FaqPage =
    FaqPage(
        items = items.map { it.toDomain() },
        totalCount = pagination.totalCount,
        hasMore = pagination.hasMore,
        nextOffset = pagination.nextOffset
    )
