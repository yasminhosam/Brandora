package com.yasminhosam.brandora.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yasminhosam.brandora.core.ui.theme.BrandoraTheme

/**
 * Money, rendered with tabular figures.
 *
 * The backend sends pre-formatted amount strings, so this component only
 * composes currency and amount with a non-breaking space. It never parses or
 * re-rounds the value.
 */
@Composable
fun BrandoraMoney(
    amount: String,
    modifier: Modifier = Modifier,
    currency: String? = null,
    style: TextStyle = BrandoraTheme.type.moneyM,
    color: Color = MaterialTheme.colorScheme.onSurface,
) {
    val text = if (currency.isNullOrBlank()) amount else "$currency\u00A0$amount"
    Text(
        text = text,
        style = style,
        color = color,
        maxLines = 1,
        modifier = modifier,
    )
}

/** A count or quantity, always tabular. */
@Composable
fun BrandoraQuantity(
    value: Int,
    modifier: Modifier = Modifier,
    style: TextStyle = BrandoraTheme.type.moneyS,
    color: Color = MaterialTheme.colorScheme.onSurface,
) {
    Text(
        text = value.toString(),
        style = style,
        color = color,
        maxLines = 1,
        modifier = modifier,
    )
}

/** Circular avatar with an initial, or a neutral person glyph when unnamed. */
@Composable
fun BrandoraAvatar(
    name: String?,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
) {
    val initial = name?.trim()?.firstOrNull { it.isLetter() }?.uppercase()
    val scheme = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(scheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        if (initial != null) {
            Text(
                text = initial,
                style = MaterialTheme.typography.titleMedium,
                color = scheme.onPrimaryContainer,
            )
        } else {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = null,
                tint = scheme.onPrimaryContainer,
                modifier = Modifier.size(size * 0.5f),
            )
        }
    }
}
