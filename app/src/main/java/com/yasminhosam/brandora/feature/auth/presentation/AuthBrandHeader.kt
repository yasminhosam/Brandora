package com.yasminhosam.brandora.feature.auth.presentation

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yasminhosam.brandora.core.ui.components.BrandoraLogo
import com.yasminhosam.brandora.core.ui.theme.BrandoraTheme

/**
 * Centered Brandora logo and name shown at the top of every auth screen, above the title.
 *
 * The shared [BrandoraLogo] picks the light/dark artwork from the app's resolved theme, so
 * the mark stays in sync with the screen even when the user overrides the theme in Settings.
 */
@Composable
fun AuthBrandHeader(modifier: Modifier = Modifier) {
    BrandoraLogo(modifier = modifier.fillMaxWidth())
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
