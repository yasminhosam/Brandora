package com.yasminhosam.brandora.feature.settings.presentation

import com.yasminhosam.brandora.core.base.UiEffect
import com.yasminhosam.brandora.core.base.UiEvent
import com.yasminhosam.brandora.core.base.UiState
import com.yasminhosam.brandora.feature.settings.domain.model.AppLanguage
import com.yasminhosam.brandora.feature.settings.domain.model.BusinessSettings
import com.yasminhosam.brandora.feature.settings.domain.model.Faq
import com.yasminhosam.brandora.feature.settings.domain.model.SettingsLimits
import com.yasminhosam.brandora.feature.settings.domain.model.SettingsRules
import com.yasminhosam.brandora.feature.settings.domain.model.ThemeMode

sealed interface SettingsEvent : UiEvent {
    data object Refresh : SettingsEvent
    data object RetryBusinessClicked : SettingsEvent
    data object RetryFaqsClicked : SettingsEvent
    data class AcceptsCashToggled(val value: Boolean) : SettingsEvent
    data class AcceptsOnlinePaymentToggled(val value: Boolean) : SettingsEvent
    data class DeliveryEnabledToggled(val value: Boolean) : SettingsEvent
    data class PickupEnabledToggled(val value: Boolean) : SettingsEvent
    data class DeliveryFeeChanged(val fee: String) : SettingsEvent
    data class ReturnPolicyChanged(val policy: String) : SettingsEvent
    data class PaymentNotesChanged(val notes: String) : SettingsEvent
    data class DeliveryNotesChanged(val notes: String) : SettingsEvent
    data class ThemeModeChanged(val mode: ThemeMode) : SettingsEvent
    data class LanguageChanged(val language: AppLanguage) : SettingsEvent
    data object SaveSettingsClicked : SettingsEvent
    data object LoadMoreFaqsClicked : SettingsEvent
    data object AddFaqClicked : SettingsEvent
    data class EditFaqClicked(val faq: Faq) : SettingsEvent
    data class FaqActiveToggled(val faq: Faq, val isActive: Boolean) : SettingsEvent
    data class DeleteFaqClicked(val faq: Faq) : SettingsEvent
    data object ConfirmDeleteFaqClicked : SettingsEvent
    data object DismissFaqDialog : SettingsEvent
    data class SaveFaqClicked(
        val question: String,
        val answer: String,
        val isActive: Boolean
    ) : SettingsEvent
    data object LogoutClicked : SettingsEvent
    data object ConfirmLogoutClicked : SettingsEvent
    data object DismissLogoutDialog : SettingsEvent
}

data class SettingsUiState(
    val acceptsCash: Boolean = false,
    val acceptsOnlinePayment: Boolean = false,
    val deliveryEnabled: Boolean = false,
    val pickupEnabled: Boolean = false,
    val deliveryFee: String = "",
    val returnPolicy: String = "",
    val paymentNotes: String = "",
    val deliveryNotes: String = "",
    val settings: BusinessSettings? = null,
    val faqs: List<Faq> = emptyList(),
    val faqTotalCount: Int = 0,
    val faqHasMore: Boolean = false,
    val faqOffset: Int = 0,
    val isLoadingBusiness: Boolean = true,
    val businessErrorRes: Int? = null,
    val isRefreshing: Boolean = false,
    val isSavingSettings: Boolean = false,
    val isLoadingFaqs: Boolean = true,
    val faqErrorRes: Int? = null,
    val isFaqsLoading: Boolean = false,
    val isSavingFaq: Boolean = false,
    val isDeletingFaq: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.SYSTEM,
    val showAddFaqDialog: Boolean = false,
    val editingFaq: Faq? = null,
    val deletingFaq: Faq? = null,
    val showLogoutConfirmDialog: Boolean = false,
    val isLoggingOut: Boolean = false
) : UiState {
    val hasBusinessChanges: Boolean
        get() {
            val original = settings ?: return false
            return acceptsCash != original.acceptsCash ||
                acceptsOnlinePayment != original.acceptsOnlinePayment ||
                deliveryEnabled != original.deliveryEnabled ||
                pickupEnabled != original.pickupEnabled ||
                deliveryFee != (original.deliveryFee ?: "") ||
                returnPolicy != (original.returnPolicy ?: "") ||
                paymentNotes != (original.paymentNotes ?: "") ||
                deliveryNotes != (original.deliveryNotes ?: "")
        }

    val isDeliveryFeeValid: Boolean
        get() = SettingsRules.isValidDeliveryFee(deliveryFee)

    val areBusinessTextsValid: Boolean
        get() = returnPolicy.length <= SettingsLimits.POLICY &&
            paymentNotes.length <= SettingsLimits.NOTES &&
            deliveryNotes.length <= SettingsLimits.NOTES

    val isBusinessValid: Boolean
        get() = isDeliveryFeeValid && areBusinessTextsValid

    val isSaveSettingsEnabled: Boolean
        get() = settings != null &&
            !isLoadingBusiness &&
            !isSavingSettings &&
            !isRefreshing &&
            hasBusinessChanges &&
            isBusinessValid
}

sealed interface SettingsEffect : UiEffect {
    data class ShowMessage(val messageRes: Int) : SettingsEffect
    data object LoggedOut : SettingsEffect
    data object LanguageChanged : SettingsEffect
}
