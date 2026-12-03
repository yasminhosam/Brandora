package com.yasminhosam.brandora.core.ui.theme

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Brandora shape scale.
 *
 * Buttons are 12 dp, never pills: the squared corner is the "ledger" signal.
 * Status badges are pills so they read as labels, not actions.
 */
object BrandoraShapes {
    val none: CornerBasedShape = RoundedCornerShape(0.dp)
    val xs: CornerBasedShape = RoundedCornerShape(4.dp)
    val sm: CornerBasedShape = RoundedCornerShape(8.dp)
    val md: CornerBasedShape = RoundedCornerShape(12.dp)
    val lg: CornerBasedShape = RoundedCornerShape(16.dp)
    val xl: CornerBasedShape = RoundedCornerShape(24.dp)
    val full: CornerBasedShape = RoundedCornerShape(999.dp)

    /** Bottom sheets round only their top corners. */
    val sheet: CornerBasedShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)

    /** Banners and inline callouts use the card radius. */
    val banner: CornerBasedShape = md

    /** Chat bubble for incoming messages: a 4 dp tail on the start side. */
    val bubbleIn: CornerBasedShape = RoundedCornerShape(
        topStart = 4.dp,
        topEnd = 16.dp,
        bottomEnd = 16.dp,
        bottomStart = 16.dp,
    )

    /** Chat bubble for outgoing messages: a 4 dp tail on the end side. */
    val bubbleOut: CornerBasedShape = RoundedCornerShape(
        topStart = 16.dp,
        topEnd = 4.dp,
        bottomEnd = 16.dp,
        bottomStart = 16.dp,
    )
}

/** Material 3 role mapping. Keep in sync with [BrandoraShapes]. */
internal val BrandoraMaterialShapes = Shapes(
    extraSmall = BrandoraShapes.xs,
    small = BrandoraShapes.sm,
    medium = BrandoraShapes.md,
    large = BrandoraShapes.lg,
    extraLarge = BrandoraShapes.xl,
)
