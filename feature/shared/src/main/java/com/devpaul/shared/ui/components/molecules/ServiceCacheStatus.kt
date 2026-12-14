package com.devpaul.shared.ui.components.molecules

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devpaul.core_data.cache.ServiceCache
import com.devpaul.core_platform.R
import com.devpaul.core_platform.localization.AppText
import com.devpaul.core_platform.localization.retryDelayText
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.delay
import org.koin.compose.koinInject

@Composable
fun ServiceCacheStatus(prefix: String, onRefresh: (() -> Unit)? = null, busy: Boolean = false) {
    val cache: ServiceCache = koinInject()
    val statuses by cache.statuses.collectAsState()
    val entries = statuses.filterKeys { it.startsWith(prefix) }.values
    val lastUpdate = entries.mapNotNull { it.updatedAt }.minOrNull()
    val retry = entries.mapNotNull { it.retryAt }.maxOrNull()
    var now by remember(retry) { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(retry) {
        while (retry != null && now < retry) {
            delay(1_000)
            now = System.currentTimeMillis()
        }
    }
    val formatter = DateTimeFormatter.ofPattern("dd/MM HH:mm", AppText.locale).withZone(ZoneId.of("America/Lima"))
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = lastUpdate?.let {
                    AppText.get(R.string.cache_updated_compact, formatter.format(Instant.ofEpochMilli(it)))
                } ?: AppText.get(R.string.cache_not_updated),
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            onRefresh?.let { refresh ->
                TextButton(onClick = refresh, enabled = !busy,
                    contentPadding = PaddingValues(horizontal = 4.dp)) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(AppText.get(R.string.cache_refresh), maxLines = 1,
                        style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        retry?.let {
            Text(retryDelayText(it, now), fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
        }

    }
}
