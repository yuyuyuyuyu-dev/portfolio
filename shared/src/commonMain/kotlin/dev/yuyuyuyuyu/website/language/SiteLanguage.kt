package dev.yuyuyuyuyu.website.language

import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.browser.document
import kotlinx.browser.window

private const val STORAGE_KEY = "language"

enum class SiteLanguage(
    val tag: String,
    val label: String,
) {
    Japanese(tag = "ja", label = "日本語"),
    English(tag = "en", label = "English"),
}

val LocalSiteLanguage = staticCompositionLocalOf { SiteLanguage.English }

fun restoreSiteLanguage(): SiteLanguage {
    val savedTag = runCatching { window.localStorage.getItem(STORAGE_KEY) }.getOrNull()
    val browserTag = window.navigator.language.substringBefore('-')
    return SiteLanguage.entries.find { language -> language.tag == savedTag }
        ?: SiteLanguage.entries.find { language -> language.tag == browserTag }
        ?: SiteLanguage.English
}

fun saveSiteLanguage(language: SiteLanguage) {
    val _ = runCatching { window.localStorage.setItem(STORAGE_KEY, language.tag) }
}

fun applySiteLanguage(language: SiteLanguage) {
    document.documentElement?.setAttribute("lang", language.tag)
    overrideBrowserLanguage(languageTag = language.tag)
}

private external fun overrideBrowserLanguage(languageTag: String)
