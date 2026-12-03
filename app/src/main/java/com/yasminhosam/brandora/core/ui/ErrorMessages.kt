package com.yasminhosam.brandora.core.ui

import androidx.annotation.StringRes
import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.network.ApiErrorType
import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.core.network.ConversationErrorCodes
import com.yasminhosam.brandora.core.network.ExecuteErrorCodes
import com.yasminhosam.brandora.core.network.ImportErrorCodes
import com.yasminhosam.brandora.core.network.OrderErrorCodes
import com.yasminhosam.brandora.core.network.StandardTargets
import com.yasminhosam.brandora.core.network.ValidationErrorCodes

/**
 * Single ApiErrorType-to-message mapping. The `when` is exhaustive without `else`, so a new error
 * type fails compilation until it gets a message in both languages.
 */
@StringRes
fun ApiErrorType.messageRes(): Int =
    when (this) {
        ApiErrorType.NETWORK -> R.string.error_network
        ApiErrorType.TIMEOUT -> R.string.error_timeout
        ApiErrorType.UNAUTHORIZED -> R.string.error_unauthorized
        ApiErrorType.BAD_REQUEST -> R.string.error_bad_request
        ApiErrorType.NOT_FOUND -> R.string.error_not_found
        ApiErrorType.CONFLICT -> R.string.error_conflict
        ApiErrorType.FILE_TOO_LARGE -> R.string.error_file_too_large
        ApiErrorType.INVALID_FILE_TYPE -> R.string.error_invalid_file_type
        ApiErrorType.AUTH_RATE_LIMITED -> R.string.error_auth_rate_limited
        ApiErrorType.AUTH_RATE_LIMIT_UNAVAILABLE -> R.string.error_auth_rate_limit_unavailable
        ApiErrorType.AUTH_EMAIL_UNAVAILABLE -> R.string.error_auth_email_unavailable
        ApiErrorType.SERVER -> R.string.error_server
        ApiErrorType.UNKNOWN -> R.string.error_unknown
    }

/** Countdown copy for a running rate-limit cooldown; takes the remaining seconds. */
@StringRes
fun ApiErrorType.cooldownMessageRes(): Int =
    when (this) {
        ApiErrorType.AUTH_RATE_LIMITED -> R.string.auth_rate_limited_retry
        ApiErrorType.AUTH_RATE_LIMIT_UNAVAILABLE -> R.string.auth_rate_limit_unavailable_retry
        else -> messageRes()
    }

/**
 * Message for a failed ApiResult: the backend's stable code wins when this app knows it,
 * otherwise the coarse ApiErrorType message decides. Errors without a code (NETWORK,
 * TIMEOUT, local validation) fall through to the type automatically.
 */
@StringRes
fun ApiResult.Error.messageRes(): Int = specificCodeMessageRes() ?: type.messageRes()

// Stable backend codes from api-errors.md; an unknown or renamed code falls back to the
// type message so a mismatch degrades to today's generic text instead of failing.
@StringRes
private fun ApiResult.Error.specificCodeMessageRes(): Int? =
    when (errorCode) {
        // 404 causes: say WHICH resource is gone instead of the generic not-found text.
        "BUSINESS_NOT_FOUND" -> R.string.error_business_not_found
        "BUSINESS_FAQ_NOT_FOUND" -> R.string.error_faq_not_found
        ImportErrorCodes.IMPORT_JOB_NOT_FOUND -> R.string.mapping_error_job_gone
        "PRODUCT_NOT_FOUND" -> R.string.error_product_not_found
        "VARIANT_NOT_FOUND" -> R.string.error_variant_not_found
        "PRODUCT_IMAGE_NOT_FOUND" -> R.string.error_product_image_not_found
        ConversationErrorCodes.CONVERSATION_NOT_FOUND -> R.string.chat_error_conversation_gone
        ConversationErrorCodes.WHATSAPP_WINDOW_CLOSED -> R.string.chat_error_window_closed
        // Business Profile & Logo errors
        "BUSINESS_LOGO_INVALID" -> R.string.error_business_logo_invalid
        "BUSINESS_LOGO_TOO_LARGE" -> R.string.error_file_too_large
        "BUSINESS_LOGO_UNAVAILABLE" -> R.string.error_business_logo_unavailable
        // Orders: each stable code gets its own explanation so the owner knows what to do next.
        OrderErrorCodes.VALIDATION_ERROR -> R.string.error_bad_request
        OrderErrorCodes.MESSAGE_NOT_FOUND -> R.string.order_error_message_not_found
        OrderErrorCodes.ORDER_NOT_FOUND -> R.string.order_error_not_found
        OrderErrorCodes.ORDER_ITEM_UNAVAILABLE -> R.string.order_error_item_unavailable
        OrderErrorCodes.ORDER_NOT_PENDING -> R.string.order_error_not_pending
        OrderErrorCodes.ORDER_NOT_IN_PROGRESS -> R.string.order_error_not_in_progress
        OrderErrorCodes.ORDER_VERSION_CONFLICT -> R.string.order_error_version_conflict
        OrderErrorCodes.ORDER_PRICE_CHANGED -> R.string.order_error_price_changed
        OrderErrorCodes.INVENTORY_INSUFFICIENT_STOCK -> R.string.order_error_insufficient_stock
        OrderErrorCodes.INVENTORY_CONFLICT -> R.string.order_error_inventory_conflict
        OrderErrorCodes.INVENTORY_INACTIVE -> R.string.order_error_inventory_inactive
        "EXCEL_SHEET_NOT_FOUND",
        "EXCEL_HEADER_NOT_FOUND" -> R.string.error_excel_structure
        // Upload/analyze file problems: name the file issue, not "some data is invalid".
        "EXCEL_FILE_REQUIRED",
        "EXCEL_FILE_UNSUPPORTED" -> R.string.error_invalid_file_type
        "EXCEL_FILE_INVALID",
        "EXCEL_FILE_UNREADABLE" -> R.string.error_excel_invalid
        "EXCEL_FILE_TOO_LARGE" -> R.string.error_file_too_large
        else -> null
    }

