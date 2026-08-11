package com.example.internship_project

import androidx.compose.ui.graphics.Color
import kotlin.math.ln
import kotlin.math.pow

object Utils {
    /**
     * Calculates completion rate based on sub-task weights.
     * Total weight for an action is fixed at 4 (representing 100%).
     */
    fun calculateCompletionRate(subTasks: List<SubTask>): String {
        if (subTasks.isEmpty()) return "0%"
        
        val achievedWeight = subTasks.sumOf { subTask ->
            val statusMultiplier = when (subTask.status.lowercase()) {
                "finished" -> 1.0
                "in progress" -> 0.5
                else -> 0.0
            }
            subTask.weight * statusMultiplier
        }
        
        val percentage = (achievedWeight / 4.0) * 100
        return "${percentage.toInt()}%"
    }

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
        val parts = parseDate(date) ?: return null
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
        
        return totalDays * 86400000L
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

    fun convertToCSV(activities: List<Activity>, users: List<User>): String {
        val header = "Action Number,Assigned To,Description,Channel,Sub-Channel,Category,Sub-Category,Completion Rate,Status,Target Date,Priority,Last Updated By\n"
        val rows = activities.joinToString("\n") { activity ->
            val updaterName = users.find { it.staffId == activity.lastUpdatedBy }?.name ?: activity.lastUpdatedBy
            listOf(
                activity.actionNumber,
                "\"${activity.assignedTo.joinToString(", ")}\"",
                "\"${activity.description.replace("\"", "\"\"")}\"",
                activity.channel,
                activity.subChannel,
                activity.category,
                activity.subCategory,
                activity.completionRate,
                activity.actionStatus,
                activity.targetDate,
                activity.priority,
                "\"$updaterName\""
            ).joinToString(",")
        }
        return header + rows
    }
}
