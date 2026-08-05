package com.example.internship_project

import java.time.LocalDate
import java.time.format.DateTimeFormatter

class JVMPlatform: Platform {
    override val name: String = "Java ${System.getProperty("java.version")}"
    override val currentDate: String
        get() = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
}

actual fun getPlatform(): Platform = JVMPlatform()