@StringRes
fun String?.mappingErrorRes(): Int =
    when (this) {
        ImportErrorCodes.MAPPING_NAME_REQUIRED,
        ImportErrorCodes.MAPPING_TYPE_INVALID,
        ImportErrorCodes.MAPPING_TARGET_MUST_BE_NULL,
        ImportErrorCodes.VALIDATION_ERROR -> R.string.mapping_error_invalid
        ImportErrorCodes.MAPPING_SOURCE_INVALID,
        ImportErrorCodes.MAPPING_SOURCE_DUPLICATE -> R.string.mapping_error_source
        ImportErrorCodes.MAPPING_STANDARD_TARGET_INVALID,
        ImportErrorCodes.MAPPING_STANDARD_TARGET_DUPLICATE -> R.string.mapping_error_target
        ImportErrorCodes.MAPPING_ATTRIBUTE_TARGET_INVALID,
        ImportErrorCodes.MAPPING_ATTRIBUTE_TARGET_DUPLICATE -> R.string.mapping_error_key
        ImportErrorCodes.IMPORT_NOT_AWAITING_MAPPING,
        ImportErrorCodes.IMPORT_MAPPING_CHANGED -> R.string.mapping_error_stale
        ImportErrorCodes.IMPORT_JOB_NOT_FOUND -> R.string.mapping_error_job_gone
        ImportErrorCodes.IMPORT_WORKBOOK_UNAVAILABLE,
        ImportErrorCodes.IMPORT_WORKBOOK_READ_FAILED -> R.string.mapping_error_file_gone
        else -> R.string.mapping_error_unknown
    }

/**
 * Per-field validation message, keyed by the backend's stable code. Known codes are explicit so a
 * renamed code is caught here; the fallback keeps an unrecognized backend code displayable.
 */
@StringRes
fun String.validationErrorRes(): Int =
    when (this) {
        ValidationErrorCodes.REQUIRED -> R.string.validation_error_required
        ValidationErrorCodes.TEXT_TOO_LONG -> R.string.validation_error_too_long
        ValidationErrorCodes.INVALID_DECIMAL -> R.string.validation_error_decimal
        ValidationErrorCodes.INVALID_INTEGER -> R.string.validation_error_integer
        ValidationErrorCodes.DUPLICATE_EXTERNAL_KEY -> R.string.validation_error_duplicate_sku
        else -> R.string.validation_error_field_generic
    }

/** Human label for a raw field key (e.g. "basePrice"), reusing the mapping target labels. */
@StringRes
fun String.fieldLabelRes(): Int =
    when (this) {
        StandardTargets.NAME -> R.string.mapping_target_name
        StandardTargets.EXTERNAL_KEY -> R.string.mapping_target_external_key
        StandardTargets.DESCRIPTION -> R.string.mapping_target_description
        StandardTargets.CATEGORY -> R.string.mapping_target_category
        StandardTargets.SKU -> R.string.mapping_target_sku
        StandardTargets.UNIT_PRICE -> R.string.mapping_target_unit_price
        StandardTargets.BASE_PRICE -> R.string.mapping_target_base_price
        StandardTargets.STOCK_QUANTITY -> R.string.mapping_target_stock_quantity
        else -> R.string.validation_field_generic
    }

/** Message for a valid row that failed during execution, keyed by its job-level code. */
@StringRes
fun String.executeErrorRes(): Int = when (this) {
        ExecuteErrorCodes.EXECUTION_CONFLICT -> R.string.result_error_execution_conflict
        else -> R.string.result_error_execution_generic
    }
