package dev.yuyuyuyuyu.website.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import dev.yuyuyuyuyu.website.data.Work
import kotlinx.browser.window
import org.w3c.dom.events.Event

@Composable
fun rememberBrowserRoute(works: List<Work>): State<Route> {
    val route = remember(works) { mutableStateOf(routeOfHash(hash = window.location.hash, works = works)) }
    DisposableEffect(works) {
        val onHashChange: (Event) -> Unit = { route.value = routeOfHash(hash = window.location.hash, works = works) }
        window.addEventListener(type = "hashchange", callback = onHashChange)
        onDispose { window.removeEventListener(type = "hashchange", callback = onHashChange) }
    }
    return route
}

fun openInBrowser(route: Route) {
    window.location.hash = route.hash
}
