package com.yasminhosam.brandora.feature.profile.presentation

import com.yasminhosam.brandora.core.base.UiEffect
import com.yasminhosam.brandora.core.base.UiEvent
import com.yasminhosam.brandora.core.base.UiState
import com.yasminhosam.brandora.feature.profile.domain.model.BusinessProfileDetail
import com.yasminhosam.brandora.feature.profile.domain.model.ProfileLimits

sealed interface ProfileEvent : UiEvent {
    data object Refresh : ProfileEvent
    data object RetryClicked : ProfileEvent
    data class NameChanged(val name: String) : ProfileEvent
    data class CategoryChanged(val category: String) : ProfileEvent
    data class PhoneChanged(val phone: String) : ProfileEvent
    data class AddressChanged(val address: String) : ProfileEvent
    data class DescriptionChanged(val description: String) : ProfileEvent
    data class LogoSelected(val uri: String) : ProfileEvent
    data object RemoveLogoClicked : ProfileEvent
    data object SaveClicked : ProfileEvent
}

data class ProfileUiState(
    val profile: BusinessProfileDetail? = null,
    val name: String = "",
    val category: String = "",
    val phone: String = "",
    val address: String = "",
    val description: String = "",
    val logoUrl: String? = null,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isSaving: Boolean = false,
    val isLogoUploading: Boolean = false,
    val errorRes: Int? = null
) : UiState {
    val hasChanges: Boolean
        get() = profile != null && (
            name != profile.name ||
                category != (profile.category ?: "") ||
                phone != (profile.phone ?: "") ||
                address != (profile.address ?: "") ||
                description != (profile.description ?: "")
            )

    val isNameValid: Boolean
        get() = name.trim().length in 1..ProfileLimits.NAME

    val isCategoryValid: Boolean
        get() = category.length <= ProfileLimits.CATEGORY

    val isPhoneValid: Boolean
        get() = phone.length <= ProfileLimits.PHONE

    val isAddressValid: Boolean
        get() = address.length <= ProfileLimits.ADDRESS

    val isDescriptionValid: Boolean
        get() = description.length <= ProfileLimits.DESCRIPTION

    val isFormValid: Boolean
        get() = isNameValid && isCategoryValid && isPhoneValid &&
            isAddressValid && isDescriptionValid

    val isSaveEnabled: Boolean
        get() = !isLoading && !isSaving && !isLogoUploading && !isRefreshing &&
            hasChanges && isFormValid
}

sealed interface ProfileEffect : UiEffect {
    data class ShowMessage(val messageRes: Int) : ProfileEffect
}
