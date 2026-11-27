package ru.ttravel.app

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform