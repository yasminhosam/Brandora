package com.yasminhosam.brandora.feature.profile.presentation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.ui.components.BrandoraAvatar
import com.yasminhosam.brandora.core.ui.components.BrandoraButton
import com.yasminhosam.brandora.core.ui.components.BrandoraButtonVariant
import com.yasminhosam.brandora.core.ui.components.BrandoraCard
import com.yasminhosam.brandora.core.ui.components.BrandoraErrorBanner
import com.yasminhosam.brandora.core.ui.components.BrandoraIconAction
import com.yasminhosam.brandora.core.ui.components.BrandoraLoadingList
import com.yasminhosam.brandora.core.ui.components.BrandoraTextField
import com.yasminhosam.brandora.core.ui.components.BrandoraTopBar
import com.yasminhosam.brandora.core.ui.theme.BrandoraSpacing
import com.yasminhosam.brandora.core.ui.theme.BrandoraTheme
import com.yasminhosam.brandora.feature.profile.domain.model.BusinessProfileDetail
import com.yasminhosam.brandora.feature.profile.domain.model.ProfileLimits

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onEvent: (ProfileEvent) -> Unit,
    onBack: () -> Unit,
    onSettingsClick: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { onEvent(ProfileEvent.LogoSelected(it.toString())) }
    }

    Scaffold(
        topBar = {
            BrandoraTopBar(
                title = stringResource(R.string.profile_title),
                onBack = onBack,
                showDivider = true,
                actions = {
                    BrandoraIconAction(
                        icon = Icons.Filled.Settings,
                        contentDescription = stringResource(R.string.profile_action_settings),
                        onClick = onSettingsClick
                    )
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { onEvent(ProfileEvent.Refresh) },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (state.isLoading) {
                Column(Modifier.padding(BrandoraSpacing.phoneGutter)) {
                    BrandoraLoadingList(rows = 3)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(BrandoraSpacing.phoneGutter)
                ) {
                    state.errorRes?.let { errorRes ->
                        item {
                            Spacer(Modifier.height(BrandoraSpacing.space4))
                            BrandoraErrorBanner(
                                message = stringResource(errorRes),
                                onRetry = { onEvent(ProfileEvent.RetryClicked) }
                            )
                        }
                    }

                    if (state.profile != null) {
                        item {
                            Spacer(Modifier.height(BrandoraSpacing.space4))
                            BrandoraCard(
                                contentPadding = PaddingValues(BrandoraSpacing.space5)
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    LogoEditor(
                                        name = state.name,
                                        logoUrl = state.logoUrl,
                                        isUploading = state.isLogoUploading,
                                        onChangeLogo = { logoPicker.launch("image/*") },
                                        onRemoveLogo = { onEvent(ProfileEvent.RemoveLogoClicked) }
                                    )
                                }
                            }
                        }

                        item {
                            Spacer(Modifier.height(BrandoraSpacing.space4))
                            BrandoraCard(
                                contentPadding = PaddingValues(BrandoraSpacing.space5)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(BrandoraSpacing.space4)) {
                                    BrandoraTextField(
                                        value = state.name,
                                        onValueChange = { onEvent(ProfileEvent.NameChanged(it)) },
                                        label = stringResource(R.string.profile_label_name),
                                        enabled = !state.isSaving,
                                        isError = !state.isNameValid,
                                        supportingText = profileError(
                                            value = state.name,
                                            max = ProfileLimits.NAME,
                                            required = true
                                        ),
                                        maxLength = ProfileLimits.NAME
                                    )

                                    BrandoraTextField(
                                        value = state.category,
                                        onValueChange = { onEvent(ProfileEvent.CategoryChanged(it)) },
                                        label = stringResource(R.string.profile_label_category),
                                        enabled = !state.isSaving,
                                        isError = !state.isCategoryValid,
                                        supportingText = profileError(state.category, ProfileLimits.CATEGORY),
                                        maxLength = ProfileLimits.CATEGORY
                                    )

                                    BrandoraTextField(
                                        value = state.phone,
                                        onValueChange = { onEvent(ProfileEvent.PhoneChanged(it)) },
                                        label = stringResource(R.string.profile_label_phone),
                                        enabled = !state.isSaving,
                                        isError = !state.isPhoneValid,
                                        supportingText = profileError(state.phone, ProfileLimits.PHONE),
                                        maxLength = ProfileLimits.PHONE
                                    )

                                    BrandoraTextField(
                                        value = state.address,
                                        onValueChange = { onEvent(ProfileEvent.AddressChanged(it)) },
                                        label = stringResource(R.string.profile_label_address),
                                        enabled = !state.isSaving,
                                        isError = !state.isAddressValid,
                                        supportingText = profileError(state.address, ProfileLimits.ADDRESS),
                                        maxLength = ProfileLimits.ADDRESS
                                    )

                                    BrandoraTextField(
                                        value = state.description,
                                        onValueChange = { onEvent(ProfileEvent.DescriptionChanged(it)) },
                                        label = stringResource(R.string.profile_label_description),
                                        enabled = !state.isSaving,
                                        singleLine = false,
                                        minLines = 3,
                                        isError = !state.isDescriptionValid,
                                        supportingText = profileError(
                                            state.description,
                                            ProfileLimits.DESCRIPTION
                                        ),
                                        maxLength = ProfileLimits.DESCRIPTION
                                    )

                                    BrandoraButton(
                                        text = if (state.isSaving) {
                                            stringResource(R.string.profile_saving)
                                        } else {
                                            stringResource(R.string.profile_save)
                                        },
                                        onClick = { onEvent(ProfileEvent.SaveClicked) },
                                        enabled = state.isSaveEnabled,
                                        loading = state.isSaving,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(BrandoraSpacing.space4))
                        BrandoraButton(
                            text = stringResource(R.string.profile_open_settings),
                            onClick = onSettingsClick,
                            variant = BrandoraButtonVariant.Outlined,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(BrandoraSpacing.space6))
                    }
                }
            }
        }
    }
}

@Composable
private fun LogoEditor(
    name: String,
    logoUrl: String?,
    isUploading: Boolean,
    onChangeLogo: () -> Unit,
    onRemoveLogo: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuOpen by remember { mutableStateOf(false) }
    val canEdit = !isUploading

    Box(modifier = modifier.size(96.dp)) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .clickable(enabled = canEdit) { menuOpen = true },
            contentAlignment = Alignment.Center
        ) {
            if (logoUrl != null) {
                AsyncImage(
                    model = logoUrl,
                    contentDescription = name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                )
            } else {
                BrandoraAvatar(name = name, size = 96.dp)
            }
            if (isUploading) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(32.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .border(BorderStroke(2.dp, MaterialTheme.colorScheme.surface), CircleShape)
                .clickable(enabled = canEdit) { menuOpen = true },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = stringResource(R.string.profile_change_logo),
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(16.dp)
            )
        }

        DropdownMenu(
            expanded = menuOpen,
            onDismissRequest = { menuOpen = false }
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.profile_change_logo)) },
                onClick = {
                    menuOpen = false
                    onChangeLogo()
                }
            )
            if (logoUrl != null) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(R.string.profile_remove_logo),
                            color = MaterialTheme.colorScheme.error
                        )
                    },
                    onClick = {
                        menuOpen = false
                        onRemoveLogo()
                    }
                )
            }
        }
    }
}

@Composable
private fun profileError(value: String, max: Int, required: Boolean = false): String? = when {
    required && value.trim().isEmpty() -> stringResource(R.string.validation_required)
    value.length > max -> stringResource(R.string.validation_too_long, max)
    else -> null
}

@Preview(name = "Profile", showBackground = true)
@Composable
private fun ProfileScreenPreview() {
    BrandoraTheme {
        ProfileScreen(
            state = ProfileUiState(
                profile = BusinessProfileDetail(
                    id = "b1",
                    name = "Brandora Shop",
                    category = "Clothing",
                    phone = "+201000000000",
                    address = "Cairo, Egypt",
                    description = "Fashion & Apparel Store"
                ),
                name = "Brandora Shop",
                category = "Clothing",
                phone = "+201000000000",
                address = "Cairo, Egypt",
                description = "Fashion & Apparel Store",
                logoUrl = null,
                isLoading = false,
                isRefreshing = false,
                isSaving = false,
                isLogoUploading = false,
                errorRes = null
            ),
            onEvent = {},
            onBack = {},
            onSettingsClick = {},
            snackbarHostState = remember { SnackbarHostState() }
        )
    }
}
