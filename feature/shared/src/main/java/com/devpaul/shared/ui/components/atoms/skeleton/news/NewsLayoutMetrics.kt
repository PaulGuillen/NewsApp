package com.devpaul.shared.ui.components.atoms.skeleton.news

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object NewsLayoutMetrics {
    val CountryMinHeight = 44.dp
    val CountryIconSize = 22.dp
    val CountryLabelLineHeight = 16.sp
    val CountryVerticalPadding = 10.dp
    val ItemOuterHorizontalPadding = 12.dp
    val ItemOuterVerticalPadding = 8.dp
    val ItemHorizontalPadding = 16.dp
    val ItemVerticalPadding = 14.dp
    val TitleLineHeight = 22.sp
    val MetadataLineHeight = 14.sp
    val MetadataMinHeight = 24.dp
}

@Composable
internal fun newsPlaceholderColor(): Color {
    val transition = rememberInfiniteTransition(label = "News skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.06f,
        targetValue = 0.13f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "News placeholder opacity",
    )
    return MaterialTheme.colorScheme.onSurface.copy(alpha = alpha)
}
