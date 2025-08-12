package com.example.myapplicationtest

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform