package com.example.internship_project

interface Platform {
    val name: String
    val currentDate: String // Format: dd/mm/yyyy
    val currentDateTime: String // Format: dd/mm/yyyy HH:mm:ss
    fun saveFile(fileName: String, content: String)
    fun pickFile(): SelectedFile?
    fun openFile(path: String)
    fun readTextFile(path: String): String?
    fun readFileBytes(path: String): ByteArray?
    fun renderPreview(path: String): ByteArray?
}

data class SelectedFile(
    val name: String,
    val size: Long,
    val type: String,
    val path: String
)

expect fun getPlatform(): Platform
