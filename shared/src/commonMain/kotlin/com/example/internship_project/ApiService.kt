package com.example.internship_project

import io.ktor.client.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.*

class ApiService {
    private val json = Json {
        ignoreUnknownKeys = true
        useAlternativeNames = false
        coerceInputValues = true
        isLenient = true
    }

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(json)
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 5000
        }
    }

    private val host = "localhost"
    private val port = "3001"

    private val baseUrl = "http://$host:$port/activities"
    private val staffUrl = "http://$host:$port/staff"
    private val statusUrl = "http://$host:$port/status"
    private val channelsUrl = "http://$host:$port/channels"
    private val subChannelsUrl = "http://$host:$port/sub_channels"
    private val categoriesUrl = "http://$host:$port/categories"
    private val subCategoriesUrl = "http://$host:$port/sub_categories"
    private val credentialsUrl = "http://$host:$port/credentials"
    private val priorityUrl = "http://$host:$port/priority"
    private val attachmentsUrl = "http://$host:$port/attachments"
    private val assignedByUrl = "http://$host:$port/assigned_by"
    private val priorityValuesUrl = "http://$host:$port/priority_values"
    private val historyUrl = "http://$host:$port/action_history"

    suspend fun getPriorityValues(): List<PriorityValue> {
        return try {
            val response = client.get(priorityValuesUrl)
            json.decodeFromString<List<PriorityValue>>(response.bodyAsText())
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun getActivities(): List<Activity> {
        val response = try {
            client.get(baseUrl)
        } catch (_: Exception) {
            throw Exception("Connection failed: Is Mockoon running on port 3001?")
        }
        
        val bodyString = response.bodyAsText().trim()
        if (bodyString.isEmpty()) return emptyList()
        
        if (!response.status.isSuccess()) {
            throw Exception("HTTP ${response.status.value}: ${response.status.description}")
        }

        return try {
            when (val element = json.parseToJsonElement(bodyString)) {
                is JsonObject -> {
                    when {
                        element.containsKey("action") -> {
                            json.decodeFromJsonElement<List<Activity>>(element["action"]!!)
                        }
                        element.containsKey("action_number") -> {
                            listOf(json.decodeFromJsonElement<Activity>(element))
                        }
                        else -> emptyList()
                    }
                }
                is JsonArray -> {
                    json.decodeFromJsonElement<List<Activity>>(element)
                }
                else -> emptyList()
            }
        } catch (e: Exception) {
            throw Exception("Structure Error: ${e.message}\nReceived: $bodyString")
        }
    }

    suspend fun getPriorities(): List<PriorityInfo> {
        val response = try { client.get(priorityUrl) } catch (_: Exception) { return emptyList() }
        val bodyString = response.bodyAsText().trim()
        if (bodyString.isEmpty() || !response.status.isSuccess()) return emptyList()

        return try {
            val element = json.parseToJsonElement(bodyString)
            if (element is JsonArray) {
                json.decodeFromJsonElement<List<PriorityInfo>>(element)
            } else {
                emptyList()
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun getAssignedBy(): List<AssignedBy> {
        val response = try { client.get(assignedByUrl) } catch (_: Exception) { return emptyList() }
        val bodyString = response.bodyAsText().trim()
        if (bodyString.isEmpty() || !response.status.isSuccess()) return emptyList()

        return try {
            val element = json.parseToJsonElement(bodyString)
            if (element is JsonArray) {
                json.decodeFromJsonElement<List<AssignedBy>>(element)
            } else {
                emptyList()
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun getStaff(): List<Staff> {
        val response = try { client.get(staffUrl) } catch (_: Exception) { return emptyList() }
        val bodyString = response.bodyAsText().trim()
        if (bodyString.isEmpty() || !response.status.isSuccess()) return emptyList()

        return try {
            when (val element = json.parseToJsonElement(bodyString)) {
                is JsonObject -> {
                    if (element.containsKey("staff")) {
                        json.decodeFromJsonElement<List<Staff>>(element["staff"]!!)
                    } else {
                        emptyList()
                    }
                }
                is JsonArray -> {
                    json.decodeFromJsonElement<List<Staff>>(element)
                }
                else -> emptyList()
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun getStatusList(): List<String> {
        val response = try { client.get(statusUrl) } catch (_: Exception) { return emptyList() }
        val bodyString = response.bodyAsText().trim()
        if (bodyString.isEmpty() || !response.status.isSuccess()) return emptyList()

        return try {
            when (val element = json.parseToJsonElement(bodyString)) {
                is JsonObject -> {
                    if (element.containsKey("status")) {
                        json.decodeFromJsonElement<List<String>>(element["status"]!!)
                    } else {
                        emptyList()
                    }
                }
                is JsonArray -> {
                    json.decodeFromJsonElement<List<String>>(element)
                }
                else -> emptyList()
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun getChannelsFull(): List<Channel> {
        val response = try { client.get(channelsUrl) } catch (_: Exception) { return emptyList() }
        val bodyString = response.bodyAsText().trim()
        if (bodyString.isEmpty() || !response.status.isSuccess()) return emptyList()

        return try {
            when (val element = json.parseToJsonElement(bodyString)) {
                is JsonObject -> {
                    if (element.containsKey("channels")) {
                        json.decodeFromJsonElement<List<Channel>>(element["channels"]!!)
                    } else {
                        emptyList()
                    }
                }
                is JsonArray -> {
                    json.decodeFromJsonElement<List<Channel>>(element)
                }
                else -> emptyList()
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun getSubChannels(): List<SubChannel> {
        val response = try { client.get(subChannelsUrl) } catch (_: Exception) { return emptyList() }
        val bodyString = response.bodyAsText().trim()
        if (bodyString.isEmpty() || !response.status.isSuccess()) return emptyList()

        return try {
            when (val element = json.parseToJsonElement(bodyString)) {
                is JsonObject -> {
                    if (element.containsKey("sub_channels")) {
                        json.decodeFromJsonElement<List<SubChannel>>(element["sub_channels"]!!)
                    } else {
                        emptyList()
                    }
                }
                is JsonArray -> {
                    json.decodeFromJsonElement<List<SubChannel>>(element)
                }
                else -> emptyList()
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun getCategories(): List<Category> {
        val response = try { client.get(categoriesUrl) } catch (_: Exception) { return emptyList() }
        val bodyString = response.bodyAsText().trim()
        if (bodyString.isEmpty() || !response.status.isSuccess()) return emptyList()

        return try {
            when (val element = json.parseToJsonElement(bodyString)) {
                is JsonObject -> {
                    if (element.containsKey("categories")) {
                        json.decodeFromJsonElement<List<Category>>(element["categories"]!!)
                    } else {
                        emptyList()
                    }
                }
                is JsonArray -> {
                    json.decodeFromJsonElement<List<Category>>(element)
                }
                else -> emptyList()
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun getSubCategories(): List<SubCategory> {
        val response = try { client.get(subCategoriesUrl) } catch (_: Exception) { return emptyList() }
        val bodyString = response.bodyAsText().trim()
        if (bodyString.isEmpty() || !response.status.isSuccess()) return emptyList()

        return try {
            when (val element = json.parseToJsonElement(bodyString)) {
                is JsonObject -> {
                    if (element.containsKey("sub_categories")) {
                        json.decodeFromJsonElement<List<SubCategory>>(element["sub_categories"]!!)
                    } else {
                        emptyList()
                    }
                }
                is JsonArray -> {
                    json.decodeFromJsonElement<List<SubCategory>>(element)
                }
                else -> emptyList()
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun getUsers(): List<User> {
        val response = try { client.get(credentialsUrl) } catch (_: Exception) { return emptyList() }
        val bodyString = response.bodyAsText().trim()
        if (bodyString.isEmpty() || !response.status.isSuccess()) return emptyList()

        return try {
            when (val element = json.parseToJsonElement(bodyString)) {
                is JsonObject -> {
                    if (element.containsKey("credentials")) {
                        json.decodeFromJsonElement<List<User>>(element["credentials"]!!)
                    } else {
                        emptyList()
                    }
                }
                is JsonArray -> {
                    json.decodeFromJsonElement<List<User>>(element)
                }
                else -> emptyList()
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun getAttachments(): List<Attachment> {
        val response = try {
            client.get(attachmentsUrl)
        } catch (_: Exception) {
            return emptyList()
        }

        val bodyString = response.bodyAsText().trim()
        if (bodyString.isEmpty() || !response.status.isSuccess()) return emptyList()

        return try {
            when (val element = json.parseToJsonElement(bodyString)) {
                is JsonArray -> {
                    json.decodeFromJsonElement(FlexibleAttachmentListSerializer, element)
                }
                is JsonObject -> {
                    if (element.containsKey("attachments")) {
                        json.decodeFromJsonElement(FlexibleAttachmentListSerializer, element["attachments"]!!)
                    } else {
                        json.decodeFromJsonElement(FlexibleAttachmentListSerializer, element)
                    }
                }
                else -> emptyList()
            }
        } catch (e: Exception) {
            println("Decoding Error in getAttachments: ${e.message}")
            emptyList()
        }
    }

    suspend fun getActionHistory(actionNumber: String?): List<ActionHistory> {
        val response = try {
            client.get(historyUrl) {
                if (actionNumber != null) {
                    val numericId = actionNumber.replace("ACT-", "").trim()
                    parameter("action_id", numericId)
                }
            }
        } catch (_: Exception) {
            return emptyList()
        }
        val bodyString = response.bodyAsText().trim()
        if (bodyString.isEmpty() || !response.status.isSuccess()) return emptyList()

        return try {
            json.decodeFromString<List<ActionHistory>>(bodyString)
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun addActivity(activity: Activity) {
        client.post(baseUrl) {
            contentType(ContentType.Application.Json)
            setBody(activity)
        }
    }

    suspend fun addAttachment(attachment: Attachment): Boolean {
        return try {
            val response = client.post(attachmentsUrl) {
                contentType(ContentType.Application.Json)
                setBody(attachment)
            }
            response.status.isSuccess()
        } catch (e: Exception) {
            println("Error adding attachment: ${e.message}")
            false
        }
    }


    suspend fun updateActivity(activity: Activity) {
        client.put("$baseUrl/${activity.actionNumber}") {
            contentType(ContentType.Application.Json)
            setBody(activity)
        }
    }

    suspend fun deleteActivity(id: String) {
        client.delete("$baseUrl/$id")
    }

    suspend fun deleteAttachment(id: String) {
        client.delete("$attachmentsUrl/$id")
    }
}
