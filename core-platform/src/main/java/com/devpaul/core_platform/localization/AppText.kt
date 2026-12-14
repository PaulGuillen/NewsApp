package com.devpaul.core_platform.localization

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.os.LocaleListCompat
import java.util.Locale

/** Resource access for strings produced outside a composable, including ViewModels. */
object AppText {
    private var application: Context? = null
    private var languageTag by mutableStateOf<String?>(null)

    fun initialize(context: Context) {
        application = context.applicationContext
    }

    fun refreshLanguage(context: Context) {
        initialize(context)
        languageTag = AppCompatDelegate.getApplicationLocales()[0]?.toLanguageTag()
            ?: context.resources.configuration.locales[0].toLanguageTag()
    }

    internal fun selectLanguage(tag: String) {
        languageTag = tag.takeUnless { it == "system" }
            ?: Resources.getSystem().configuration.locales[0].toLanguageTag()
    }

    val locale: Locale
        get() {
            val selected = languageTag?.let(Locale::forLanguageTag)
                ?: AppCompatDelegate.getApplicationLocales()[0] ?: Locale.getDefault()
            return if (selected.language in listOf("es", "en")) selected else Locale.forLanguageTag("es")
        }

    fun get(@StringRes resource: Int, vararg arguments: Any?): String {
        // Pure JVM validation tests do not create an Android Application.
        val context = application ?: return ""
        val configuration = Configuration(context.resources.configuration).apply { setLocale(locale) }
        val resources = context.createConfigurationContext(configuration).resources
        return if (arguments.isEmpty()) resources.getString(resource)
        else resources.getString(resource, *arguments)
    }
}

object AppLanguage {
    fun selected(): String = AppCompatDelegate.getApplicationLocales().toLanguageTags().ifEmpty { "system" }

    fun select(tag: String) {
        require(tag in listOf("system", "es", "en"))
        AppCompatDelegate.setApplicationLocales(
            if (tag == "system") LocaleListCompat.getEmptyLocaleList()
            else LocaleListCompat.forLanguageTags(tag),
        )
        AppText.selectLanguage(tag)
    }
}
