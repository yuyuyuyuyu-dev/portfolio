package dev.yuyuyuyuyu.website

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
