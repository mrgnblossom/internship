package com.example.internship_project

interface Platform {
    val name: String
    val currentDate: String // Format: dd/mm/yyyy
    fun saveFile(fileName: String, content: String)
}

expect fun getPlatform(): Platform