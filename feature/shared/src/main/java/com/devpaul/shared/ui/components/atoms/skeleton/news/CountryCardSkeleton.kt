package com.devpaul.shared.ui.components.atoms.skeleton.news

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devpaul.shared.data.repository.SkeletonStrategy

class CountryCardSkeleton : SkeletonStrategy {
    @Composable
    override fun Render(modifier: Modifier) {
        CountryCardSkeletonContent(modifier)
    }
}

@Composable
fun CountryCardSkeletonContent(modifier: Modifier = Modifier) {
    val color = newsPlaceholderColor()
    Row(modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(4) {
            Row(modifier = Modifier.width(116.dp).heightIn(min = NewsLayoutMetrics.CountryMinHeight)
                .background(color.copy(alpha = color.alpha * 0.45f), RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = NewsLayoutMetrics.CountryVerticalPadding),
                verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(NewsLayoutMetrics.CountryIconSize).background(color, CircleShape))
                Spacer(Modifier.width(8.dp))
                Box(Modifier.weight(1f)) {
                    Text(text = " ", fontSize = 12.sp, lineHeight = NewsLayoutMetrics.CountryLabelLineHeight,
                        color = Color.Transparent, maxLines = 1, modifier = Modifier.clearAndSetSemantics {})
                    Box(Modifier.fillMaxWidth().height(12.dp).align(Alignment.Center)
                        .background(color, RoundedCornerShape(4.dp)))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CountryCardSkeletonPreview() {
    CountryCardSkeletonContent()
}
