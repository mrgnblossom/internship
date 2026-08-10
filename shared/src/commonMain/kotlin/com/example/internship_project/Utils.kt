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
