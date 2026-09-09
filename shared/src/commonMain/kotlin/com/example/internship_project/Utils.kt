package com.example.internship_project

import androidx.compose.ui.graphics.Color
import kotlin.math.ln
import kotlin.math.pow

object Utils {
    fun isOverdue(date: String): Boolean {
        if (date.isBlank()) return false
        val target = parseDate(date)
        val current = parseDate(getPlatform().currentDate)
        if (target == null || current == null) return false
        
        if (target.third != current.third) return target.third < current.third
        if (target.second != current.second) return target.second < current.second
        return target.first < current.first
    }

    fun isDueToday(date: String): Boolean {
        if (date.isBlank()) return false
        val target = parseDate(date)
        val current = parseDate(getPlatform().currentDate)
        return target != null && current != null && target == current
    }

    /**
     * Checks if the target date is within the next [days] from now.
     */
    fun isWithinNextDays(date: String, days: Int): Boolean {
        if (date.isBlank()) return false
        val targetTs = getTimestamp(date) ?: 0L
        val currentTs = getTimestamp(getPlatform().currentDate) ?: 0L
        
        val diff = targetTs - currentTs
        val daysMs = days * 86400000L
        return diff in 0..daysMs
    }

    /**
     * Converts dd/mm/yyyy to a timestamp (milliseconds).
     * Simplified crude calculation for consistency in filtering.
     */
    fun getTimestamp(date: String): Long? {
        if (date.isBlank()) return null
        
        // Handle dd/mm/yyyy HH:mm:ss
        val partsWithTime = date.split(" ")
        val datePart = partsWithTime[0]
        val timePart = if (partsWithTime.size > 1) partsWithTime[1] else "00:00:00"
        
        val parts = parseDate(datePart) ?: return null
        val year = parts.third
        val month = parts.second
        val day = parts.first
        
        // Base: Jan 1, 1970
        var totalDays = (year - 1970) * 365 + (year - 1968) / 4
        val monthDays = listOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        for (i in 0 until month - 1) {
            totalDays += monthDays[i]
        }
        totalDays += day - 1
        
        var timestamp = totalDays * 86400000L
        
        // Add time
        try {
            val timeParts = timePart.split(":")
            if (timeParts.size >= 3) {
                val hours = timeParts[0].toLong()
                val minutes = timeParts[1].toLong()
                val seconds = timeParts[2].toLong()
                timestamp += (hours * 3600 + minutes * 60 + seconds) * 1000
            }
        } catch (_: Exception) {}
        
        return timestamp
    }

