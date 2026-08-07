package com.example.internship_project

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.io.File
import java.awt.FileDialog
import java.awt.Frame

class JVMPlatform: Platform {
    override val name: String = "Java ${System.getProperty("java.version")}"
    override val currentDate: String
        get() = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))

    override fun saveFile(fileName: String, content: String) {
        try {
            // Open a native Save File dialog
            val dialog = FileDialog(null as Frame?, "Save Exported Records", FileDialog.SAVE)
            dialog.file = fileName
            dialog.isVisible = true
            
            val selectedFile = dialog.file
            val selectedDirectory = dialog.directory
            
            if (selectedFile != null && selectedDirectory != null) {
                val file = File(selectedDirectory, selectedFile)
                file.writeText(content)
                println("File saved to: ${file.absolutePath}")
            }
        } catch (e: Exception) {
            println("Failed to save file: ${e.message}")
            e.printStackTrace()
        }
    }
}

actual fun getPlatform(): Platform = JVMPlatform()
