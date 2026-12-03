package com.yasminhosam.brandora.feature.profile.presentation

import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.model.PatchField
import com.yasminhosam.brandora.core.network.ApiErrorType
import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.feature.business.domain.repository.CurrentBusinessStore
import com.yasminhosam.brandora.feature.profile.domain.model.BusinessProfileDetail
import com.yasminhosam.brandora.feature.profile.domain.model.LogoFileResult
import com.yasminhosam.brandora.feature.profile.domain.model.LogoResult
import com.yasminhosam.brandora.feature.profile.domain.model.UpdateProfileInput
import com.yasminhosam.brandora.feature.profile.domain.repository.LogoFileReader
import com.yasminhosam.brandora.feature.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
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
class ProfileViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()

    private val defaultProfile = BusinessProfileDetail(
        id = "business-1",
        name = "Brandora Shop",
        description = "Fashion store",
        category = "Clothing",
        phone = "+201000000000",
        address = "Cairo",
        logoUrl = "https://example.com/logo.png"
    )

    private inner class FakeProfileRepository : ProfileRepository {
        var profileResult: ApiResult<BusinessProfileDetail> = ApiResult.Success(defaultProfile)
        var updateResult: ApiResult<BusinessProfileDetail> = ApiResult.Success(defaultProfile)
        var uploadResult: ApiResult<LogoResult> = ApiResult.Success(LogoResult(null))
        var deleteResult: ApiResult<LogoResult> = ApiResult.Success(LogoResult(null))

        val updateInputs = mutableListOf<UpdateProfileInput>()
        var uploadCalls = 0
        var lastMimeType: String? = null
        var lastBytes: ByteArray? = null

        override suspend fun getProfile(businessId: String): ApiResult<BusinessProfileDetail> =
            profileResult

        override suspend fun updateProfile(
            businessId: String,
            input: UpdateProfileInput
        ): ApiResult<BusinessProfileDetail> {
            updateInputs += input
            return updateResult
        }

        override suspend fun uploadLogo(
            businessId: String,
            bytes: ByteArray,
            mimeType: String
        ): ApiResult<LogoResult> {
            uploadCalls++
            lastBytes = bytes
            lastMimeType = mimeType
            return uploadResult
        }

        override suspend fun deleteLogo(businessId: String): ApiResult<LogoResult> =
            deleteResult
    }

    private class FakeLogoReader : LogoFileReader {
        var result: LogoFileResult = LogoFileResult.Success(byteArrayOf(1, 2, 3), "image/png")

        override suspend fun read(uri: String): LogoFileResult = result
    }

    private class FakeBusinessStore : CurrentBusinessStore {
        override val businessId = MutableStateFlow<String?>("business-1")

        override suspend fun setBusinessId(id: String, ownerId: String?) = Unit

        override suspend fun clearUnlessOwnedBy(userId: String) = Unit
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
        repository: FakeProfileRepository = FakeProfileRepository(),
        logoReader: FakeLogoReader = FakeLogoReader()
    ) = ProfileViewModel(
        repository = repository,
        currentBusinessStore = FakeBusinessStore(),
        logoReader = logoReader
    )

    @Test
    fun `profile load populates the form`() = runTest {
        val viewModel = viewModel()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(defaultProfile.name, state.name)
        assertEquals(defaultProfile.category, state.category)
        assertEquals(defaultProfile.logoUrl, state.logoUrl)
        assertNull(state.errorRes)
    }

    @Test
    fun `save sends only changed fields`() = runTest {
        val repository = FakeProfileRepository()
        val viewModel = viewModel(repository)

        viewModel.onEvent(ProfileEvent.CategoryChanged("Shoes"))
        viewModel.onEvent(ProfileEvent.SaveClicked)

        val input = repository.updateInputs.single()
        assertEquals(PatchField.Unchanged, input.name)
        assertEquals(PatchField.Set("Shoes"), input.category)
        assertEquals(PatchField.Unchanged, input.phone)
    }

    @Test
    fun `clearing an optional field sends an explicit null`() = runTest {
        val repository = FakeProfileRepository()
        val viewModel = viewModel(repository)

        viewModel.onEvent(ProfileEvent.PhoneChanged(""))
        viewModel.onEvent(ProfileEvent.SaveClicked)

        assertEquals(PatchField.Clear, repository.updateInputs.single().phone)
    }

    @Test
    fun `a blank name blocks save`() = runTest {
        val repository = FakeProfileRepository()
        val viewModel = viewModel(repository)

        viewModel.onEvent(ProfileEvent.NameChanged("   "))
        viewModel.onEvent(ProfileEvent.SaveClicked)

        assertFalse(viewModel.uiState.value.isNameValid)
        assertTrue(repository.updateInputs.isEmpty())
    }

    @Test
    fun `an oversized logo is rejected before upload`() = runTest {
        val repository = FakeProfileRepository()
        val logoReader = FakeLogoReader().apply {
            result = LogoFileResult.TooLarge
        }
        val viewModel = viewModel(repository, logoReader)

        viewModel.onEvent(ProfileEvent.LogoSelected("content://logo"))

        assertEquals(0, repository.uploadCalls)
        assertFalse(viewModel.uiState.value.isLogoUploading)
        assertEquals(
            ProfileEffect.ShowMessage(R.string.profile_logo_too_large),
            viewModel.effects.first()
        )
    }

    @Test
    fun `a valid logo is uploaded with its declared mime type`() = runTest {
        val repository = FakeProfileRepository().apply {
            uploadResult = ApiResult.Success(LogoResult("https://example.com/new.png"))
        }
        val logoReader = FakeLogoReader().apply {
            result = LogoFileResult.Success(byteArrayOf(9, 8, 7), "image/webp")
        }
        val viewModel = viewModel(repository, logoReader)

        viewModel.onEvent(ProfileEvent.LogoSelected("content://logo"))

        assertEquals(1, repository.uploadCalls)
        assertEquals("image/webp", repository.lastMimeType)
        assertEquals("https://example.com/new.png", viewModel.uiState.value.logoUrl)
        assertFalse(viewModel.uiState.value.isLogoUploading)
    }

    @Test
    fun `a failed profile load keeps a retryable error`() = runTest {
        val repository = FakeProfileRepository().apply {
            profileResult = ApiResult.Error(ApiErrorType.SERVER)
        }

        val viewModel = viewModel(repository)

        assertNotNull(viewModel.uiState.value.errorRes)
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.profile)
    }
}
