package com.yasminhosam.brandora.feature.settings.presentation

import androidx.lifecycle.viewModelScope
import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.base.BaseViewModel
import com.yasminhosam.brandora.core.model.PatchField
import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.core.ui.messageRes
import com.yasminhosam.brandora.feature.auth.domain.repository.AuthRepository
import com.yasminhosam.brandora.feature.business.domain.repository.CurrentBusinessStore
import com.yasminhosam.brandora.feature.settings.domain.model.AppLanguage
import com.yasminhosam.brandora.feature.settings.domain.model.BusinessSettings
import com.yasminhosam.brandora.feature.settings.domain.model.CreateFaqInput
import com.yasminhosam.brandora.feature.settings.domain.model.Faq
import com.yasminhosam.brandora.feature.settings.domain.model.SettingsRules
import com.yasminhosam.brandora.feature.settings.domain.model.ThemeMode
import com.yasminhosam.brandora.feature.settings.domain.model.UpdateFaqInput
import com.yasminhosam.brandora.feature.settings.domain.model.UpdateSettingsInput
import com.yasminhosam.brandora.feature.settings.domain.repository.AppPreferencesRepository
import com.yasminhosam.brandora.feature.settings.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val authRepository: AuthRepository,
    private val currentBusinessStore: CurrentBusinessStore,
    private val appPreferences: AppPreferencesRepository
) : BaseViewModel<SettingsUiState, SettingsEvent, SettingsEffect>(SettingsUiState()) {

    private var activeBusinessId: String? = null

    init {
        observeAppPreferences()
        loadData()
    }

    override fun onEvent(event: SettingsEvent) {
        when (event) {
            SettingsEvent.Refresh -> refresh()
            SettingsEvent.RetryBusinessClicked -> retryBusiness()
            SettingsEvent.RetryFaqsClicked -> retryFaqs()
            is SettingsEvent.AcceptsCashToggled -> setState { copy(acceptsCash = event.value) }
            is SettingsEvent.AcceptsOnlinePaymentToggled ->
                setState { copy(acceptsOnlinePayment = event.value) }
            is SettingsEvent.DeliveryEnabledToggled -> setState { copy(deliveryEnabled = event.value) }
            is SettingsEvent.PickupEnabledToggled -> setState { copy(pickupEnabled = event.value) }
            is SettingsEvent.DeliveryFeeChanged -> setState { copy(deliveryFee = event.fee) }
            is SettingsEvent.ReturnPolicyChanged -> setState { copy(returnPolicy = event.policy) }
            is SettingsEvent.PaymentNotesChanged -> setState { copy(paymentNotes = event.notes) }
            is SettingsEvent.DeliveryNotesChanged -> setState { copy(deliveryNotes = event.notes) }
            is SettingsEvent.ThemeModeChanged -> changeTheme(event.mode)
            is SettingsEvent.LanguageChanged -> changeLanguage(event.language)
            SettingsEvent.SaveSettingsClicked -> saveBusinessSettings()
            SettingsEvent.LoadMoreFaqsClicked -> loadMoreFaqs()
            SettingsEvent.AddFaqClicked -> setState { copy(showAddFaqDialog = true) }
            is SettingsEvent.EditFaqClicked -> setState { copy(editingFaq = event.faq) }
            is SettingsEvent.FaqActiveToggled -> toggleFaqActive(event.faq, event.isActive)
            is SettingsEvent.DeleteFaqClicked -> setState { copy(deletingFaq = event.faq) }
            SettingsEvent.ConfirmDeleteFaqClicked -> confirmDeleteFaq()
            SettingsEvent.DismissFaqDialog ->
                setState { copy(showAddFaqDialog = false, editingFaq = null, deletingFaq = null) }
            is SettingsEvent.SaveFaqClicked ->
                saveFaq(event.question, event.answer, event.isActive)
            SettingsEvent.LogoutClicked -> setState { copy(showLogoutConfirmDialog = true) }
            SettingsEvent.DismissLogoutDialog -> setState { copy(showLogoutConfirmDialog = false) }
            SettingsEvent.ConfirmLogoutClicked -> performLogout()
        }
    }

    private fun observeAppPreferences() {
        viewModelScope.launch {
            appPreferences.preferences.collect { preferences ->
                setState {
                    copy(
                        themeMode = preferences.themeMode,
                        language = preferences.language
                    )
                }
            }
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            val businessId = currentBusinessStore.businessId.firstOrNull()
            activeBusinessId = businessId
            if (businessId == null) {
                setState {
                    copy(
                        isLoadingBusiness = false,
                        isLoadingFaqs = false,
                        businessErrorRes = R.string.error_business_not_found,
                        faqErrorRes = R.string.error_business_not_found
                    )
                }
                return@launch
            }

            coroutineScope {
                launch { fetchBusiness(businessId, showLoading = true) }
                launch { fetchFaqs(businessId, showLoading = true) }
            }
        }
    }

    private fun refresh() {
        val current = uiState.value
        if (current.isSavingSettings || current.isSavingFaq || current.isDeletingFaq ||
            current.isLoggingOut
        ) {
            return
        }
        val businessId = activeBusinessId
        if (businessId == null) {
            loadData()
            return
        }
        viewModelScope.launch {
            setState { copy(isRefreshing = true) }
            coroutineScope {
                launch {
                    fetchBusiness(
                        businessId,
                        showLoading = uiState.value.settings == null
                    )
                }
                launch {
                    fetchFaqs(
                        businessId,
                        showLoading = uiState.value.faqs.isEmpty()
                    )
                }
            }
            setState { copy(isRefreshing = false) }
        }
    }

    private fun retryBusiness() {
        val businessId = activeBusinessId ?: return
        viewModelScope.launch { fetchBusiness(businessId, showLoading = true) }
    }

    private fun retryFaqs() {
        val businessId = activeBusinessId ?: return
        viewModelScope.launch { fetchFaqs(businessId, showLoading = true) }
    }

    private suspend fun fetchBusiness(businessId: String, showLoading: Boolean) {
        setState {
            copy(
                isLoadingBusiness = showLoading,
                businessErrorRes = null
            )
        }
        when (val result = settingsRepository.getSettings(businessId)) {
            is ApiResult.Success -> populateBusiness(result.data)
            is ApiResult.Error ->
                setState {
                    copy(
                        isLoadingBusiness = false,
                        businessErrorRes = result.messageRes()
                    )
                }
        }
    }

    private suspend fun fetchFaqs(businessId: String, showLoading: Boolean) {
        setState {
            copy(
                isLoadingFaqs = showLoading,
                faqErrorRes = null
            )
        }
        when (val result = settingsRepository.getFaqs(businessId, limit = 20, offset = 0)) {
            is ApiResult.Success -> {
                val page = result.data
                setState {
                    copy(
                        faqs = page.items,
                        faqTotalCount = page.totalCount,
                        faqHasMore = page.hasMore,
                        faqOffset = page.nextOffset ?: page.items.size,
                        isLoadingFaqs = false,
                        isFaqsLoading = false,
                        faqErrorRes = null
                    )
                }
            }
            is ApiResult.Error ->
                setState {
                    copy(
                        isLoadingFaqs = false,
                        isFaqsLoading = false,
                        faqErrorRes = result.messageRes()
                    )
                }
        }
    }

    private fun populateBusiness(settings: BusinessSettings) {
        setState {
            copy(
                settings = settings,
                acceptsCash = settings.acceptsCash,
                acceptsOnlinePayment = settings.acceptsOnlinePayment,
                deliveryEnabled = settings.deliveryEnabled,
                pickupEnabled = settings.pickupEnabled,
                deliveryFee = settings.deliveryFee ?: "",
                returnPolicy = settings.returnPolicy ?: "",
                paymentNotes = settings.paymentNotes ?: "",
                deliveryNotes = settings.deliveryNotes ?: "",
                isLoadingBusiness = false,
                businessErrorRes = null,
                isSavingSettings = false
            )
        }
    }

    private fun changeTheme(mode: ThemeMode) {
        if (mode == uiState.value.themeMode) return
        appPreferences.setThemeMode(mode)
        setState { copy(themeMode = mode) }
    }

    private fun changeLanguage(language: AppLanguage) {
        if (language == uiState.value.language) return
        appPreferences.setLanguage(language)
        setState { copy(language = language) }
        sendEffect(SettingsEffect.LanguageChanged)
    }

    private fun saveBusinessSettings() {
        val businessId = activeBusinessId ?: return
        val current = uiState.value
        val original = current.settings ?: return
        if (!current.isSaveSettingsEnabled) return

        viewModelScope.launch {
            setState { copy(isSavingSettings = true) }

            val input = UpdateSettingsInput(
                acceptsCash = current.acceptsCash.takeIf { it != original.acceptsCash },
                acceptsOnlinePayment =
                    current.acceptsOnlinePayment.takeIf {
                        it != original.acceptsOnlinePayment
                    },
                deliveryEnabled =
                    current.deliveryEnabled.takeIf { it != original.deliveryEnabled },
                pickupEnabled = current.pickupEnabled.takeIf { it != original.pickupEnabled },
                deliveryFee = patchFee(original.deliveryFee, current.deliveryFee),
                returnPolicy = patchText(original.returnPolicy, current.returnPolicy),
                paymentNotes = patchText(original.paymentNotes, current.paymentNotes),
                deliveryNotes = patchText(original.deliveryNotes, current.deliveryNotes)
            )

            when (val result = settingsRepository.updateSettings(businessId, input)) {
                is ApiResult.Success -> {
                    populateBusiness(result.data)
                    sendEffect(SettingsEffect.ShowMessage(R.string.settings_saved))
                }
                is ApiResult.Error -> {
                    setState { copy(isSavingSettings = false) }
                    sendEffect(SettingsEffect.ShowMessage(result.messageRes()))
                }
            }
        }
    }

    private fun loadMoreFaqs() {
        val businessId = activeBusinessId ?: return
        val current = uiState.value
        if (current.isFaqsLoading || !current.faqHasMore) return

        viewModelScope.launch {
            setState { copy(isFaqsLoading = true, faqErrorRes = null) }
            when (
                val result = settingsRepository.getFaqs(
                    businessId,
                    limit = 20,
                    offset = current.faqOffset
                )
            ) {
                is ApiResult.Success -> {
                    val page = result.data
                    setState {
                        copy(
                            faqs = faqs + page.items,
                            faqTotalCount = page.totalCount,
                            faqHasMore = page.hasMore,
                            faqOffset = page.nextOffset ?: (faqs.size + page.items.size),
                            isFaqsLoading = false
                        )
                    }
                }
                is ApiResult.Error -> {
                    setState {
                        copy(
                            isFaqsLoading = false,
                            faqErrorRes = result.messageRes()
                        )
                    }
                }
            }
        }
    }

    private fun toggleFaqActive(faq: Faq, isActive: Boolean) {
        val businessId = activeBusinessId ?: return
        val previousFaqs = uiState.value.faqs
        val updatedFaqs = previousFaqs.map {
            if (it.id == faq.id) it.copy(isActive = isActive) else it
        }
        setState { copy(faqs = updatedFaqs) }

        viewModelScope.launch {
            val input = UpdateFaqInput(isActive = isActive)
            when (val result = settingsRepository.updateFaq(businessId, faq.id, input)) {
                is ApiResult.Success -> {
                    val latest = result.data
                    setState {
                        copy(faqs = faqs.map { if (it.id == latest.id) latest else it })
                    }
                }
                is ApiResult.Error -> {
                    setState { copy(faqs = previousFaqs) }
                    sendEffect(SettingsEffect.ShowMessage(result.messageRes()))
                }
            }
        }
    }

    private fun saveFaq(question: String, answer: String, isActive: Boolean) {
        val businessId = activeBusinessId ?: return
        val current = uiState.value
        val editing = current.editingFaq

        viewModelScope.launch {
            setState { copy(isSavingFaq = true) }
            if (editing != null) {
                val input = UpdateFaqInput(
                    question = question,
                    answer = answer,
                    isActive = isActive
                )
                when (val result = settingsRepository.updateFaq(businessId, editing.id, input)) {
                    is ApiResult.Success -> {
                        val updated = result.data
                        setState {
                            copy(
                                faqs = faqs.map { if (it.id == updated.id) updated else it },
                                editingFaq = null,
                                isSavingFaq = false
                            )
                        }
                    }
                    is ApiResult.Error -> {
                        setState { copy(isSavingFaq = false) }
                        sendEffect(SettingsEffect.ShowMessage(result.messageRes()))
                    }
                }
            } else {
                val input = CreateFaqInput(
                    question = question,
                    answer = answer,
                    position = SettingsRules.faqPosition(current.faqTotalCount),
                    isActive = isActive
                )
                when (val result = settingsRepository.createFaq(businessId, input)) {
                    is ApiResult.Success -> {
                        setState {
                            copy(
                                showAddFaqDialog = false,
                                isSavingFaq = false,
                                isFaqsLoading = true
                            )
                        }
                        // Ordering is position-then-UUID, so re-read the first page.
                        fetchFaqs(businessId, showLoading = false)
                    }
                    is ApiResult.Error -> {
                        setState { copy(isSavingFaq = false) }
                        sendEffect(SettingsEffect.ShowMessage(result.messageRes()))
                    }
                }
            }
        }
    }

    private fun confirmDeleteFaq() {
        val businessId = activeBusinessId ?: return
        val faq = uiState.value.deletingFaq ?: return

        viewModelScope.launch {
            setState { copy(isDeletingFaq = true) }
            when (val result = settingsRepository.deleteFaq(businessId, faq.id)) {
                is ApiResult.Success -> {
                    setState {
                        copy(
                            faqs = faqs.filterNot { it.id == faq.id },
                            faqTotalCount = (faqTotalCount - 1).coerceAtLeast(0),
                            deletingFaq = null,
                            isDeletingFaq = false,
                            isFaqsLoading = true
                        )
                    }
                    fetchFaqs(businessId, showLoading = false)
                }
                is ApiResult.Error -> {
                    setState { copy(deletingFaq = null, isDeletingFaq = false) }
                    sendEffect(SettingsEffect.ShowMessage(result.messageRes()))
                }
            }
        }
    }

    private fun performLogout() {
        if (uiState.value.isLoggingOut) return
        viewModelScope.launch {
            setState { copy(isLoggingOut = true, showLogoutConfirmDialog = false) }
            authRepository.logout()
            sendEffect(SettingsEffect.LoggedOut)
        }
    }

    private fun patchText(original: String?, current: String): PatchField<String> = when {
        current == (original ?: "") -> PatchField.Unchanged
        current.isBlank() -> PatchField.Clear
        else -> PatchField.Set(current)
    }

    private fun patchFee(original: String?, current: String): PatchField<String> = when {
        current == (original ?: "") -> PatchField.Unchanged
        current.isBlank() -> PatchField.Clear
        else -> PatchField.Set(SettingsRules.normalizeDeliveryFee(current))
    }
}
