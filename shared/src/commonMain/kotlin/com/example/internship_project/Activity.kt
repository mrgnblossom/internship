package com.example.internship_project

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Activity(
    @SerialName("action_number")
    val actionNumber: String,
    @SerialName("assigned_to")
    val assignedTo: String,
    val description: String,
    val channel: String,
    @SerialName("sub_channel")
    val subChannel: String,
    val category: String,
    @SerialName("sub_category")
    val subCategory: String,
    @SerialName("sub_category_2")
    val subCategory2: String,
    @SerialName("completion_rate")
    val completionRate: String,
    @SerialName("action_status")
    val actionStatus: String,
    @SerialName("target_date")
    val targetDate: String,
    @SerialName("action_response")
    val actionResponse: String,
    // Calculated locally after fetching sub-tasks
    val subTasks: List<SubTask> = emptyList()
)

@Serializable
data class SubTask(
    @SerialName("subtask_id")
    val subtaskId: String,
    @SerialName("action_id")
    val actionId: String,
    @SerialName("assigned_to")
    val assignedTo: String,
    @SerialName("task_name")
    val taskName: String,
    val explanation: String,
    val status: String,
    val channel: String = "" // Added channel to SubTask
)

@Serializable
data class ActivityResponse(
    val action: List<Activity>
)

@Serializable
data class StaffResponse(
    val staff: List<String>
)

@Serializable
data class StatusResponse(
    val status: List<String>
)

@Serializable
data class SubTaskResponse(
    val subtasks: List<SubTask>
)

@Serializable
data class ChannelResponse(
    val channels: List<String>
)
