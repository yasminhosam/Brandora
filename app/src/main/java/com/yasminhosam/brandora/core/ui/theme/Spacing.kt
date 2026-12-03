package com.yasminhosam.brandora.core.ui.theme

import androidx.compose.ui.unit.dp

/**
 * Brandora spacing scale: a 4 dp base with an 8 dp preferred rhythm.
 *
 * Feature code should use the semantic aliases ([inline], [block], [section])
 * rather than raw numbers, so a future density change is one edit.
 */
object BrandoraSpacing {
    val space0 = 0.dp
    val space1 = 2.dp
    val space2 = 4.dp
    val space3 = 8.dp
    val space4 = 12.dp
    val space5 = 16.dp
    val space6 = 20.dp
    val space7 = 24.dp
    val space8 = 32.dp
    val space9 = 40.dp
    val space10 = 48.dp
    val space11 = 64.dp
    val space12 = 80.dp

    // Semantic rhythm
    val tight = space2
    val inline = space3
    val compact = space4
    val block = space5
    val section = space7
    val page = space9

    // Gutters
    val phoneGutter = space5
    val tabletGutter = space7
    val authGutter = space7
    val cardPadding = space5
    val summaryCardPadding = space6

    // Layout constants
    val contentMaxWidth = 720.dp
    val formMaxWidth = 560.dp
    val dialogMaxWidth = 560.dp
    val sheetMaxWidth = 640.dp
    val touchTarget = 48.dp
    val listRowMinHeight = 72.dp
    val dividerInset = 72.dp

    /** Clearance for the bottom navigation bar and a FAB. */
    val bottomBarClearance = space12
    val bottomContentPadding = space7
}
