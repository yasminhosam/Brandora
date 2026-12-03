package com.yasminhosam.brandora.core.network

import kotlinx.serialization.json.JsonObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

/** A PATCH body that already carries explicit nulls where a field must be cleared. */
fun JsonObject.toJsonRequestBody(): RequestBody =
    toString().toRequestBody("application/json".toMediaType())
