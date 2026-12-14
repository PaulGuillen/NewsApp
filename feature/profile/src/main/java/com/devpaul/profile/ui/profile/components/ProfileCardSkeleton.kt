package com.devpaul.profile.ui.profile.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.localization.AppText

@Composable
internal fun ProfileCardSkeleton() {
    val transition = rememberInfiniteTransition(label = "Profile loading")
    val opacity by transition.animateFloat(
        initialValue = 0.06f,
        targetValue = 0.14f,
        animationSpec = infiniteRepeatable(tween(850), RepeatMode.Reverse),
        label = "Placeholder opacity",
    )
    val placeholder = MaterialTheme.colorScheme.onSurface.copy(alpha = opacity)
    Surface(
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = AppText.get(UiTextR.string.ui_loading_profile_1811e) },
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
        shadowElevation = 3.dp,
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(52.dp).background(placeholder, CircleShape))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.fillMaxWidth(0.65f).size(width = 140.dp, height = 18.dp)
                    .background(placeholder, RoundedCornerShape(6.dp)))
                Box(Modifier.fillMaxWidth(0.9f).size(width = 180.dp, height = 12.dp)
                    .background(placeholder, RoundedCornerShape(4.dp)))
            }
            Spacer(Modifier.width(8.dp))
            Box(Modifier.size(width = 72.dp, height = 40.dp)
                .background(placeholder, RoundedCornerShape(20.dp)))
        }
    }
}
