package com.yasminhosam.brandora.feature.profile.domain.repository

import com.yasminhosam.brandora.feature.profile.domain.model.LogoFileResult

/** Reads and validates a picked logo on a background dispatcher before uploading it. */
interface LogoFileReader {
    suspend fun read(uri: String): LogoFileResult
}
