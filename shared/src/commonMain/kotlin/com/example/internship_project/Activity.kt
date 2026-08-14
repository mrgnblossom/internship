package com.example.internship_project

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.*

enum class Screen {
    Login,
    Dashboard,
    ActivityForm,
    Attachments,
    FileViewer
}

/**
 * Handles cases where the backend might return a single string/object instead of a list.
 */
object FlexibleStringListSerializer : JsonTransformingSerializer<List<String>>(
    ListSerializer(String.serializer())
) {
    override fun transformDeserialize(element: JsonElement): JsonElement {
        return if (element !is JsonArray) JsonArray(listOf(element)) else element
    }
}

/**
 * Normalizes Attachment objects to support both camelCase and snake_case globally.
 */
object AttachmentSerializer : JsonTransformingSerializer<Attachment>(Attachment.serializer()) {
    override fun transformDeserialize(element: JsonElement): JsonElement {
        if (element !is JsonObject) return element
        val map = element.toMutableMap()
        
        fun mapIfMissing(target: String, variants: List<String>) {
            if (!map.containsKey(target) || map[target] is JsonNull) {
                for (variant in variants) {
                    if (map.containsKey(variant) && map[variant] !is JsonNull) {
                        map[target] = map[variant]!!
                        break
                    }
                }
            }
        }

        mapIfMissing("attachmentId", listOf("attachment_id", "id"))
        mapIfMissing("actionNumber", listOf("action_number", "action_id", "actionId"))
        mapIfMissing("fileName", listOf("file_name", "name"))
        mapIfMissing("fileSize", listOf("file_size", "size"))
        mapIfMissing("fileType", listOf("file_type", "type"))
        mapIfMissing("filePath", listOf("file_path", "path"))
        mapIfMissing("uploadedBy", listOf("uploaded_by", "user"))
        mapIfMissing("uploadedAt", listOf("uploaded_at", "date"))
        
        return JsonObject(map)
    }
}

/**
 * Handles single object vs list for attachments and applies element-level normalization.
 */
object FlexibleAttachmentListSerializer : JsonTransformingSerializer<List<Attachment>>(
    ListSerializer(AttachmentSerializer)
) {
    override fun transformDeserialize(element: JsonElement): JsonElement {
        return if (element !is JsonArray) JsonArray(listOf(element)) else element
    }
}

@Serializable
data class User(
    @SerialName("staff_id") val staffId: String,
    @SerialName("assigned_to") val name: String,
    val role: String,
    val email: String,
    val password: String
)

@Serializable
data class Attachment(
    val attachmentId: String = "",
    val actionNumber: String = "",
    val fileName: String = "",
    val fileSize: String = "Unknown",
    val fileType: String = "file",
    val filePath: String = "",
    val uploadedBy: String = "User",
    val uploadedAt: String = ""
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
    
    val priority: String = "Medium",
    
    @SerialName("last_updated_by")
    val lastUpdatedBy: String = "",

    @SerialName("assigned_by_id")
    val assignedById: String = "",
    @SerialName("assigned_by_name")
    val assignedByName: String = "",
    
    @Serializable(with = FlexibleAttachmentListSerializer::class)
    val attachments: List<Attachment> = emptyList(),

    @SerialName("staff_progress")
    val staffProgress: Map<String, Int> = emptyMap()
)

@Serializable
data class PriorityInfo(
    @SerialName("action_number") val actionNumber: String,
    val priority: String
)

@Serializable
data class AssignedBy(
    @SerialName("action_number") val actionNumber: String,
    @SerialName("assigned_by_id") val assignedById: String,
    @SerialName("assigned_by_name") val assignedByName: String
)

@Serializable
data class Channel(val id: Int, val name: String)

@Serializable
data class SubChannel(val id: Int, val channelId: Int, val name: String)

@Serializable
data class Category(val id: Int, val name: String)

@Serializable
data class SubCategory(val id: Int, @SerialName("category_id") val categoryId: Int, val name: String)
