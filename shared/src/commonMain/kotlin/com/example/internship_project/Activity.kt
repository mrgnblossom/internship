package com.example.internship_project

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.*

enum class Screen {
    Login,
    Dashboard,
    ActivityForm
}

/**
 * A custom serializer that automatically converts a single JSON element into a list.
 * This handles cases where the backend returns a single string instead of an array.
 */
object FlexibleStringListSerializer : JsonTransformingSerializer<List<String>>(
    ListSerializer(String.serializer())
) {
    override fun transformDeserialize(element: JsonElement): JsonElement {
        // If it's not an array, wrap it in one: "User" -> ["User"]
        return if (element !is JsonArray) JsonArray(listOf(element)) else element
    }
}

@Serializable
data class User(
    @SerialName("staff_id")
    val staffId: String,
    @SerialName("assigned_to")
    val name: String,
    val role: String,
    val email: String,
    val password: String
)

@Serializable
data class Activity(
    @SerialName("action_number")
    val actionNumber: String,
    
    @Serializable(with = FlexibleStringListSerializer::class)
    @SerialName("assigned_to")
    val assignedTo: List<String>, 
    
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
    
    // Priority System
    val priority: String = "Medium",
    
    // Auditing System
    @SerialName("last_updated_by")
    val lastUpdatedBy: String = "",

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
    val channel: String = "",
    val weight: Int = 1
)

@Serializable
data class PriorityInfo(
    @SerialName("action_number")
    val actionNumber: String,
    val priority: String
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
data class Channel(
    val id: Int,
    val name: String
)

@Serializable
data class SubChannel(
    val id: Int,
    val channelId: Int,
    val name: String
)

@Serializable
data class Category(
    val id: Int,
    @SerialName("channel_id")
    val channelId: Int,
    val name: String
)

@Serializable
data class SubCategory(
    val id: Int,
    @SerialName("category_id")
    val categoryId: Int,
    val name: String
)

@Serializable
data class ChannelResponse(
    val channels: List<Channel>
)

@Serializable
data class SubChannelResponse(
    @SerialName("sub_channels")
    val subChannels: List<SubChannel>
)

@Serializable
data class CategoryResponse(
    val categories: List<Category>
)

@Serializable
data class SubCategoryResponse(
    @SerialName("sub_categories")
    val subCategories: List<SubCategory>
)
