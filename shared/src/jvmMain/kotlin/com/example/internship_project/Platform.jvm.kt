package com.example.internship_project

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.io.File
import java.awt.FileDialog
import java.awt.Frame
import java.awt.Desktop

class JVMPlatform: Platform {
    override val name: String = "Java ${System.getProperty("java.version")}"
    override val currentDate: String
        get() = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))

    override fun saveFile(fileName: String, content: String) {
        try {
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

    override fun pickFile(): SelectedFile? {
        return try {
            val dialog = FileDialog(null as Frame?, "Select File to Attach", FileDialog.LOAD)
            dialog.isVisible = true
            
            val fileName = dialog.file
            val directory = dialog.directory
            
            if (fileName != null && directory != null) {
                val file = File(directory, fileName)
                SelectedFile(
                    name = file.name,
                    size = file.length(),
                    type = file.extension.ifEmpty { "file" },
                    path = file.absolutePath
                )
            } else null
        } catch (e: Exception) {
            println("Failed to pick file: ${e.message}")
            null
        }
    }

    override fun openFile(path: String) {
        try {
            val file = File(path)
            if (file.exists()) {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(file)
                } else {
                    println("Desktop is not supported, cannot open file: $path")
                }
            } else {
                println("File does not exist: $path")
            }
        } catch (e: Exception) {
            println("Failed to open file: ${e.message}")
            e.printStackTrace()
        }
    }

    override fun readTextFile(path: String): String? {
        return try {
            val file = File(path)
            if (file.exists() && file.isFile) {
                file.readText()
            } else null
        } catch (e: Exception) {
            println("Failed to read text file: ${e.message}")
            null
        }
    }

    override fun readFileBytes(path: String): ByteArray? {
        return try {
            val file = File(path)
            if (file.exists() && file.isFile) {
                file.readBytes()
            } else null
        } catch (e: Exception) {
            println("Failed to read file bytes: ${e.message}")
            null
        }
    }
}

actual fun getPlatform(): Platform = JVMPlatform()
