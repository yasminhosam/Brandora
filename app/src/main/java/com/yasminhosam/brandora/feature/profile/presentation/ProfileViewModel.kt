package com.yasminhosam.brandora.feature.profile.presentation

import androidx.lifecycle.viewModelScope
import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.base.BaseViewModel
import com.yasminhosam.brandora.core.model.PatchField
import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.core.ui.messageRes
import com.yasminhosam.brandora.feature.business.domain.repository.CurrentBusinessStore
import com.yasminhosam.brandora.feature.profile.domain.model.BusinessProfileDetail
import com.yasminhosam.brandora.feature.profile.domain.model.LogoFileResult
import com.yasminhosam.brandora.feature.profile.domain.model.UpdateProfileInput
import com.yasminhosam.brandora.feature.profile.domain.repository.LogoFileReader
import com.yasminhosam.brandora.feature.profile.domain.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: ProfileRepository,
    private val currentBusinessStore: CurrentBusinessStore,
    private val logoReader: LogoFileReader
) : BaseViewModel<ProfileUiState, ProfileEvent, ProfileEffect>(ProfileUiState()) {

    private var activeBusinessId: String? = null

    init {
        loadProfile()
    }

    override fun onEvent(event: ProfileEvent) {
        when (event) {
            ProfileEvent.Refresh -> refresh()
            ProfileEvent.RetryClicked -> loadProfile()
            is ProfileEvent.NameChanged -> setState { copy(name = event.name) }
            is ProfileEvent.CategoryChanged -> setState { copy(category = event.category) }
            is ProfileEvent.PhoneChanged -> setState { copy(phone = event.phone) }
            is ProfileEvent.AddressChanged -> setState { copy(address = event.address) }
            is ProfileEvent.DescriptionChanged -> setState { copy(description = event.description) }
            is ProfileEvent.LogoSelected -> uploadLogo(event.uri)
            ProfileEvent.RemoveLogoClicked -> removeLogo()
            ProfileEvent.SaveClicked -> saveProfile()
        }
    }

    private fun loadProfile() {
        viewModelScope.launch {
            setState { copy(isLoading = true, errorRes = null) }
            val businessId = currentBusinessStore.businessId.firstOrNull()
            activeBusinessId = businessId
            if (businessId == null) {
                setState { copy(isLoading = false, errorRes = R.string.error_business_not_found) }
                return@launch
            }

            when (val result = repository.getProfile(businessId)) {
                is ApiResult.Success -> updateStateWithProfile(result.data)
                is ApiResult.Error ->
                    setState { copy(isLoading = false, errorRes = result.messageRes()) }
            }
        }
    }

    private fun refresh() {
        val current = uiState.value
        if (current.isSaving || current.isLogoUploading) return
        val businessId = activeBusinessId ?: return
        viewModelScope.launch {
            setState { copy(isRefreshing = true, errorRes = null) }
            when (val result = repository.getProfile(businessId)) {
                is ApiResult.Success -> updateStateWithProfile(result.data)
                is ApiResult.Error ->
                    setState { copy(isRefreshing = false, errorRes = result.messageRes()) }
            }
        }
    }

    private fun updateStateWithProfile(profile: BusinessProfileDetail) {
        setState {
            copy(
                profile = profile,
                name = profile.name,
                category = profile.category ?: "",
                phone = profile.phone ?: "",
                address = profile.address ?: "",
                description = profile.description ?: "",
                logoUrl = profile.logoUrl,
                isLoading = false,
                isRefreshing = false,
                isSaving = false,
                errorRes = null
            )
        }
    }

    private fun saveProfile() {
        val businessId = activeBusinessId ?: return
        val current = uiState.value
        val original = current.profile ?: return
        if (!current.isSaveEnabled) return

        viewModelScope.launch {
            setState { copy(isSaving = true) }

            val input = UpdateProfileInput(
                name = if (current.name != original.name) {
                    PatchField.Set(current.name.trim())
                } else {
                    PatchField.Unchanged
                },
                category = patch(original.category, current.category),
                phone = patch(original.phone, current.phone),
                address = patch(original.address, current.address),
                description = patch(original.description, current.description)
            )

            when (val result = repository.updateProfile(businessId, input)) {
                is ApiResult.Success -> {
                    updateStateWithProfile(result.data)
                    sendEffect(ProfileEffect.ShowMessage(R.string.profile_saved))
                }
                is ApiResult.Error -> {
                    setState { copy(isSaving = false) }
                    sendEffect(ProfileEffect.ShowMessage(result.messageRes()))
                }
            }
        }
    }

    private fun uploadLogo(uri: String) {
        val businessId = activeBusinessId ?: return
        viewModelScope.launch {
            setState { copy(isLogoUploading = true) }
            val file = try {
                logoReader.read(uri)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                LogoFileResult.Unreadable
            }
            when (file) {
                is LogoFileResult.Success -> {
                    when (val result = repository.uploadLogo(businessId, file.bytes, file.mimeType)) {
                        is ApiResult.Success -> {
                            setState {
                                copy(
                                    logoUrl = result.data.logoUrl,
                                    profile = profile?.copy(logoUrl = result.data.logoUrl),
                                    isLogoUploading = false
                                )
                            }
                        }
                        is ApiResult.Error -> finishLogoError(result.messageRes())
                    }
                }
                LogoFileResult.InvalidType -> finishLogoError(R.string.profile_logo_invalid_type)
                LogoFileResult.TooLarge -> finishLogoError(R.string.profile_logo_too_large)
                LogoFileResult.TooManyPixels -> finishLogoError(R.string.profile_logo_too_many_pixels)
                LogoFileResult.Unreadable -> finishLogoError(R.string.profile_logo_unreadable)
            }
        }
    }

    private fun removeLogo() {
        val businessId = activeBusinessId ?: return
        viewModelScope.launch {
            setState { copy(isLogoUploading = true) }
            when (val result = repository.deleteLogo(businessId)) {
                is ApiResult.Success -> {
                    setState {
                        copy(
                            logoUrl = null,
                            profile = profile?.copy(logoUrl = null),
                            isLogoUploading = false
                        )
                    }
                }
                is ApiResult.Error -> finishLogoError(result.messageRes())
            }
        }
    }

    private fun finishLogoError(messageRes: Int) {
        setState { copy(isLogoUploading = false) }
        sendEffect(ProfileEffect.ShowMessage(messageRes))
    }

    private fun patch(original: String?, current: String): PatchField<String> = when {
        current == (original ?: "") -> PatchField.Unchanged
        current.isBlank() -> PatchField.Clear
        else -> PatchField.Set(current)
    }
}
