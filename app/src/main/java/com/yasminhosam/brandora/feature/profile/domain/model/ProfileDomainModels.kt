package com.yasminhosam.brandora.feature.profile.domain.model

import com.yasminhosam.brandora.core.model.PatchField

data class BusinessProfileDetail(
    val id: String,
    val name: String,
    val description: String? = null,
    val category: String? = null,
    val phone: String? = null,
    val address: String? = null,
    val logoUrl: String? = null
)

data class UpdateProfileInput(
    val name: PatchField<String> = PatchField.Unchanged,
    val description: PatchField<String> = PatchField.Unchanged,
    val category: PatchField<String> = PatchField.Unchanged,
    val phone: PatchField<String> = PatchField.Unchanged,
    val address: PatchField<String> = PatchField.Unchanged
)

data class LogoResult(
    val logoUrl: String?
)

/** Result of reading a picked image before any bytes are uploaded. */
sealed interface LogoFileResult {
    data class Success(val bytes: ByteArray, val mimeType: String) : LogoFileResult
    data object InvalidType : LogoFileResult
    data object TooLarge : LogoFileResult
    data object TooManyPixels : LogoFileResult
    data object Unreadable : LogoFileResult
}
