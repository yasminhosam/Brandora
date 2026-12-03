package com.yasminhosam.brandora.feature.settings.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yasminhosam.brandora.BuildConfig
import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.ui.components.BrandoraButton
import com.yasminhosam.brandora.core.ui.components.BrandoraButtonVariant
import com.yasminhosam.brandora.core.ui.components.BrandoraCard
import com.yasminhosam.brandora.core.ui.components.BrandoraChip
import com.yasminhosam.brandora.core.ui.components.BrandoraDialog
import com.yasminhosam.brandora.core.ui.components.BrandoraErrorBanner
import com.yasminhosam.brandora.core.ui.components.BrandoraLoadingList
import com.yasminhosam.brandora.core.ui.components.BrandoraSectionHeader
import com.yasminhosam.brandora.core.ui.components.BrandoraStatusBadge
import com.yasminhosam.brandora.core.ui.components.BrandoraTextButton
import com.yasminhosam.brandora.core.ui.components.BrandoraTextField
import com.yasminhosam.brandora.core.ui.components.BrandoraTopBar
import com.yasminhosam.brandora.core.ui.theme.BrandoraSpacing
import com.yasminhosam.brandora.core.ui.theme.BrandoraTheme
import com.yasminhosam.brandora.feature.settings.domain.model.AppLanguage
import com.yasminhosam.brandora.feature.settings.domain.model.BusinessSettings
import com.yasminhosam.brandora.feature.settings.domain.model.Faq
import com.yasminhosam.brandora.feature.settings.domain.model.SettingsLimits
import com.yasminhosam.brandora.feature.settings.domain.model.ThemeMode

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    onBack: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            BrandoraTopBar(
                title = stringResource(R.string.settings_title),
                onBack = onBack,
                showDivider = true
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
            onRefresh = { onEvent(SettingsEvent.Refresh) },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(BrandoraSpacing.phoneGutter)
            ) {
                // Business
                item {
                    BrandoraSectionHeader(
                        title = stringResource(R.string.settings_section_payment_delivery)
                    )
                }

                when {
                    state.isLoadingBusiness && state.settings == null -> {
                        item { BrandoraLoadingList(rows = 4) }
                    }

                    state.settings == null && state.businessErrorRes != null -> {
                        item {
                            BrandoraErrorBanner(
                                message = stringResource(state.businessErrorRes),
                                onRetry = { onEvent(SettingsEvent.RetryBusinessClicked) }
                            )
                        }
                    }

                    else -> {
                        state.businessErrorRes?.let { errorRes ->
                            item {
                                BrandoraErrorBanner(
                                    message = stringResource(errorRes),
                                    onRetry = { onEvent(SettingsEvent.RetryBusinessClicked) }
                                )
                                Spacer(Modifier.height(BrandoraSpacing.space3))
                            }
                        }

                        item {
                            BrandoraCard(contentPadding = PaddingValues(BrandoraSpacing.space4)) {
                                Column(
                                    verticalArrangement =
                                        Arrangement.spacedBy(BrandoraSpacing.space3)
                                ) {
                                    SettingSwitchRow(
                                        label = stringResource(R.string.settings_accepts_cash),
                                        checked = state.acceptsCash,
                                        enabled = !state.isSavingSettings,
                                        onCheckedChange = {
                                            onEvent(SettingsEvent.AcceptsCashToggled(it))
                                        }
                                    )
                                    SettingSwitchRow(
                                        label = stringResource(R.string.settings_accepts_online),
                                        checked = state.acceptsOnlinePayment,
                                        enabled = !state.isSavingSettings,
                                        onCheckedChange = {
                                            onEvent(SettingsEvent.AcceptsOnlinePaymentToggled(it))
                                        }
                                    )
                                    SettingSwitchRow(
                                        label = stringResource(R.string.settings_delivery_enabled),
                                        checked = state.deliveryEnabled,
                                        enabled = !state.isSavingSettings,
                                        onCheckedChange = {
                                            onEvent(SettingsEvent.DeliveryEnabledToggled(it))
                                        }
                                    )
                                    SettingSwitchRow(
                                        label = stringResource(R.string.settings_pickup_enabled),
                                        checked = state.pickupEnabled,
                                        enabled = !state.isSavingSettings,
                                        onCheckedChange = {
                                            onEvent(SettingsEvent.PickupEnabledToggled(it))
                                        }
                                    )
                                }
                            }
                        }

                        item {
                            Spacer(Modifier.height(BrandoraSpacing.space4))
                            BrandoraCard(contentPadding = PaddingValues(BrandoraSpacing.space4)) {
                                Column(
                                    verticalArrangement =
                                        Arrangement.spacedBy(BrandoraSpacing.space4)
                                ) {
                                    BrandoraTextField(
                                        value = state.deliveryFee,
                                        onValueChange = {
                                            onEvent(SettingsEvent.DeliveryFeeChanged(it))
                                        },
                                        label = stringResource(R.string.settings_delivery_fee),
                                        placeholder = stringResource(
                                            R.string.settings_delivery_fee_hint
                                        ),
                                        enabled = !state.isSavingSettings,
                                        isError = !state.isDeliveryFeeValid,
                                        supportingText = if (!state.isDeliveryFeeValid) {
                                            stringResource(
                                                R.string.settings_delivery_fee_invalid
                                            )
                                        } else {
                                            null
                                        },
                                        maxLength = SettingsLimits.DELIVERY_FEE,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Decimal
                                        )
                                    )

                                    SettingsTextArea(
                                        value = state.returnPolicy,
                                        onValueChange = {
                                            onEvent(SettingsEvent.ReturnPolicyChanged(it))
                                        },
                                        label = stringResource(R.string.settings_return_policy),
                                        enabled = !state.isSavingSettings
                                    )

                                    SettingsTextArea(
                                        value = state.paymentNotes,
                                        onValueChange = {
                                            onEvent(SettingsEvent.PaymentNotesChanged(it))
                                        },
                                        label = stringResource(R.string.settings_payment_notes),
                                        enabled = !state.isSavingSettings
                                    )

                                    SettingsTextArea(
                                        value = state.deliveryNotes,
                                        onValueChange = {
                                            onEvent(SettingsEvent.DeliveryNotesChanged(it))
                                        },
                                        label = stringResource(R.string.settings_delivery_notes),
                                        enabled = !state.isSavingSettings
                                    )

                                    BrandoraButton(
                                        text = if (state.isSavingSettings) {
                                            stringResource(R.string.settings_saving)
                                        } else {
                                            stringResource(R.string.settings_save)
                                        },
                                        onClick = {
                                            onEvent(SettingsEvent.SaveSettingsClicked)
                                        },
                                        enabled = state.isSaveSettingsEnabled,
                                        loading = state.isSavingSettings,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                // FAQs
                item {
                    Spacer(Modifier.height(BrandoraSpacing.space6))
                    BrandoraSectionHeader(
                        title = stringResource(R.string.settings_section_faqs),
                        action = {
                            BrandoraTextButton(
                                text = stringResource(R.string.settings_add_faq),
                                onClick = { onEvent(SettingsEvent.AddFaqClicked) }
                            )
                        }
                    )
                }

                if (state.isLoadingFaqs && state.faqs.isEmpty()) {
                    item { BrandoraLoadingList(rows = 3) }
                } else {
                    state.faqErrorRes?.let { errorRes ->
                        item {
                            BrandoraErrorBanner(
                                message = stringResource(errorRes),
                                onRetry = { onEvent(SettingsEvent.RetryFaqsClicked) }
                            )
                            Spacer(Modifier.height(BrandoraSpacing.space3))
                        }
                    }

                    if (state.faqs.isEmpty() && state.faqErrorRes == null) {
                        item {
                            BrandoraCard(
                                contentPadding = PaddingValues(BrandoraSpacing.space4)
                            ) {
                                Text(
                                    text = stringResource(R.string.settings_faq_empty),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    items(state.faqs, key = { it.id }) { faq ->
                        Column(Modifier.padding(vertical = 4.dp)) {
                            FaqItemCard(
                                faq = faq,
                                onActiveToggle = {
                                    onEvent(SettingsEvent.FaqActiveToggled(faq, it))
                                },
                                onEdit = { onEvent(SettingsEvent.EditFaqClicked(faq)) },
                                onDelete = { onEvent(SettingsEvent.DeleteFaqClicked(faq)) }
                            )
                        }
                    }

                    if (state.faqHasMore) {
                        item {
                            Spacer(Modifier.height(BrandoraSpacing.space2))
                            BrandoraButton(
                                text = stringResource(R.string.settings_faq_load_more),
                                onClick = { onEvent(SettingsEvent.LoadMoreFaqsClicked) },
                                variant = BrandoraButtonVariant.Outlined,
                                loading = state.isFaqsLoading,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // App
                item {
                    Spacer(Modifier.height(BrandoraSpacing.space6))
                    BrandoraSectionHeader(title = stringResource(R.string.settings_section_app))
                    BrandoraCard(contentPadding = PaddingValues(BrandoraSpacing.space4)) {
                        Column(verticalArrangement = Arrangement.spacedBy(BrandoraSpacing.space3)) {
                            Text(
                                text = stringResource(R.string.settings_theme),
                                style = MaterialTheme.typography.titleSmall
                            )
                            FlowRow(
                                horizontalArrangement =
                                    Arrangement.spacedBy(BrandoraSpacing.space2),
                                verticalArrangement =
                                    Arrangement.spacedBy(BrandoraSpacing.space2)
                            ) {
                                ThemeMode.entries.forEach { mode ->
                                    BrandoraChip(
                                        label = themeLabel(mode),
                                        selected = state.themeMode == mode,
                                        onClick = {
                                            onEvent(SettingsEvent.ThemeModeChanged(mode))
                                        }
                                    )
                                }
                            }

                            Spacer(Modifier.height(BrandoraSpacing.space1))
                            Text(
                                text = stringResource(R.string.settings_language),
                                style = MaterialTheme.typography.titleSmall
                            )
                            FlowRow(
                                horizontalArrangement =
                                    Arrangement.spacedBy(BrandoraSpacing.space2),
                                verticalArrangement =
                                    Arrangement.spacedBy(BrandoraSpacing.space2)
                            ) {
                                AppLanguage.entries.forEach { language ->
                                    BrandoraChip(
                                        label = languageLabel(language),
                                        selected = state.language == language,
                                        onClick = {
                                            onEvent(SettingsEvent.LanguageChanged(language))
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Account
                item {
                    Spacer(Modifier.height(BrandoraSpacing.space6))
                    BrandoraSectionHeader(
                        title = stringResource(R.string.settings_section_account)
                    )
                    BrandoraCard(contentPadding = PaddingValues(BrandoraSpacing.space4)) {
                        BrandoraButton(
                            text = stringResource(R.string.settings_logout),
                            onClick = { onEvent(SettingsEvent.LogoutClicked) },
                            variant = BrandoraButtonVariant.Destructive,
                            loading = state.isLoggingOut,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // About
                item {
                    Spacer(Modifier.height(BrandoraSpacing.space6))
                    BrandoraSectionHeader(title = stringResource(R.string.settings_section_about))
                    BrandoraCard(contentPadding = PaddingValues(BrandoraSpacing.space4)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = stringResource(
                                    R.string.settings_app_version,
                                    BuildConfig.VERSION_NAME
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(BrandoraSpacing.space7))
                }
            }
        }
    }

    if (state.showAddFaqDialog || state.editingFaq != null) {
        FaqFormDialog(
            faq = state.editingFaq,
            saving = state.isSavingFaq,
            onDismiss = { onEvent(SettingsEvent.DismissFaqDialog) },
            onSave = { question, answer, isActive ->
                onEvent(SettingsEvent.SaveFaqClicked(question, answer, isActive))
            }
        )
    }

    state.deletingFaq?.let {
        BrandoraDialog(
            title = stringResource(R.string.settings_faq_delete),
            onDismissRequest = { onEvent(SettingsEvent.DismissFaqDialog) },
            text = { Text(stringResource(R.string.settings_faq_delete_confirm)) },
            confirmButton = {
                BrandoraTextButton(
                    text = stringResource(R.string.settings_faq_delete),
                    onClick = { onEvent(SettingsEvent.ConfirmDeleteFaqClicked) },
                    destructive = true,
                    enabled = !state.isDeletingFaq
                )
            },
            dismissButton = {
                BrandoraTextButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = { onEvent(SettingsEvent.DismissFaqDialog) },
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        )
    }

    if (state.showLogoutConfirmDialog) {
        BrandoraDialog(
            title = stringResource(R.string.settings_logout_confirm_title),
            onDismissRequest = { onEvent(SettingsEvent.DismissLogoutDialog) },
            text = { Text(stringResource(R.string.settings_logout_confirm_message)) },
            confirmButton = {
                BrandoraTextButton(
                    text = stringResource(R.string.settings_logout),
                    onClick = { onEvent(SettingsEvent.ConfirmLogoutClicked) },
                    destructive = true,
                    enabled = !state.isLoggingOut
                )
            },
            dismissButton = {
                BrandoraTextButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = { onEvent(SettingsEvent.DismissLogoutDialog) },
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        )
    }
}

@Composable
private fun themeLabel(mode: ThemeMode): String = stringResource(
    when (mode) {
        ThemeMode.SYSTEM -> R.string.settings_theme_system
        ThemeMode.LIGHT -> R.string.settings_theme_light
        ThemeMode.DARK -> R.string.settings_theme_dark
    }
)

@Composable
private fun languageLabel(language: AppLanguage): String = stringResource(
    when (language) {
        AppLanguage.SYSTEM -> R.string.settings_language_system
        AppLanguage.ENGLISH -> R.string.settings_language_english
        AppLanguage.ARABIC -> R.string.settings_language_arabic
    }
)

@Composable
private fun SettingsTextArea(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    enabled: Boolean,
) {
    BrandoraTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        enabled = enabled,
        singleLine = false,
        minLines = 2,
        isError = value.length > SettingsLimits.NOTES,
        supportingText = if (value.length > SettingsLimits.NOTES) {
            stringResource(R.string.validation_too_long, SettingsLimits.NOTES)
        } else {
            null
        },
        maxLength = SettingsLimits.NOTES
    )
}

@Composable
private fun SettingSwitchRow(
    label: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled
        )
    }
}

@Composable
private fun FaqItemCard(
    faq: Faq,
    onActiveToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    BrandoraCard(contentPadding = PaddingValues(12.dp)) {
        Column(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = faq.question,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!faq.isActive) {
                        BrandoraStatusBadge(
                            text = stringResource(R.string.settings_faq_inactive),
                            tone = BrandoraTheme.semantic.neutral
                        )
                    }
                    Switch(
                        checked = faq.isActive,
                        onCheckedChange = onActiveToggle
                    )
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = stringResource(R.string.settings_faq_edit),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = stringResource(R.string.settings_faq_delete),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = faq.answer,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FaqFormDialog(
    faq: Faq?,
    saving: Boolean,
    onDismiss: () -> Unit,
    onSave: (question: String, answer: String, isActive: Boolean) -> Unit
) {
    var question by remember(faq) { mutableStateOf(faq?.question ?: "") }
    var answer by remember(faq) { mutableStateOf(faq?.answer ?: "") }
    var isActive by remember(faq) { mutableStateOf(faq?.isActive ?: true) }
    var questionTouched by remember(faq) { mutableStateOf(false) }
    var answerTouched by remember(faq) { mutableStateOf(false) }

    val questionValid = question.trim().length in 1..SettingsLimits.FAQ_QUESTION
    val answerValid = answer.trim().length in 1..SettingsLimits.FAQ_ANSWER
    val isValid = questionValid && answerValid

    BrandoraDialog(
        title = stringResource(
            if (faq != null) R.string.faq_dialog_edit_title
            else R.string.faq_dialog_add_title
        ),
        onDismissRequest = onDismiss,
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(BrandoraSpacing.space3)) {
                BrandoraTextField(
                    value = question,
                    onValueChange = {
                        question = it
                        questionTouched = true
                    },
                    label = stringResource(R.string.settings_faq_question),
                    enabled = !saving,
                    isError = questionTouched && !questionValid,
                    supportingText = when {
                        questionTouched && question.isBlank() ->
                            stringResource(R.string.validation_required)
                        question.length > SettingsLimits.FAQ_QUESTION ->
                            stringResource(
                                R.string.validation_too_long,
                                SettingsLimits.FAQ_QUESTION
                            )
                        else -> null
                    },
                    maxLength = SettingsLimits.FAQ_QUESTION
                )

                BrandoraTextField(
                    value = answer,
                    onValueChange = {
                        answer = it
                        answerTouched = true
                    },
                    label = stringResource(R.string.settings_faq_answer),
                    enabled = !saving,
                    singleLine = false,
                    minLines = 3,
                    isError = answerTouched && !answerValid,
                    supportingText = when {
                        answerTouched && answer.isBlank() ->
                            stringResource(R.string.validation_required)
                        answer.length > SettingsLimits.FAQ_ANSWER ->
                            stringResource(
                                R.string.validation_too_long,
                                SettingsLimits.FAQ_ANSWER
                            )
                        else -> null
                    },
                    maxLength = SettingsLimits.FAQ_ANSWER
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.settings_faq_active),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Switch(
                        checked = isActive,
                        onCheckedChange = { isActive = it },
                        enabled = !saving
                    )
                }
            }
        },
        confirmButton = {
            BrandoraTextButton(
                text = stringResource(R.string.faq_dialog_save),
                enabled = isValid && !saving,
                onClick = {
                    onSave(question.trim(), answer.trim(), isActive)
                }
            )
        },
        dismissButton = {
            BrandoraTextButton(
                text = stringResource(R.string.faq_dialog_cancel),
                onClick = onDismiss,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    )
}

@Preview(name = "Settings", showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    BrandoraTheme {
        SettingsScreen(
            state = SettingsUiState(
                settings = BusinessSettings(
                    acceptsCash = true,
                    acceptsOnlinePayment = false,
                    deliveryEnabled = true,
                    pickupEnabled = true,
                    deliveryFee = "35.00"
                ),
                acceptsCash = true,
                acceptsOnlinePayment = false,
                deliveryEnabled = true,
                pickupEnabled = true,
                deliveryFee = "35.00",
                faqs = listOf(
                    Faq(
                        "1",
                        "What are your delivery hours?",
                        "We deliver daily from 10 AM to 10 PM.",
                        0,
                        true
                    )
                ),
                isLoadingBusiness = false,
                isLoadingFaqs = false
            ),
            onEvent = {},
            onBack = {},
            snackbarHostState = remember { SnackbarHostState() }
        )
    }
}
