package com.devpaul.shared.ui.components.atoms.skeleton.news

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devpaul.shared.data.repository.SkeletonStrategy
import com.devpaul.shared.ui.components.molecules.ArticleSurface

class NewsDetailSkeleton : SkeletonStrategy {
    @Composable
    override fun Render(modifier: Modifier) {
        NewsDetailContentSkeleton(modifier)
    }
}

@Composable
fun NewsDetailContentSkeleton(modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier.fillMaxSize(), userScrollEnabled = false) {
        items(6) { NewsItemSkeleton() }
    }
}

@Composable
fun NewsItemSkeleton(modifier: Modifier = Modifier) {
    val color = newsPlaceholderColor()
    val density = LocalDensity.current
    val metadataTextHeight = with(density) { NewsLayoutMetrics.MetadataLineHeight.toDp() }
    ArticleSurface(modifier = modifier.padding(
        horizontal = NewsLayoutMetrics.ItemOuterHorizontalPadding,
        vertical = NewsLayoutMetrics.ItemOuterVerticalPadding,
    )) {
        Column(modifier = Modifier.padding(
            horizontal = NewsLayoutMetrics.ItemHorizontalPadding,
            vertical = NewsLayoutMetrics.ItemVerticalPadding,
        )) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "\n",
                    style = MaterialTheme.typography.titleMedium.copy(lineHeight = NewsLayoutMetrics.TitleLineHeight),
                    minLines = 2,
                    maxLines = 2,
                    color = Color.Transparent,
                    modifier = Modifier.fillMaxWidth().clearAndSetSemantics {},
                )
                Column(modifier = Modifier.matchParentSize(), verticalArrangement = Arrangement.SpaceAround) {
                    Box(Modifier.fillMaxWidth(0.96f).height(metadataTextHeight).background(color, RoundedCornerShape(4.dp)))
                    Box(Modifier.fillMaxWidth(0.72f).height(metadataTextHeight).background(color, RoundedCornerShape(4.dp)))
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth().heightIn(min = NewsLayoutMetrics.MetadataMinHeight),
                verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.width(56.dp).background(color, RoundedCornerShape(6.dp))) {
                    Text(text = " ", fontSize = 10.sp, lineHeight = NewsLayoutMetrics.MetadataLineHeight,
                        color = Color.Transparent, maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp).clearAndSetSemantics {})
                }
                Spacer(Modifier.width(8.dp))
                Box(Modifier.width(48.dp).height(metadataTextHeight).background(color, RoundedCornerShape(4.dp)))
                Spacer(Modifier.weight(1f))
                Box(Modifier.width(72.dp).height(metadataTextHeight).background(color, RoundedCornerShape(4.dp)))
                Spacer(Modifier.width(8.dp))
                Box(Modifier.size(18.dp).background(color, RoundedCornerShape(3.dp)))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SkeletonPreview() {
    NewsDetailContentSkeleton()
}