    /**
     * Converts timestamp back to dd/mm/yyyy string.
     */
    fun formatDate(timestamp: Long): String {
        var totalDays = timestamp / 86400000L
        var year = 1970
        while (true) {
            val daysInYear = if (year % 4 == 0) 366 else 365
            if (totalDays < daysInYear) break
            totalDays -= daysInYear
            year++
        }
        
        var month = 1
        val monthDays = if (year % 4 == 0) 
            listOf(31, 29, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        else 
            listOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
            
        for (days in monthDays) {
            if (totalDays < days) break
            totalDays -= days
            month++
        }
        
        val day = totalDays + 1
        return "${day.toString().padStart(2, '0')}/${month.toString().padStart(2, '0')}/$year"
    }

    fun parseDate(date: String): Triple<Int, Int, Int>? {
        return try {
            val parts = if (date.contains("/")) date.split("/") else date.split("-")
            if (parts.size < 3) return null
            
            if (date.contains("-") && parts[0].length == 4) {
                // yyyy-mm-dd
                Triple(parts[2].toInt(), parts[1].toInt(), parts[0].toInt())
            } else {
                // dd/mm/yyyy or dd-mm-yyyy
                Triple(parts[0].toInt(), parts[1].toInt(), parts[2].toInt())
            }
        } catch (e: Exception) { null }
    }

    fun getStatusColor(status: String): Color {
        return when (status.lowercase()) {
            "finished" -> Color(0xFF27AE60)
            "in progress" -> Color(0xFF2980B9)
            "assigned" -> Color(0xFFF39C12)
            "cancelled" -> Color(0xFFE74C3C)
            else -> Color(0xFFBDC3C7)
        }
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        val digitGroups = (ln(bytes.toDouble()) / ln(1024.0)).toInt()
        val size = bytes / 1024.0.pow(digitGroups.toDouble())
        val roundedSize = (size * 10).toInt() / 10.0
        return "$roundedSize ${units[digitGroups]}"
    }

    fun convertToCSV(
        activities: List<Activity>,
        users: List<User>,
        staffList: List<Staff>,
        statusList: List<Status>,
        channelList: List<Channel>,
        subChannelList: List<SubChannel>,
        categoryList: List<Category>,
        subCategoryList: List<SubCategory>,
        subCategory2List: List<SubCategory2>
    ): String {
        val header = "Action Number,Assigned To,Assigned By,Description,Channel,Sub-Channel,Category,Sub-Category,Sub-Category 2,Completion Rate,Status,Target Date,Priority,Last Updated By\n"
        val rows = activities.joinToString("\n") { activity ->
            val updaterName = users.find { it.staffId == activity.lastUpdatedBy }?.fullName ?: activity.lastUpdatedBy
            val assignedToNames = activity.getAssignedToNames(staffList).joinToString(", ")
            val assignedByName = activity.assignedByName.ifBlank { activity.assignedById }
            val statusName = activity.getStatusName(statusList)
            val channelName = channelList.find { it.id == activity.channel }?.name ?: activity.channel.toString()
            val subChannelName = subChannelList.find { it.id == activity.subChannel }?.name ?: activity.subChannel.toString()
            val categoryName = categoryList.find { it.id == activity.category }?.name ?: activity.category.toString()
            val subCategoryName = subCategoryList.find { it.id == activity.subCategory }?.name ?: activity.subCategory.toString()
            val subCategory2Name = subCategory2List.find { it.id == activity.subCategory2 }?.name ?: activity.subCategory2.toString()
            
            listOf(
                activity.actionNumber,
                "\"$assignedToNames\"",
                "\"$assignedByName\"",
                "\"${activity.description.replace("\"", "\"\"")}\"",
                "\"$channelName\"",
                "\"$subChannelName\"",
                "\"$categoryName\"",
                "\"$subCategoryName\"",
                "\"$subCategory2Name\"",
                activity.completionRate,
                statusName,
                activity.targetDate,
                getPriorityName(activity.priority),
                "\"$updaterName\""
            ).joinToString(",")
        }
        return header + rows
    }

    /**
     * Normalizes a string for search by removing all non-alphanumeric characters 
     * (spaces, hyphens, underscores, etc.) and converting to lowercase.
     */
    fun normalizeId(id: String): String {
        return id.replace(Regex("[^a-zA-Z0-9]"), "").lowercase()
    }

    /**
     * Extracts only the numeric part of an ID, removing prefixes like "EMP-" or "USR-" 
     * and trimming leading zeros. Handles cases like EMP-101 -> 101 and EMP-001 -> 1.
     */
    fun getNumericId(id: String): String {
        val digits = id.replace(Regex("[^0-9]"), "").trimStart('0')
        return digits.ifBlank { "" }
    }

    /**
     * Robust check to see if two employee IDs refer to the same person, 
     * even with inconsistent prefixes or padding (e.g., EMP-005 vs EMP-105).
     */
    fun isStaffIdMatch(id1: String, id2: String): Boolean {
        val n1 = getNumericId(id1)
        val n2 = getNumericId(id2)
        if (n1.isEmpty() || n2.isEmpty()) return id1.trim().equals(id2.trim(), ignoreCase = true)
        
        // Match if numeric parts are identical (e.g. 101 == 101)
        if (n1 == n2) return true
        
        // Match if one is a suffix of the other (handles EMP-005 vs EMP-105 matching on '5')
        return if (n1.length > n2.length) n1.endsWith(n2) else n2.endsWith(n1)
    }


    /**
     * Attempts to resolve a staff name from an ID or raw name string by checking 
     * against the provided staff list with multiple matching strategies.
     */
    fun resolveStaffName(idOrName: String, staffList: List<Staff>): String {
        val raw = idOrName.trim()
        if (raw.isEmpty()) return "Unknown"
        if (raw.equals("anonymous", ignoreCase = true)) return "Guest"
        
        val norm = normalizeId(raw)
        
        // 1. Try matching against IDs in the staff list using robust logic
        val staff = staffList.find { 
            isStaffIdMatch(it.id, raw) || 
            it.fullName.trim().equals(raw, ignoreCase = true) ||
            normalizeId(it.fullName) == norm
        }
        
        if (staff != null && staff.fullName.isNotBlank()) return staff.fullName
        
        // 2. If it looks like a full name already, return it
        if (raw.contains(" ") && raw.length > 3) return raw
        
        return raw
    }



    fun getPriorityName(priority: Int): String {
        return when (priority) {
            1 -> "High"
            2 -> "Medium"
            3 -> "Low"
            else -> "Medium"
        }
    }

    fun getPriorityId(name: String): Int {
        return when (name.lowercase()) {
            "high" -> 1
            "medium" -> 2
            "low" -> 3
            else -> 2
        }
    }
}
