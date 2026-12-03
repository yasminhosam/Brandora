package com.yasminhosam.brandora.feature.profile.domain.model

object ProfileLimits {
    const val NAME = 200
    const val CATEGORY = 200
    const val PHONE = 50
    const val ADDRESS = 1_000
    const val DESCRIPTION = 5_000

    const val LOGO_BYTES = 10_000_000L
    const val LOGO_PIXELS = 25_000_000L

    val LOGO_MIME_TYPES = setOf("image/jpeg", "image/jpg", "image/png", "image/webp")
}
