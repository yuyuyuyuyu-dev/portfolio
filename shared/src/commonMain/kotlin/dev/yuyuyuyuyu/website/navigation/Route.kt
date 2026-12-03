package dev.yuyuyuyuyu.website.navigation

import dev.yuyuyuyuyu.website.data.Work

sealed interface Route {
    val hash: String

    data object Top : Route {
        override val hash = "#/"
    }

    data object Gallery : Route {
        override val hash = "#/gallery"
    }

    data class WorkDetail(
        val work: Work,
    ) : Route {
        override val hash = "#/gallery/${work.name}"
    }

    data object Licenses : Route {
        override val hash = "#/licenses"
    }
}

fun routeOfHash(
    hash: String,
    works: List<Work>,
): Route {
    val path = hash.removePrefix("#").trim('/')
    val workName = path.removePrefix("gallery/")
    return when {
        path == "gallery" -> Route.Gallery
        path == "licenses" -> Route.Licenses
        workName != path -> works.find { work -> work.name == workName }?.let(Route::WorkDetail) ?: Route.Gallery
        else -> Route.Top
    }
}
