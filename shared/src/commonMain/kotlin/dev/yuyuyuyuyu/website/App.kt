package dev.yuyuyuyuyu.website

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.yuyuyuyuyu.website.data.works
import dev.yuyuyuyuyu.website.language.LocalSiteLanguage
import dev.yuyuyuyuyu.website.language.SiteLanguage
import dev.yuyuyuyuyu.website.language.applySiteLanguage
import dev.yuyuyuyuyu.website.language.restoreSiteLanguage
import dev.yuyuyuyuyu.website.language.saveSiteLanguage
import dev.yuyuyuyuyu.website.navigation.Route
import dev.yuyuyuyuyu.website.navigation.openInBrowser
import dev.yuyuyuyuyu.website.navigation.rememberBrowserRoute
import dev.yuyuyuyuyu.website.ui.gallery.GalleryScreen
import dev.yuyuyuyuyu.website.ui.licenses.LicensesScreen
import dev.yuyuyuyuyu.website.ui.theme.WebsiteTheme
import dev.yuyuyuyuyu.website.ui.top.TopScreen
import dev.yuyuyuyuyu.website.ui.work.WorkDetailScreen

@Composable
fun App() {
    val route by rememberBrowserRoute(works = works)
    var language by remember { mutableStateOf(restoreSiteLanguage().also(::applySiteLanguage)) }
    val selectLanguage = { selectedLanguage: SiteLanguage ->
        applySiteLanguage(language = selectedLanguage)
        saveSiteLanguage(language = selectedLanguage)
        language = selectedLanguage
    }

    CompositionLocalProvider(LocalSiteLanguage provides language) {
        key(language, route) {
            WebsiteTheme {
                when (val currentRoute = route) {
                    Route.Top -> {
                        TopScreen(works = works, onNavigate = ::openInBrowser, onSelectLanguage = selectLanguage)
                    }

                    Route.Gallery -> {
                        GalleryScreen(works = works, onNavigate = ::openInBrowser, onSelectLanguage = selectLanguage)
                    }

                    is Route.WorkDetail -> {
                        WorkDetailScreen(
                            work = currentRoute.work,
                            onNavigate = ::openInBrowser,
                            onSelectLanguage = selectLanguage,
                        )
                    }

                    Route.Licenses -> {
                        LicensesScreen(onNavigate = ::openInBrowser, onSelectLanguage = selectLanguage)
                    }
                }
            }
        }
    }
}
