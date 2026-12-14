package com.devpaul.core_platform.localization

import android.content.Context
import android.content.ContextWrapper
import android.content.res.AssetManager
import android.content.res.Configuration
import android.content.res.Resources
import android.view.LayoutInflater
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext

/** Updates Compose and ordinary context.getString calls without replacing the Activity. */
@Composable
fun AppLocalization(content: @Composable () -> Unit) {
    val base = LocalContext.current
    val current = LocalConfiguration.current
    val locale = AppText.locale
    val configuration = remember(current, locale) {
        Configuration(current).apply { setLocale(locale) }
    }
    val context = remember(base, configuration) { LocalizedContext(base, configuration) }
    CompositionLocalProvider(
        LocalContext provides context,
        LocalConfiguration provides configuration,
        content = content,
    )
}

/** Keep the Activity in the wrapper chain for navigation, permissions and account pickers. */
private class LocalizedContext(base: Context, configuration: Configuration) : ContextWrapper(base) {
    private val localized = base.createConfigurationContext(configuration)
    override fun getResources(): Resources = localized.resources
    override fun getAssets(): AssetManager = localized.assets
    override fun getSystemService(name: String): Any? =
        if (name == Context.LAYOUT_INFLATER_SERVICE) {
            LayoutInflater.from(baseContext).cloneInContext(this)
        } else super.getSystemService(name)
}
