package com.example.internship_project

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
// import kotlinx.serialization.Transient (Removed as it is no longer used)
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.*

enum class Screen {
    Login,
    Filter,
    Dashboard,
    ActivityForm,
    Attachments,
    FileViewer,
    ActionHistory,
    ActivityDetails
}

/**
 * Serializer that handles both String and Int types for numeric fields.
 */
object FlexibleIntSerializer : KSerializer<Int> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("FlexibleInt", PrimitiveKind.INT)
    override fun serialize(encoder: Encoder, value: Int) = encoder.encodeInt(value)
    override fun deserialize(decoder: Decoder): Int {
        val element = (decoder as? JsonDecoder)?.decodeJsonElement()
        return when (element) {
            is JsonPrimitive -> {
                if (element.isString) element.content.toIntOrNull() ?: 0
                else element.intOrNull ?: 0
            }
            else -> 0
        }
    }
}

/**
 * Handles cases where the backend might return a single string/object instead of a list.
 */
object FlexibleStringListSerializer : JsonTransformingSerializer<List<String>>(
    ListSerializer(String.serializer())
) {
    override fun transformDeserialize(element: JsonElement): JsonElement {
        if (element is JsonArray) return element
        if (element is JsonPrimitive && element.isString) {
            val content = element.content
            if (content.contains(",")) {
                return JsonArray(content.split(",").map { JsonPrimitive(it.trim()) })
            }
        }
        return JsonArray(listOf(element))
    }

    override fun transformSerialize(element: JsonElement): JsonElement {
        if (element is JsonArray) {
            val strings = element.mapNotNull { 
                (it as? JsonPrimitive)?.contentOrNull
            }
            if (strings.isEmpty()) return JsonPrimitive("")
            return JsonPrimitive(strings.joinToString(", "))
        }
        return element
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
    @SerialName("staff_id") val staffId: String = "",
    val name: String = "",
    val surname: String = "",
    @SerialName("mail_address") val mailAddress: String = "",
    @SerialName("role_id") @Serializable(with = FlexibleIntSerializer::class) val roleId: Int = 0,
    val password: String = ""
) {
    val fullName: String get() = "$name $surname".trim()
}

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
    val id: String = "",
    val name: String = "",
    val surname: String = "",
    @SerialName("mail_address") val mailAddress: String = "",
    val password: String = "",
    @SerialName("is_active") val isActive: Boolean = true,
    @SerialName("full_name") val fullNameField: String = "",
    @SerialName("first_name") val firstName: String = "",
    @SerialName("last_name") val lastName: String = ""
) {
    val fullName: String get() {
        if (fullNameField.isNotBlank()) return fullNameField.trim()
        val combined = "$name $surname".trim()
        if (combined.isNotBlank()) return combined
        val firstLast = "$firstName $lastName".trim()
        if (firstLast.isNotBlank()) return firstLast
        return ""
    }
}

/**
 * Normalizes Staff objects to support variations in field names.
 */
object StaffSerializer : JsonTransformingSerializer<Staff>(Staff.serializer()) {
    override fun transformDeserialize(element: JsonElement): JsonElement {
        if (element !is JsonObject) return element
        val map = element.toMutableMap()
        
        // Normalize ID
        if (!map.containsKey("id") || map["id"] is JsonNull) {
            val idVariants = listOf("staff_id", "staffId", "employee_id", "employeeId", "user_id", "userId")
            for (variant in idVariants) {
                if (map.containsKey(variant) && map[variant] !is JsonNull) {
                    map["id"] = map[variant]!!
                    break
                }
            }
        }

        // Normalize Name
        if ((!map.containsKey("name") || map["name"] is JsonNull) && map.containsKey("first_name")) {
            map["name"] = map["first_name"]!!
        }
        if ((!map.containsKey("surname") || map["surname"] is JsonNull) && map.containsKey("last_name")) {
            map["surname"] = map["last_name"]!!
        }
        
        return JsonObject(map)
    }
}

