package com.yasminhosam.brandora.feature.settings.domain.model

import com.yasminhosam.brandora.core.model.PatchField

data class BusinessSettings(
    val acceptsCash: Boolean,
    val acceptsOnlinePayment: Boolean,
    val deliveryEnabled: Boolean,
    val pickupEnabled: Boolean,
    val returnPolicy: String? = null,
    val paymentNotes: String? = null,
    val deliveryNotes: String? = null,
    val deliveryFee: String? = null
)

data class UpdateSettingsInput(
    val acceptsCash: Boolean? = null,
    val acceptsOnlinePayment: Boolean? = null,
    val deliveryEnabled: Boolean? = null,
    val pickupEnabled: Boolean? = null,
    val returnPolicy: PatchField<String> = PatchField.Unchanged,
    val paymentNotes: PatchField<String> = PatchField.Unchanged,
    val deliveryNotes: PatchField<String> = PatchField.Unchanged,
    val deliveryFee: PatchField<String> = PatchField.Unchanged
)

data class Faq(
    val id: String,
    val question: String,
    val answer: String,
    val position: Int = 0,
    val isActive: Boolean = true
)

data class CreateFaqInput(
    val question: String,
    val answer: String,
    val position: Int? = null,
    val isActive: Boolean = true
)

data class UpdateFaqInput(
    val question: String? = null,
    val answer: String? = null,
    val position: Int? = null,
    val isActive: Boolean? = null
)

data class FaqPage(
    val items: List<Faq>,
    val totalCount: Int,
    val hasMore: Boolean,
    val nextOffset: Int?
)
