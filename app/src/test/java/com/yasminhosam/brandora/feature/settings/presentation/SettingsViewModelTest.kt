package com.yasminhosam.brandora.feature.settings.presentation

import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.model.PatchField
import com.yasminhosam.brandora.core.network.ApiErrorType
import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.feature.auth.domain.model.AuthSession
import com.yasminhosam.brandora.feature.auth.domain.repository.AuthRepository
import com.yasminhosam.brandora.feature.business.domain.repository.CurrentBusinessStore
import com.yasminhosam.brandora.feature.settings.domain.model.AppLanguage
import com.yasminhosam.brandora.feature.settings.domain.model.AppPreferences
import com.yasminhosam.brandora.feature.settings.domain.model.BusinessSettings
import com.yasminhosam.brandora.feature.settings.domain.model.CreateFaqInput
import com.yasminhosam.brandora.feature.settings.domain.model.Faq
import com.yasminhosam.brandora.feature.settings.domain.model.FaqPage
import com.yasminhosam.brandora.feature.settings.domain.model.ThemeMode
import com.yasminhosam.brandora.feature.settings.domain.model.UpdateFaqInput
import com.yasminhosam.brandora.feature.settings.domain.model.UpdateSettingsInput
import com.yasminhosam.brandora.feature.settings.domain.repository.AppPreferencesRepository
import com.yasminhosam.brandora.feature.settings.domain.repository.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()

    private val defaultSettings = BusinessSettings(
        acceptsCash = false,
        acceptsOnlinePayment = true,
        deliveryEnabled = true,
        pickupEnabled = false,
        returnPolicy = "Returns within 14 days",
        paymentNotes = null,
        deliveryNotes = null,
        deliveryFee = "35.00"
    )

    private val defaultFaq = Faq(
        id = "faq-1",
        question = "Do you deliver?",
        answer = "Yes.",
        position = 0,
        isActive = true
    )

    private val defaultPage = FaqPage(
        items = listOf(defaultFaq),
        totalCount = 5,
        hasMore = false,
        nextOffset = null
    )

    private inner class FakeSettingsRepository : SettingsRepository {
        var settingsResult: ApiResult<BusinessSettings> = ApiResult.Success(defaultSettings)
        var faqResult: ApiResult<FaqPage> = ApiResult.Success(defaultPage)
        var updateResult: ApiResult<BusinessSettings> = ApiResult.Success(defaultSettings)
        var createResult: ApiResult<Faq> = ApiResult.Success(defaultFaq)
        var updateFaqResult: ApiResult<Faq> = ApiResult.Success(defaultFaq)
        var deleteResult: ApiResult<Unit> = ApiResult.Success(Unit)

        val updateInputs = mutableListOf<UpdateSettingsInput>()
        val faqOffsets = mutableListOf<Int>()
        var createInput: CreateFaqInput? = null
        var deleteCalls = 0

        override suspend fun getSettings(businessId: String): ApiResult<BusinessSettings> =
            settingsResult

        override suspend fun updateSettings(
            businessId: String,
            input: UpdateSettingsInput
        ): ApiResult<BusinessSettings> {
            updateInputs += input
            return updateResult
        }

        override suspend fun getFaqs(
            businessId: String,
            limit: Int,
            offset: Int
        ): ApiResult<FaqPage> {
            faqOffsets += offset
            return faqResult
        }

        override suspend fun createFaq(
            businessId: String,
            input: CreateFaqInput
        ): ApiResult<Faq> {
            createInput = input
            return createResult
        }

        override suspend fun updateFaq(
            businessId: String,
            faqId: String,
            input: UpdateFaqInput
        ): ApiResult<Faq> = updateFaqResult

        override suspend fun deleteFaq(businessId: String, faqId: String): ApiResult<Unit> {
            deleteCalls++
            return deleteResult
        }
    }

    private class FakeAuthRepository : AuthRepository {
        var logoutCalls = 0
        var logoutResult: ApiResult<Unit> = ApiResult.Error(ApiErrorType.NETWORK)

        override suspend fun register(email: String, password: String): ApiResult<AuthSession> =
            error("not under test")

        override suspend fun login(email: String, password: String): ApiResult<AuthSession> =
            error("not under test")

        override suspend fun refresh(): ApiResult<AuthSession> = error("not under test")

        override suspend fun forgotPassword(email: String): ApiResult<Unit> =
            error("not under test")

        override suspend fun resetPassword(
            email: String,
            otp: String,
            newPassword: String
        ): ApiResult<Unit> = error("not under test")

        override suspend fun logout(): ApiResult<Unit> {
            logoutCalls++
            return logoutResult
        }
    }

    private class FakeBusinessStore : CurrentBusinessStore {
        override val businessId = MutableStateFlow<String?>("business-1")

        override suspend fun setBusinessId(id: String, ownerId: String?) = Unit

        override suspend fun clearUnlessOwnedBy(userId: String) = Unit
    }

    private class FakeAppPreferences : AppPreferencesRepository {
        private val state = MutableStateFlow(AppPreferences())
        override val preferences = state

        override fun setThemeMode(mode: ThemeMode) {
            state.update { it.copy(themeMode = mode) }
        }

        override fun setLanguage(language: AppLanguage) {
            state.update { it.copy(language = language) }
        }
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(
        repository: FakeSettingsRepository = FakeSettingsRepository(),
        authRepository: FakeAuthRepository = FakeAuthRepository(),
        appPreferences: FakeAppPreferences = FakeAppPreferences()
    ) = SettingsViewModel(
        settingsRepository = repository,
        authRepository = authRepository,
        currentBusinessStore = FakeBusinessStore(),
        appPreferences = appPreferences
    )

    @Test
    fun `FAQ failure does not block the business settings`() = runTest {
        val repository = FakeSettingsRepository().apply {
            faqResult = ApiResult.Error(ApiErrorType.SERVER)
        }

        val viewModel = viewModel(repository)

        assertNotNull(viewModel.uiState.value.settings)
        assertNull(viewModel.uiState.value.businessErrorRes)
        assertNotNull(viewModel.uiState.value.faqErrorRes)
        assertFalse(viewModel.uiState.value.isLoadingBusiness)
        assertFalse(viewModel.uiState.value.isLoadingFaqs)
    }

    @Test
    fun `save sends only changed fields and keeps unchanged fields out of the patch`() = runTest {
        val repository = FakeSettingsRepository()
        val viewModel = viewModel(repository)

        viewModel.onEvent(SettingsEvent.AcceptsCashToggled(true))
        viewModel.onEvent(SettingsEvent.ReturnPolicyChanged("No returns"))
        viewModel.onEvent(SettingsEvent.SaveSettingsClicked)

        val input = repository.updateInputs.single()
        assertEquals(true, input.acceptsCash)
        assertEquals(PatchField.Set("No returns"), input.returnPolicy)
        assertEquals(PatchField.Unchanged, input.deliveryFee)
        assertEquals(PatchField.Unchanged, input.paymentNotes)
        assertNull(input.acceptsOnlinePayment)
    }

    @Test
    fun `clearing a text field sends an explicit null`() = runTest {
        val repository = FakeSettingsRepository()
        val viewModel = viewModel(repository)

        viewModel.onEvent(SettingsEvent.ReturnPolicyChanged(""))
        viewModel.onEvent(SettingsEvent.SaveSettingsClicked)

        assertEquals(PatchField.Clear, repository.updateInputs.single().returnPolicy)
    }

    @Test
    fun `invalid delivery fee disables save and never sends a patch`() = runTest {
        val repository = FakeSettingsRepository()
        val viewModel = viewModel(repository)

        viewModel.onEvent(SettingsEvent.DeliveryFeeChanged("1.234"))

        assertFalse(viewModel.uiState.value.isDeliveryFeeValid)
        assertFalse(viewModel.uiState.value.isSaveSettingsEnabled)
        viewModel.onEvent(SettingsEvent.SaveSettingsClicked)
        assertTrue(repository.updateInputs.isEmpty())
    }

    @Test
    fun `creating an FAQ appends at the current total and refetches from offset zero`() = runTest {
        val repository = FakeSettingsRepository()
        val viewModel = viewModel(repository)

        viewModel.onEvent(SettingsEvent.SaveFaqClicked("New question", "New answer", true))

        assertEquals(5, repository.createInput?.position)
        assertEquals(0, repository.faqOffsets.last())
    }

    @Test
    fun `deleting an FAQ refetches from offset zero`() = runTest {
        val repository = FakeSettingsRepository()
        val viewModel = viewModel(repository)

        viewModel.onEvent(SettingsEvent.DeleteFaqClicked(defaultFaq))
        viewModel.onEvent(SettingsEvent.ConfirmDeleteFaqClicked)

        assertEquals(1, repository.deleteCalls)
        assertEquals(0, repository.faqOffsets.last())
    }

    @Test
    fun `logout still emits LoggedOut when the remote call fails`() = runTest {
        val authRepository = FakeAuthRepository()
        val viewModel = viewModel(authRepository = authRepository)

        viewModel.onEvent(SettingsEvent.LogoutClicked)
        viewModel.onEvent(SettingsEvent.ConfirmLogoutClicked)

        assertEquals(1, authRepository.logoutCalls)
        assertEquals(SettingsEffect.LoggedOut, viewModel.effects.first())
    }

    @Test
    fun `theme and language apply locally and language asks the activity to recreate`() = runTest {
        val preferences = FakeAppPreferences()
        val viewModel = viewModel(appPreferences = preferences)

        viewModel.onEvent(SettingsEvent.ThemeModeChanged(ThemeMode.DARK))
        viewModel.onEvent(SettingsEvent.LanguageChanged(AppLanguage.ARABIC))

        assertEquals(ThemeMode.DARK, preferences.preferences.value.themeMode)
        assertEquals(AppLanguage.ARABIC, preferences.preferences.value.language)
        assertEquals(SettingsEffect.LanguageChanged, viewModel.effects.first())
    }

    @Test
    fun `settings load failure keeps the screen in a retryable error state`() = runTest {
        val repository = FakeSettingsRepository().apply {
            settingsResult = ApiResult.Error(ApiErrorType.SERVER)
        }

        val viewModel = viewModel(repository)

        assertNull(viewModel.uiState.value.settings)
        assertEquals(R.string.error_server, viewModel.uiState.value.businessErrorRes)
        assertTrue(viewModel.uiState.value.isLoadingBusiness.not())
    }
}
