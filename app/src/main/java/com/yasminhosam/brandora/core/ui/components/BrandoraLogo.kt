package com.yasminhosam.brandora.core.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.ui.theme.BrandoraSpacing
import com.yasminhosam.brandora.core.ui.theme.BrandoraTheme

/**
 * Centered app logo with the Brandora name underneath it.
 *
 * The square artwork has explicit light and dark drawables (light: terracotta mark on
 * transparent; dark: apricot mark on transparent). The variant is picked from the app's
 * resolved theme rather than the system night qualifier, so the mark stays in sync with
 * the screen even when the user overrides the theme in Settings.
 *
 * The name is rendered as text rather than baked into the artwork so it follows the
 * active typography and remains readable in both light and dark themes.
 */
@Composable
fun BrandoraLogo(modifier: Modifier = Modifier) {
    val mark = if (BrandoraTheme.isDark) {
        R.drawable.ic_brandora_logo_compact_dark
    } else {
        R.drawable.ic_brandora_logo_compact
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(mark),
            // The visible name below already announces the brand, so the mark is decorative.
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.width(160.dp).height(96.dp),
        )
        Spacer(Modifier.height(BrandoraSpacing.space3))
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}
