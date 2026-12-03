package com.yasminhosam.brandora.core.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.ui.theme.BrandoraShapes
import com.yasminhosam.brandora.core.ui.theme.BrandoraSpacing
import com.yasminhosam.brandora.core.ui.theme.BrandoraTheme
import com.yasminhosam.brandora.core.ui.theme.StatusStyle

// ---------------------------------------------------------------------------
// Empty state
// ---------------------------------------------------------------------------

@Composable
fun BrandoraEmptyState(
    title: String,
    modifier: Modifier = Modifier,
    body: String? = null,
    icon: ImageVector? = null,
    primaryAction: (@Composable () -> Unit)? = null,
    secondaryAction: (@Composable () -> Unit)? = null,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 280.dp)
            .padding(BrandoraSpacing.space7),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(BrandoraSpacing.space3),
            modifier = Modifier.widthIn(max = 320.dp),
        ) {
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(32.dp),
                    )
                }
                Spacer(Modifier.height(BrandoraSpacing.space2))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            if (body != null) {
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            if (primaryAction != null || secondaryAction != null) {
                Spacer(Modifier.height(BrandoraSpacing.space2))
                primaryAction?.invoke()
                secondaryAction?.invoke()
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Error state and banner
// ---------------------------------------------------------------------------

@Composable
fun BrandoraErrorState(
    title: String,
    modifier: Modifier = Modifier,
    body: String? = null,
    onRetry: (() -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    retryLabel: String = stringResource(R.string.action_retry),
    backLabel: String = stringResource(R.string.action_back),
) {
    BrandoraEmptyState(
        title = title,
        body = body,
        modifier = modifier,
        icon = Icons.Filled.Warning,
        primaryAction = if (onRetry != null) {
            { BrandoraButton(text = retryLabel, onClick = onRetry) }
        } else {
            null
        },
        secondaryAction = if (onBack != null) {
            { BrandoraTextButton(text = backLabel, onClick = onBack) }
        } else {
            null
        },
    )
}

@Composable
fun BrandoraBanner(
    message: String,
    modifier: Modifier = Modifier,
    tone: StatusStyle = BrandoraTheme.semantic.info,
    action: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(BrandoraShapes.md)
            .background(tone.container)
            .padding(horizontal = BrandoraSpacing.space4, vertical = BrandoraSpacing.space3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = tone.content,
            modifier = Modifier.weight(1f),
        )
        if (action != null) {
            Spacer(Modifier.width(BrandoraSpacing.space2))
            action()
        }
    }
}

@Composable
fun BrandoraErrorBanner(
    message: String,
    modifier: Modifier = Modifier,
    tone: StatusStyle = BrandoraTheme.semantic.danger,
    onRetry: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    retryLabel: String = stringResource(R.string.action_retry),
    dismissLabel: String = stringResource(R.string.action_dismiss),
) {
    val actions: (@Composable () -> Unit)? = if (onRetry == null && onDismiss == null) {
        null
    } else {
        {
            if (onRetry != null) {
                BrandoraTextButton(
                    text = retryLabel,
                    onClick = onRetry,
                    contentColor = tone.content,
                )
            }
            if (onDismiss != null) {
                BrandoraTextButton(
                    text = dismissLabel,
                    onClick = onDismiss,
                    contentColor = tone.content,
                )
            }
        }
    }
    BrandoraBanner(message = message, modifier = modifier, tone = tone, action = actions)
}

/**
 * The only dialog surface: 24 dp corners, no tonal elevation, a text action
 * row. Feature code passes [BrandoraTextButton]s as the actions.
 */
@Composable
fun BrandoraDialog(
    title: String,
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    text: (@Composable () -> Unit)? = null,
    dismissButton: (@Composable () -> Unit)? = null,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier.widthIn(max = BrandoraSpacing.dialogMaxWidth),
        shape = BrandoraShapes.xl,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        text = text,
        confirmButton = confirmButton,
        dismissButton = dismissButton,
    )
}

/**
 * The only bottom-sheet surface: 24 dp top corners, paper fill, no tonal
 * elevation. Use it for customer/product/sheet detail, not for actions that
 * fit in a dialog.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandoraBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        shape = BrandoraShapes.sheet,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 0.dp,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        content = content,
    )
}

// ---------------------------------------------------------------------------
// Skeletons
// ---------------------------------------------------------------------------

@Composable
private fun rememberShimmerBrush(): Brush {
    val transition = rememberInfiniteTransition(label = "brandora-shimmer")
    val progress by
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1_400, easing = LinearEasing)),
            label = "brandora-shimmer-progress",
        )
    val base = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
    val highlight = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    val shift = 3_000f * progress
    return Brush.linearGradient(
        colors = listOf(base, highlight, base),
        start = Offset(-1_500f + shift, 0f),
        end = Offset(500f + shift, 0f),
    )
}

@Composable
fun BrandoraSkeleton(
    modifier: Modifier = Modifier,
    shape: Shape = BrandoraShapes.xs,
) {
    Box(modifier.background(rememberShimmerBrush(), shape))
}

/** A list placeholder that matches [BrandoraLedgerRow]'s height and rhythm. */
@Composable
fun BrandoraLoadingList(
    modifier: Modifier = Modifier,
    rows: Int = 5,
    showLeading: Boolean = true,
) {
    Column(modifier.fillMaxWidth()) {
        repeat(rows) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = BrandoraSpacing.listRowMinHeight)
                    .padding(
                        horizontal = BrandoraSpacing.block,
                        vertical = BrandoraSpacing.space4,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showLeading) {
                    BrandoraSkeleton(
                        modifier = Modifier.size(40.dp),
                        shape = CircleShape,
                    )
                    Spacer(Modifier.width(BrandoraSpacing.space4))
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(BrandoraSpacing.space2),
                ) {
                    BrandoraSkeleton(Modifier.fillMaxWidth(0.55f).height(14.dp))
                    BrandoraSkeleton(Modifier.fillMaxWidth(0.35f).height(12.dp))
                }
                Spacer(Modifier.width(BrandoraSpacing.space4))
                BrandoraSkeleton(Modifier.width(56.dp).height(14.dp))
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Snackbar
// ---------------------------------------------------------------------------

@Composable
fun BrandoraSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    SnackbarHost(hostState = hostState, modifier = modifier) { data ->
        Snackbar(
            shape = BrandoraShapes.md,
            containerColor = scheme.inverseSurface,
            contentColor = scheme.inverseOnSurface,
            actionContentColor = scheme.inversePrimary,
            snackbarData = data,
        )
    }
}
