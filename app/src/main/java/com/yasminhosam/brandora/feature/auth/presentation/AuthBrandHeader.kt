package com.yasminhosam.brandora.feature.auth.presentation

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.ui.theme.BrandoraTheme

/**
 * Centered Brandora mark shown at the top of every auth screen, above the title.
 *
 * The square artwork has explicit light and dark drawables (light: terracotta mark on
 * transparent; dark: apricot mark on transparent). The variant is picked from the app's
 * resolved theme rather than the system night qualifier, so the mark stays in sync with
 * the screen even when the user overrides the theme in Settings.
 *
 * Sizing: the 108x108 canvas carries transparent padding around the mark. Scaling it
 * with [ContentScale.Fit] into the existing 160x96dp header box keeps the entire mark
 * visible and centered without changing auth screen spacing.
 */
@Composable
fun AuthBrandHeader(modifier: Modifier = Modifier) {
    val mark = if (BrandoraTheme.isDark) {
        R.drawable.ic_brandora_logo_compact_dark
    } else {
        R.drawable.ic_brandora_logo_compact
    }
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Image(
            // The mark represents the brand name, so announce it once when TalkBack
            // enters the screen.
            painter = painterResource(mark),
            contentDescription = stringResource(R.string.app_name),
            // autoMirrored was removed from the vectors so the mark does not flip in Arabic.
            contentScale = ContentScale.Fit,
            alignment = Alignment.TopCenter,
            modifier = Modifier.width(160.dp).height(96.dp)
        )
    }
}

/**
 * Renders the header on the real dark surface (the app theme resolves to dark in the
 * preview) so the contrast can be judged in the Android Studio preview pane without
 * running the app.
 */
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AuthBrandHeaderDarkPreview() {
    BrandoraTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            AuthBrandHeader()
        }
    }
}
