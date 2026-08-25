package com.example.internship_project

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.io.File
import java.awt.FileDialog
import java.awt.Frame
import java.awt.Desktop
import java.util.concurrent.TimeUnit

class JVMPlatform: Platform {
    override val name: String = "Java ${System.getProperty("java.version")}"
    override val currentDate: String
        get() = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
    override val currentDateTime: String
        get() = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))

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

    override fun renderPreview(path: String): ByteArray? {
        val file = File(path)
        if (!file.exists() || !file.isFile) return null
        val ext = file.extension.lowercase()
        
        // 1. Direct support for standard images
        if (listOf("jpg", "jpeg", "png", "gif", "bmp", "webp").contains(ext)) {
            return file.readBytes()
        }

        // 2. Native macOS support for HEIC and PDF
        if (System.getProperty("os.name").lowercase().contains("mac")) {
            if (listOf("heic", "heif", "pdf").contains(ext)) {
                // Try 'sips' first (it handles HEIC and some PDFs very well)
                try {
                    val tempFile = File.createTempFile("dash_preview_", ".png")
                    val process = ProcessBuilder("sips", "-s", "format", "png", path, "--out", tempFile.absolutePath)
                        .redirectErrorStream(true)
                        .start()
                    
                    if (process.waitFor(5, TimeUnit.SECONDS) && process.exitValue() == 0 && tempFile.length() > 0) {
                        val bytes = tempFile.readBytes()
                        tempFile.delete()
                        return bytes
                    }
                    tempFile.delete()
                } catch (e: Exception) {
                    println("sips preview failed: ${e.message}")
                }

                // Fallback to 'qlmanage' for PDF thumbnails if sips fails or for better PDF quality
                if (ext == "pdf") {
                    try {
                        val tempDir = File(System.getProperty("java.io.tmpdir"), "dash_pdf_${System.currentTimeMillis()}")
                        tempDir.mkdirs()
                        val process = ProcessBuilder("qlmanage", "-t", "-s", "1200", "-o", tempDir.absolutePath, path)
                            .redirectErrorStream(true)
                            .start()
                        
                        if (process.waitFor(10, TimeUnit.SECONDS)) {
                            // qlmanage generates [filename].png in the output directory
                            val thumbFile = File(tempDir, file.name + ".png")
                            if (thumbFile.exists()) {
                                val bytes = thumbFile.readBytes()
                                tempDir.deleteRecursively()
                                return bytes
                            }
                        }
                        tempDir.deleteRecursively()
                    } catch (e: Exception) {
                        println("qlmanage preview failed: ${e.message}")
                    }
                }
            }
        }
        
        return null
    }
}

actual fun getPlatform(): Platform = JVMPlatform()
