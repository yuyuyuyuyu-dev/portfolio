package dev.yuyuyuyuyu.website

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.yuyuyuyuyu.website.data.Work
import dev.yuyuyuyuyu.website.data.works
import dev.yuyuyuyuyu.website.ui.gallery.GalleryScreen
import dev.yuyuyuyuyu.website.ui.theme.WebsiteTheme
import dev.yuyuyuyuyu.website.ui.top.TopScreen
import dev.yuyuyuyuyu.website.ui.work.WorkDetailScreen

private sealed interface Screen {
    data object Top : Screen

    data object Gallery : Screen

    data class WorkDetail(
        val work: Work,
    ) : Screen
}

@Composable
fun App() {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Top) }
    val openTop = { currentScreen = Screen.Top }
    val openGallery = { currentScreen = Screen.Gallery }

    WebsiteTheme {
        when (val screen = currentScreen) {
            Screen.Top -> {
                TopScreen(onOpenTop = openTop, onOpenGallery = openGallery)
            }

            Screen.Gallery -> {
                GalleryScreen(
                    works = works,
                    onOpenTop = openTop,
                    onOpenGallery = openGallery,
                    onOpenWork = { work -> currentScreen = Screen.WorkDetail(work = work) },
                )
            }

            is Screen.WorkDetail -> {
                WorkDetailScreen(work = screen.work, onOpenTop = openTop, onOpenGallery = openGallery)
            }
        }
    }
}
