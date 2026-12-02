package com.yasminhosam.brandora.feature.orders.presentation.form

import com.yasminhosam.brandora.core.base.UiEffect
import com.yasminhosam.brandora.core.base.UiEvent
import com.yasminhosam.brandora.core.base.UiState
import com.yasminhosam.brandora.feature.inbox.domain.model.OrderSuggestionWarning
import com.yasminhosam.brandora.feature.orders.domain.model.OrderRules
import com.yasminhosam.brandora.feature.products.domain.model.Product
import com.yasminhosam.brandora.feature.products.domain.model.Variant

/** A line already added to the draft order; one entry per variant. */
data class OrderFormLine(
    val productId: String,
    val variantId: String,
    val productName: String,
    val variantLabel: String,
    val catalogUnitPrice: String,
    val customPrice: String = "",
    val quantity: Int,
    /** Warnings carried by an AI order suggestion; empty for manually added lines. */
    val warnings: List<OrderSuggestionWarning> = emptyList(),
    val available: Boolean = true
) {
    val effectiveUnitPrice: String get() = customPrice.ifBlank { catalogUnitPrice }

    val hasCustomPrice: Boolean get() = customPrice.isNotBlank()

    val customPriceInvalid: Boolean
        get() = customPrice.isNotBlank() && !OrderRules.isValidCustomPrice(customPrice)
}

sealed interface OrderFormEvent : UiEvent {
    data object RetryOrder : OrderFormEvent
    data object RetryProducts : OrderFormEvent
    data class ProductSelected(val productId: String) : OrderFormEvent
    data object BackToProducts : OrderFormEvent
    data object RetryVariants : OrderFormEvent
    data class AddVariant(val variantId: String) : OrderFormEvent
    data class IncrementLine(val variantId: String) : OrderFormEvent
    data class DecrementLine(val variantId: String) : OrderFormEvent
    data class RemoveLine(val variantId: String) : OrderFormEvent
    data class CustomPriceChanged(val variantId: String, val price: String) : OrderFormEvent
    data class NotesChanged(val notes: String) : OrderFormEvent
    data object SubmitClicked : OrderFormEvent
}

data class OrderFormUiState(
    val products: List<Product> = emptyList(),
    val isLoadingProducts: Boolean = true,
    val productsErrorRes: Int? = null,
    val selectedProduct: Product? = null,
    val variants: List<Variant> = emptyList(),
    val isLoadingVariants: Boolean = false,
    val variantsErrorRes: Int? = null,
    val lines: List<OrderFormLine> = emptyList(),
    val notes: String = "",
    val isEditMode: Boolean = false,
    val isLoadingOrder: Boolean = false,
    val orderLoadErrorRes: Int? = null,
    val orderVersion: Int = 1,
    /** False when a reload finds the order no longer PENDING_APPROVAL. */
    val canEditOrder: Boolean = true,
    /** Informational only: never applied to a price. */
    val suggestionDiscountRequest: String? = null,
    val isSubmitting: Boolean = false,
    val submitErrorRes: Int? = null
) : UiState {
    val canAddLine: Boolean get() = lines.size < OrderRules.MAX_LINES
    val hasInvalidCustomPrice: Boolean get() = lines.any { it.customPriceInvalid }
    val canSubmit: Boolean
        get() = lines.isNotEmpty() &&
            !isSubmitting &&
            !isLoadingOrder &&
            (!isEditMode || canEditOrder) &&
            !hasInvalidCustomPrice
    val notesTooLong: Boolean get() = notes.length > OrderRules.MAX_NOTES
}

sealed interface OrderFormEffect : UiEffect {
    data class OrderCreated(val orderId: String) : OrderFormEffect
    data class OrderUpdated(val orderId: String) : OrderFormEffect
}
