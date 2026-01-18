package com.manway.taskmine

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform