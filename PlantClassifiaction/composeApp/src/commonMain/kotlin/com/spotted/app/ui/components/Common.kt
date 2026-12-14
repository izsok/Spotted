package com.spotted.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.spotted.app.theme.SpottedColors

/** Rounded white card with a hairline border and a very soft shadow. */
@Composable
fun SpottedCard(
    modifier: Modifier = Modifier,
    color: Color = SpottedColors.Surface,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(24.dp)
    val base = modifier.shadow(6.dp, shape, ambientColor = SpottedColors.PrimaryDeep.copy(alpha = 0.12f), spotColor = SpottedColors.PrimaryDeep.copy(alpha = 0.12f))
    if (onClick != null) {
        Surface(onClick = onClick, modifier = base, shape = shape, color = color, border = BorderStroke(1.dp, SpottedColors.Border), content = content)
    } else {
        Surface(modifier = base, shape = shape, color = color, border = BorderStroke(1.dp, SpottedColors.Border), content = content)
    }
}

/** Small rounded pill label. */
@Composable
fun Pill(text: String, background: Color, foreground: Color, modifier: Modifier = Modifier) {
    Box(modifier.background(background, RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 4.dp)) {
        Text(text, style = MaterialTheme.typography.labelMedium, color = foreground)
    }
}

/** Click without a ripple, for icon-only touch targets. */
@Composable
fun Modifier.plainClickable(onClick: () -> Unit): Modifier =
    clickable(remember { MutableInteractionSource() }, indication = null, onClick = onClick)