@Serializable
data class Activity(
    val id: String = "",
    @SerialName("action_number")
    val actionNumber: String = "",
    
    val description: String = "",
    @Serializable(with = FlexibleIntSerializer::class)
    val channel: Int = 0,
    @SerialName("sub_channel")
    @Serializable(with = FlexibleIntSerializer::class)
    val subChannel: Int = 0,
    @Serializable(with = FlexibleIntSerializer::class)
    val category: Int = 0,
    @SerialName("sub_category")
    @Serializable(with = FlexibleIntSerializer::class)
    val subCategory: Int = 0,
    @SerialName("sub_category_2")
    @Serializable(with = FlexibleIntSerializer::class)
    val subCategory2: Int = 0,
    @SerialName("completion_rate")
    val completionRate: String = "0%",
    @SerialName("action_status")
    @Serializable(with = FlexibleIntSerializer::class)
    val actionStatus: Int = 1,
    @SerialName("target_date")
    val targetDate: String = "",
    
    @SerialName("assigned_to")
    val assignedTo: List<String> = emptyList(),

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

    /**
     * Returns the name of the status using the provided status list.
     */
    fun getStatusName(statusList: List<Status>): String {
        return statusList.find { it.id == actionStatus }?.name ?: "assigned"
    }
}

/**
 * Extension to resolve staff IDs to names.
 */
fun List<String>.resolveStaffNames(staffList: List<Staff>): List<String> {
    return this.map { idOrName ->
        staffList.find { it.id.trim().equals(idOrName.trim(), ignoreCase = true) }?.fullName ?: idOrName
    }
}

@Serializable
data class PriorityInfo(
    val id: String = "",
    @SerialName("action_number") val actionNumber: String = "",
    @Serializable(with = FlexibleIntSerializer::class)
    val priority: Int = 2
)

@Serializable
data class AssignedBy(
    val id: String = "",
    @SerialName("action_number") val actionNumber: String = "",
    @SerialName("assigned_by_id") val assignedById: String = "",
    @SerialName("assigned_by_name") val assignedByName: String = "",
    @Serializable(with = FlexibleStringListSerializer::class)
    @SerialName("assigned_to") val assignedTo: List<String> = emptyList()
)

@Serializable
data class Channel(@Serializable(with = FlexibleIntSerializer::class) val id: Int = 0, val name: String = "")

@Serializable
data class SubChannel(@Serializable(with = FlexibleIntSerializer::class) val id: Int = 0, @SerialName("channel_Id") @Serializable(with = FlexibleIntSerializer::class) val channelId: Int = 0, val name: String = "")

@Serializable
data class Category(@Serializable(with = FlexibleIntSerializer::class) val id: Int = 0, val name: String = "")

@Serializable
data class SubCategory(@Serializable(with = FlexibleIntSerializer::class) val id: Int = 0, @SerialName("category_id") @Serializable(with = FlexibleIntSerializer::class) val categoryId: Int = 0, val name: String = "")

@Serializable
data class SubCategory2(@Serializable(with = FlexibleIntSerializer::class) val id: Int = 0, @SerialName("sub_category_id") @Serializable(with = FlexibleIntSerializer::class) val subCategoryId: Int = 0, val name: String = "")

@Serializable
data class Status(@Serializable(with = FlexibleIntSerializer::class) val id: Int = 0, val name: String = "")

@Serializable
data class PriorityValue(@Serializable(with = FlexibleIntSerializer::class) val id: Int = 0, val name: String = "")

@Serializable
data class Role(@Serializable(with = FlexibleIntSerializer::class) val id: Int = 0, val name: String = "")

@Serializable
data class StaffRole(
    val id: Int = 0,
    @SerialName("staff_id") val staffId: String = "",
    @SerialName("role_id") @Serializable(with = FlexibleIntSerializer::class) val roleId: Int = 0,
    @SerialName("start_date") val startDate: String = "",
    @SerialName("end_date") val endDate: String? = null
)

@Serializable
data class ActionHistory(
    val id: Long = 0L,
    @SerialName("action_id") val actionId: String = "",
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("created_by") val createdBy: String = "",
    @SerialName("updated_at") val updatedAt: String = "",
    @SerialName("updated_by") val updatedBy: String = "",
    @Serializable(with = FlexibleIntSerializer::class)
    @SerialName("completion_rate") val completionRate: Int = 0,
    @SerialName("action_response") val actionResponse: String = ""
)
