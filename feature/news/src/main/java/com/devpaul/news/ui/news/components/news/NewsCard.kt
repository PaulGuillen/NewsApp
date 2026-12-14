package com.devpaul.news.ui.news.components.news

import android.content.Context
import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.devpaul.core_platform.theme.BrandAccent
import com.devpaul.core_platform.theme.BrickRed
import com.devpaul.core_platform.theme.GreenDark
import com.devpaul.shared.data.datasource.NewsSavedStore
import com.devpaul.shared.data.datasource.SavedNews
import com.devpaul.shared.ui.components.atoms.skeleton.news.NewsLayoutMetrics
import com.devpaul.shared.ui.components.molecules.ArticleSurface
import kotlinx.coroutines.launch

@Composable
fun NewsCard(
    modifier: Modifier = Modifier,
    context: Context,
    title: String,
    country: String = "",
    source: String,
    category: String,
    time: String,
    url: String,
    isSelected: Boolean,
    onSelect: () -> Unit
) {

    val isDark = isSystemInDarkTheme()

    val titleColor by animateColorAsState(
        targetValue = when {
            isSelected && isDark -> BrandAccent
            isSelected && !isDark -> GreenDark
            isDark -> Color.White
            else -> Color(0xFF0F172A)
        },
        label = "title-color"
    )

    val metaColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    ArticleSurface(modifier = modifier) {
    Column(
        modifier = Modifier.fillMaxWidth()
            .clickable {
                onSelect()
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, url.toUri())
                )
            }
            .padding(horizontal = NewsLayoutMetrics.ItemHorizontalPadding, vertical = NewsLayoutMetrics.ItemVerticalPadding)
    ) {

        // 🔥 TITLE
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                lineHeight = NewsLayoutMetrics.TitleLineHeight
            ),
            color = titleColor,
            minLines = 2,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(10.dp))

        // 🔥 META ROW
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = NewsLayoutMetrics.MetadataMinHeight),
            verticalAlignment = Alignment.CenterVertically
        ) {

            SourceBadge(source)

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = category.uppercase(),
                color = metaColor,
                fontSize = 11.sp,
                lineHeight = NewsLayoutMetrics.MetadataLineHeight,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.width(6.dp))

            Text(
                text = "•",
                color = metaColor,
                lineHeight = NewsLayoutMetrics.MetadataLineHeight,
            )

            Spacer(modifier = Modifier.width(6.dp))

            Text(
                text = time,
                color = metaColor,
                fontSize = 11.sp,
                lineHeight = NewsLayoutMetrics.MetadataLineHeight,
                modifier = Modifier.widthIn(max = 144.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.width(8.dp))

            // 🔥 BOOKMARK ICON
            val inspection = LocalInspectionMode.current
            val id = url.ifBlank { title.hashCode().toString() }
            val savedListState: State<List<SavedNews>> = if (!inspection) {
                val flow = remember(context) { NewsSavedStore.getSavedNewsFlow(context) }
                flow.collectAsState(initial = emptyList())
            } else {
                remember { mutableStateOf(emptyList()) }
            }

            val savedList = savedListState.value
            val isSaved = remember(savedList, id) { savedList.any { it.id == id } }
            val scope = rememberCoroutineScope()

            val icon = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder
            val tintColor = if (isSaved) BrickRed else metaColor

            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tintColor,
                modifier = Modifier
                    .size(18.dp)
                    .clickable {
                        if (!inspection) {
                            scope.launch {
                                val saved = SavedNews(
                                    id = id,
                                    title = title,
                                    country = country,
                                    source = source,
                                    category = category,
                                    time = time,
                                    url = url
                                )
                                // always save from News screen (add/replace)
                                NewsSavedStore.saveArticle(context, saved)
                            }
                        }
                    }
            )
        }
    }

    }
}

@Composable
fun SourceBadge(source: String) {

    val color = when (source) {
        "Google" -> Color(0xFF2563EB)
        "Reddit" -> Color(0xFFF97316)
        "Delta Project" -> Color(0xFFE11D48)
        else -> Color.Gray
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = source,
            color = color,
            fontSize = 10.sp,
            lineHeight = NewsLayoutMetrics.MetadataLineHeight,
            maxLines = 1,
        )
    }
}

@Preview(name = "NewsCard - Light", showBackground = true)
@Composable
fun NewsCardPreviewLight() {
    NewsCardPreviewContent(isDark = false)
}

@Preview(name = "NewsCard - Dark", showBackground = true)
@Composable
fun NewsCardPreviewDark() {
    NewsCardPreviewContent(isDark = true)
}

@Composable
private fun NewsCardPreviewContent(isDark: Boolean) {
    var selected by remember { mutableStateOf(false) }

    val background = if (isDark)
        Color(0xFF0B0B0F)
    else
        Color(0xFFF5F7FA)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(background)
    ) {

        NewsCard(
            modifier = Modifier
                .padding(vertical = 8.dp, horizontal = 12.dp),
            context = LocalContext.current,
            title = "Bolsa de Valores de Lima cierra al alza impulsada por sector minero 🌐",
            source = "GOOGLE",
            category = "Gestión",
            time = "15min",
            url = "https://www.example.com",
            isSelected = selected,
            onSelect = { !selected }
        )

        NewsCard(
            modifier = Modifier
                .padding(vertical = 8.dp, horizontal = 12.dp),
            context = LocalContext.current,
            title = "Congreso debate nuevas medidas para reactivación de MYPES: Sectores advierten retrasos",
            source = "REDDIT",
            category = "r/perueconomy",
            time = "15min",
            url = "https://www.example.com",
            isSelected = selected,
            onSelect = { !selected }
        )

        NewsCard(
            modifier = Modifier
                .padding(vertical = 8.dp, horizontal = 12.dp),
            context = LocalContext.current,
            title = "Retiro de CTS: Todo lo que debes saber antes de disponer de tu dinero",
            source = "DELTA",
            category = "Internal Analysis",
            time = "15min",
            url = "https://www.example.com",
            isSelected = selected,
            onSelect = { !selected }
        )
    }
}
