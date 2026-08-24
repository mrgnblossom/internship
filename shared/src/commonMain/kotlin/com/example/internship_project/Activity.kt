package com.example.internship_project

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.*

enum class Screen {
    Login,
    Dashboard,
    ActivityForm,
    Attachments,
    FileViewer,
    ActionHistory
}

/**
 * Handles cases where the backend might return a single string/object instead of a list.
 */
object FlexibleStringListSerializer : JsonTransformingSerializer<List<String>>(
    ListSerializer(String.serializer())
) {
    override fun transformDeserialize(element: JsonElement): JsonElement {
        return element as? JsonArray ?: JsonArray(listOf(element))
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
        return element as? JsonArray ?: JsonArray(listOf(element))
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
data class Staff(
    val id: String,
    val name: String
)

@Serializable
data class Activity(
    @SerialName("action_number")
    val actionNumber: String,
    
    @Serializable(with = FlexibleStringListSerializer::class)
    @SerialName("assigned_to")
    val assignedTo: List<String>, 
    
    val description: String,
    val channel: Int,
    @SerialName("sub_channel")
    val subChannel: Int,
    val category: Int,
    @SerialName("sub_category")
    val subCategory: Int,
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
    
    val priority: Int = 2,
    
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
) {
    /**
     * Checks if a staff member is assigned to this activity.
     * Can match by ID or Name for better flexibility during migration.
     */
    fun isAssignedTo(staffId: String, staffName: String? = null): Boolean {
        return assignedTo.any { assignedValue ->
            val trimmedValue = assignedValue.trim()
            trimmedValue.equals(staffId.trim(), ignoreCase = true) || 
            (staffName != null && trimmedValue.equals(staffName.trim(), ignoreCase = true))
        }
    }

    /**
     * Checks if a specific Staff object is assigned to this activity.
     */
    fun isAssignedTo(staff: Staff): Boolean = isAssignedTo(staff.id, staff.name)

    /**
     * Returns a list of names for the assigned staff using the provided staff list.
     * If a staff ID is not found in the list, it returns the ID/Name stored in assignedTo.
     */
    fun getAssignedToNames(staffList: List<Staff>): List<String> {
        return assignedTo.resolveStaffNames(staffList)
    }
}

/**
 * Extension to resolve staff IDs to names.
 */
fun List<String>.resolveStaffNames(staffList: List<Staff>): List<String> {
    return this.map { idOrName ->
        staffList.find { it.id.trim().equals(idOrName.trim(), ignoreCase = true) }?.name ?: idOrName
    }
}

@Serializable
data class PriorityInfo(
    @SerialName("action_number") val actionNumber: String,
    val priority: Int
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
data class SubChannel(val id: Int, @SerialName("channel_Id") val channelId: Int, val name: String)

@Serializable
data class Category(val id: Int, val name: String)

@Serializable
data class SubCategory(val id: Int, @SerialName("category_id") val categoryId: Int, val name: String)

@Serializable
data class PriorityValue(val id: Int, val name: String)

@Serializable
data class ActionHistory(
    val id: Long,
    @SerialName("action_id") val actionId: String,
    @SerialName("created_at") val createdAt: String,
    @SerialName("created_by") val createdBy: String,
    @SerialName("updated_at") val updatedAt: String,
    @SerialName("updated_by") val updatedBy: String,
    @SerialName("completion_rate") val completionRate: Int
)
