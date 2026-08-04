package com.example.internship_project

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform