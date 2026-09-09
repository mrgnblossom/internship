package com.example.internship_project

interface AppRepository {
    suspend fun getInitialData(): InitialData
    suspend fun refresh(currentUser: User?, sessionAttachments: List<Attachment>): RefreshResult
    suspend fun addOrUpdateActivity(
        activityData: Activity,
        currentUser: User?,
        editingActivity: Activity?,
        activities: List<Activity>
    ): SaveResult
    suspend fun updateStaffProgress(
        actionNumber: String,
        staffId: String,
        progress: Int,
        response: String,
        currentUser: User?,
        activities: List<Activity>,
        statusList: List<Status>,
        staffList: List<Staff>
    ): ProgressUpdateResult
    suspend fun deleteActivity(actionNumber: String)
    suspend fun addAttachment(
        attachment: Attachment,
        currentUser: User?,
        activities: List<Activity>
    ): AttachmentResult
    suspend fun deleteAttachment(attachmentId: String)
    suspend fun fetchActionHistory(actionNumber: String?): List<ActionHistory>
}

data class InitialData(
    val staff: List<Staff>,
    val staffRoles: List<StaffRole>,
    val roles: List<Role>,
    val priorityDefinitions: List<PriorityValue>
)

data class RefreshResult(
    val activities: List<Activity>,
    val staff: List<Staff>,
    val status: List<Status>,
    val channels: List<Channel>,
    val subChannels: List<SubChannel>,
    val categories: List<Category>,
    val subCategories: List<SubCategory>,
    val subCategories2: List<SubCategory2>,
    val roles: List<Role>,
    val staffRoles: List<StaffRole>,
    val priorityDefinitions: List<PriorityValue>,
    val nameMap: Map<String, String>,
    val history: List<ActionHistory>
)

data class SaveResult(
    val activity: Activity,
    val historyRecord: ActionHistory,
    val actionId: String
)

data class ProgressUpdateResult(
    val activity: Activity,
    val historyRecord: ActionHistory
)

data class AttachmentResult(
    val activity: Activity,
    val historyRecord: ActionHistory
)

class AppRepositoryImpl(private val apiService: ApiService) : AppRepository {

    override suspend fun getInitialData(): InitialData {
        val staff = apiService.getStaff()
        val staffRoles = apiService.getStaffRoles()
        val roles = apiService.getRoles()
        val priorityDefinitions = apiService.getPriorityValues()
        
        // Also pre-fetch some metadata for name resolution if needed
        return InitialData(staff, staffRoles, roles, priorityDefinitions)
    }

    override suspend fun refresh(currentUser: User?, sessionAttachments: List<Attachment>): RefreshResult {
        val fetchedPriorityValues = apiService.getPriorityValues()
        val fetchedActivities = apiService.getActivities()
        val fetchedAttachments = apiService.getAttachments()
        val fetchedStaff = apiService.getStaff()
        val fetchedStatus = apiService.getStatusList()
        val fetchedChannels = apiService.getChannelsFull()
        val fetchedSubChannels = apiService.getSubChannels()
        val fetchedCategories = apiService.getCategories()
        val fetchedSubCategories = apiService.getSubCategories()
        val fetchedSubCategories2 = apiService.getSubCategories2()
        val fetchedRoles = apiService.getRoles()
        val fetchedStaffRoles = apiService.getStaffRoles()
        val fetchedPriorities = apiService.getPriorities()
        val fetchedAssignedBy = apiService.getAssignedBy()
        val fetchedHistory = apiService.getActionHistory(null)

        // Update global name map from all sources
        val newNameMap = mutableMapOf<String, String>()
        fetchedStaff.forEach { 
            if (it.fullName.isNotBlank()) {
                newNameMap[it.id.trim()] = it.fullName
                newNameMap[Utils.normalizeId(it.id)] = it.fullName
                newNameMap[Utils.getNumericId(it.id)] = it.fullName
            }
        }
        fetchedAssignedBy.forEach {
            if (it.assignedByName.isNotBlank()) {
                newNameMap[it.assignedById.trim()] = it.assignedByName
                newNameMap[Utils.normalizeId(it.assignedById)] = it.assignedByName
                newNameMap[Utils.getNumericId(it.assignedById)] = it.assignedByName
            }
        }
        fetchedActivities.forEach {
            if (it.assignedByName.isNotBlank()) {
                newNameMap[it.assignedById.trim()] = it.assignedByName
                newNameMap[Utils.normalizeId(it.assignedById)] = it.assignedByName
                newNameMap[Utils.getNumericId(it.assignedById)] = it.assignedByName
            }
        }

        val activities = fetchedActivities.map { activity ->
            val matchingPriority = fetchedPriorities.find {
                it.actionNumber.trim().equals(activity.actionNumber.trim(), ignoreCase = true)
            }?.priority ?: activity.priority

            val targetId = activity.actionNumber.replace("ACT-", "").trim()
            
            val matchingAssignedBy = fetchedAssignedBy.filter { record ->
                val recordActionId = record.actionNumber.trim()
                recordActionId.equals(targetId, ignoreCase = true) || 
                recordActionId.equals(activity.actionNumber.trim(), ignoreCase = true) ||
                recordActionId.replace("ACT-", "").equals(targetId, ignoreCase = true)
            }
            val firstMatch = matchingAssignedBy.firstOrNull()

            val resolvedAssignedTo = if (activity.assignedTo.isEmpty()) {
                matchingAssignedBy.flatMap { it.assignedTo }
            } else {
                activity.assignedTo
            }
            
            val activityHistory = fetchedHistory.filter { record ->
                val recordActionId = record.actionId.trim()
                recordActionId.equals(targetId, ignoreCase = true) || 
                recordActionId.equals(activity.actionNumber.trim(), ignoreCase = true) ||
                recordActionId.replace("ACT-", "").equals(targetId, ignoreCase = true)
            }.sortedWith(compareBy<ActionHistory> { Utils.getTimestamp(it.updatedAt) ?: 0L }.thenBy { it.id })
            
            val latestHistory = activityHistory.lastOrNull()
            val resolvedLastUpdatedBy = latestHistory?.createdBy ?: activity.assignedById

            val resolvedAssignedById = resolveStaffId(firstMatch?.assignedById ?: activity.assignedById, fetchedStaff, currentUser)
            val resolvedAssignedByName = firstMatch?.assignedByName ?: activity.assignedByName

            val nestedAttachments = activity.attachments
            val standaloneMatch = fetchedAttachments.filter { attachment ->
                attachment.actionNumber.trim().equals(activity.actionNumber.trim(), ignoreCase = true)
            }

            val allAttachments = (nestedAttachments + standaloneMatch + sessionAttachments)
                .filter { it.actionNumber.trim().equals(activity.actionNumber.trim(), ignoreCase = true) }
                .distinctBy { it.attachmentId }
                .filter { it.attachmentId.isNotBlank() }

            syncActivityProgress(activity.copy(
                assignedTo = resolvedAssignedTo,
                attachments = allAttachments,
                priority = matchingPriority,
                lastUpdatedBy = resolvedLastUpdatedBy,
                assignedById = resolvedAssignedById,
                assignedByName = resolvedAssignedByName
            ), fetchedStatus, fetchedStaff, currentUser, forceCalculate = false)
        }

        return RefreshResult(
            activities = activities,
            staff = fetchedStaff,
            status = fetchedStatus,
            channels = fetchedChannels,
            subChannels = fetchedSubChannels,
            categories = fetchedCategories,
            subCategories = fetchedSubCategories,
            subCategories2 = fetchedSubCategories2,
            roles = fetchedRoles,
            staffRoles = fetchedStaffRoles,
            priorityDefinitions = fetchedPriorityValues,
            nameMap = newNameMap,
            history = fetchedHistory
        )
    }

    override suspend fun addOrUpdateActivity(
        activityData: Activity,
        currentUser: User?,
        editingActivity: Activity?,
        activities: List<Activity>
    ): SaveResult {
        // Need fetchedStatus and fetchedStaff for syncActivityProgress
        val fetchedStatus = apiService.getStatusList()
        val fetchedStaff = apiService.getStaff()

        val finalActivity = syncActivityProgress(activityData.copy(
            lastUpdatedBy = currentUser?.staffId ?: "Unknown"
        ), fetchedStatus, fetchedStaff, currentUser)

        val completionInt = finalActivity.completionRate.replace("%", "").toIntOrNull() ?: 0
        
        var updatedActivityToUse: Activity? = null
        val actionId = if (editingActivity == null) {
            val nextNum = activities
                .mapNotNull {
                    it.actionNumber.substringAfter("ACT-")
                        .substringBefore("-")
                        .toIntOrNull()
                }
                .maxOrNull() ?: 1000
            val nextId = "ACT-${nextNum + 1}"
            
            val creatorId = currentUser?.staffId ?: "Anonymous"
            val creatorName = currentUser?.fullName ?: "Anonymous"
            
            val newActivity = finalActivity.copy(
                id = nextId, 
                actionNumber = nextId,
                assignedById = creatorId,
                assignedByName = creatorName
            )
            apiService.addActivity(newActivity)
            
            val assignedBy = AssignedBy(
                id = nextId,
                actionNumber = nextId,
                assignedById = creatorId,
                assignedByName = creatorName,
                assignedTo = finalActivity.assignedTo
            )
            apiService.addAssignedBy(assignedBy)
            
            val priorityInfo = PriorityInfo(
                id = nextId,
                actionNumber = nextId,
                priority = finalActivity.priority
            )
            apiService.addPriority(priorityInfo)
            
            nextId
        } else {
            val activityId = editingActivity.id.ifBlank { finalActivity.actionNumber }
            val updatedActivity = finalActivity.copy(id = activityId)
            updatedActivityToUse = updatedActivity
            apiService.updateActivity(updatedActivity)
            
            val assignedBy = AssignedBy(
                id = activityId,
                actionNumber = finalActivity.actionNumber,
                assignedById = finalActivity.assignedById.ifBlank { currentUser?.staffId ?: "Anonymous" },
                assignedByName = finalActivity.assignedByName.ifBlank { currentUser?.fullName ?: "Anonymous" },
                assignedTo = finalActivity.assignedTo
            )
            apiService.updateAssignedBy(assignedBy)
            
            val priorityInfo = PriorityInfo(
                id = activityId,
                actionNumber = finalActivity.actionNumber,
                priority = finalActivity.priority
            )
            apiService.updatePriority(priorityInfo)
            
            finalActivity.actionNumber
        }
        
        val now = getPlatform().currentDateTime
        val numericActionId = actionId.replace("ACT-", "").trim()
        
        val updateContext = if (editingActivity == null) {
            "Record Created"
        } else {
            val changes = mutableListOf<String>()
            if (activityData.channel != editingActivity.channel) changes.add("Channel")
            if (activityData.category != editingActivity.category) changes.add("Category")
            if (activityData.description != editingActivity.description) changes.add("Description")
            if (activityData.priority != editingActivity.priority) changes.add("Priority")
            if (activityData.targetDate != editingActivity.targetDate) changes.add("Target Date")
            
            if (changes.isNotEmpty()) "Profile Updated: ${changes.joinToString(", ")}"
            else "Record Updated"
        }

        val historyRecord = ActionHistory(
            id = Utils.getTimestamp(now) ?: (10000..99999).random().toLong(),
            actionId = numericActionId,
            createdAt = now,
            createdBy = currentUser?.staffId ?: "Anonymous",
            updatedAt = now,
            updatedBy = currentUser?.staffId ?: "Anonymous", 
            completionRate = completionInt,
            actionResponse = updateContext
        )
        apiService.addHistoryRecord(historyRecord)

        return SaveResult(updatedActivityToUse ?: finalActivity, historyRecord, actionId)
    }

    override suspend fun updateStaffProgress(
        actionNumber: String,
        staffId: String,
        progress: Int,
        response: String,
        currentUser: User?,
        activities: List<Activity>,
        statusList: List<Status>,
        staffList: List<Staff>
    ): ProgressUpdateResult {
        val activity = activities.find { it.actionNumber == actionNumber } ?: throw Exception("Activity not found")
        
        val updatedProgressMap = activity.staffProgress.toMutableMap()
        val targetId = if (staffId == "AGGREGATED") "AGGREGATED" else resolveStaffId(staffId, staffList, currentUser)

        val updatedActivity = if (targetId == "AGGREGATED") {
            activity.copy(
                completionRate = "$progress%",
                actionStatus = when {
                    progress == 100 -> statusList.find { it.name.equals("finished", ignoreCase = true) }?.id ?: 3
                    progress > 0 -> statusList.find { it.name.equals("in progress", ignoreCase = true) }?.id ?: 2
                    else -> statusList.find { it.name.equals("assigned", ignoreCase = true) }?.id ?: 1
                },
                lastUpdatedBy = currentUser?.staffId ?: "Anonymous"
            )
        } else {
            updatedProgressMap[targetId] = progress.coerceIn(0, 100)
            syncActivityProgress(activity.copy(
                staffProgress = updatedProgressMap,
                lastUpdatedBy = currentUser?.staffId ?: "Anonymous"
            ), statusList, staffList, currentUser)
        }
        
        apiService.updateActivity(updatedActivity)
        
        val now = getPlatform().currentDateTime
        val numericActionId = actionNumber.replace("ACT-", "").trim()
        
        val historyRecord = ActionHistory(
            id = Utils.getTimestamp(now) ?: (10000..99999).random().toLong(),
            actionId = numericActionId,
            createdAt = now,
            createdBy = currentUser?.staffId ?: "Anonymous",
            updatedAt = now,
            updatedBy = currentUser?.staffId ?: "Anonymous",
            completionRate = progress,
            actionResponse = if (targetId == "AGGREGATED") "Overall Progress Updated: $response" else response.ifBlank { "Progress Updated" }
        )
        apiService.addHistoryRecord(historyRecord)

        return ProgressUpdateResult(updatedActivity, historyRecord)
    }

    override suspend fun deleteActivity(actionNumber: String) {
        apiService.deleteActivity(actionNumber)
    }

    override suspend fun addAttachment(
        attachment: Attachment,
        currentUser: User?,
        activities: List<Activity>
    ): AttachmentResult {
        apiService.addAttachment(attachment)
        
        val actionNumber = attachment.actionNumber
        val activity = activities.find { it.actionNumber.equals(actionNumber, ignoreCase = true) } ?: throw Exception("Activity not found")
        
        val now = getPlatform().currentDateTime
        val currentUserId = currentUser?.staffId ?: "Anonymous"
        val personalProgress = activity.staffProgress[currentUserId] ?: 0
        val numericActionId = actionNumber.replace("ACT-", "").trim()
        
        val historyRecord = ActionHistory(
            id = Utils.getTimestamp(now) ?: (10000..99999).random().toLong(),
            actionId = numericActionId,
            createdAt = now,
            createdBy = currentUserId,
            updatedAt = now,
            updatedBy = currentUserId,
            completionRate = personalProgress,
            actionResponse = "File Uploaded: ${attachment.fileName}"
        )
        apiService.addHistoryRecord(historyRecord)

        val merged = (activity.attachments + attachment).distinctBy { it.attachmentId }
        val updatedActivity = activity.copy(attachments = merged)
        
        return AttachmentResult(updatedActivity, historyRecord)
    }

    override suspend fun deleteAttachment(attachmentId: String) {
        apiService.deleteAttachment(attachmentId)
    }

    override suspend fun fetchActionHistory(actionNumber: String?): List<ActionHistory> {
        return apiService.getActionHistory(actionNumber)
    }

    private fun resolveStaffId(idOrName: String, staffList: List<Staff>, currentUser: User?): String {
        val trimmed = idOrName.trim()
        if (trimmed.isEmpty()) return ""
        
        if (trimmed.equals("Me", ignoreCase = true) && currentUser != null) {
            return currentUser.staffId
        }
        
        val norm = Utils.normalizeId(trimmed)
        val num = Utils.getNumericId(trimmed)
        
        val byId = staffList.find { 
            val sid = it.id.trim()
            sid.equals(trimmed, ignoreCase = true) || 
            Utils.normalizeId(sid) == norm || 
            (num.isNotEmpty() && Utils.getNumericId(sid) == num)
        }
        if (byId != null) return byId.id
        
        val byName = staffList.find { 
            it.fullName.trim().equals(trimmed, ignoreCase = true) || 
            it.name.trim().equals(trimmed, ignoreCase = true) ||
            Utils.normalizeId(it.fullName) == norm
        }
        return byName?.id ?: trimmed
    }

    private fun syncActivityProgress(
        activity: Activity,
        statusList: List<Status>,
        staffList: List<Staff>,
        currentUser: User?,
        forceCalculate: Boolean = true
    ): Activity {
        val normalizedAssignees = activity.assignedTo
            .map { resolveStaffId(it, staffList, currentUser) }
            .filter { it.isNotBlank() }
            .distinct()
            
        val currentProgress = activity.staffProgress.mapKeys { resolveStaffId(it.key, staffList, currentUser) }.toMutableMap()

        if (!forceCalculate && currentProgress.values.all { it == 0 }) {
            return activity.copy(
                assignedTo = normalizedAssignees,
                staffProgress = currentProgress
            )
        }
        
        normalizedAssignees.forEach { staffId ->
            if (staffId !in currentProgress) {
                currentProgress[staffId] = 0
            }
        }
        
        val keysToRemove = currentProgress.keys.filter { it !in normalizedAssignees }
        keysToRemove.forEach { currentProgress.remove(it) }
        
        val avgProgress = if (normalizedAssignees.isNotEmpty()) {
            currentProgress.values.sum().toFloat() / normalizedAssignees.size
        } else 0f
        
        val completionInt = avgProgress.toInt()
        val syncedStatus = when {
            completionInt == 100 -> statusList.find { it.name.equals("finished", ignoreCase = true) }?.id ?: 3
            completionInt > 0 -> statusList.find { it.name.equals("in progress", ignoreCase = true) }?.id ?: 2
            activity.actionStatus == (statusList.find { it.name.equals("finished", ignoreCase = true) }?.id ?: 3) || 
            activity.actionStatus == (statusList.find { it.name.equals("in progress", ignoreCase = true) }?.id ?: 2) -> 
                statusList.find { it.name.equals("assigned", ignoreCase = true) }?.id ?: 1
            else -> activity.actionStatus
        }
        
        return activity.copy(
            assignedTo = normalizedAssignees,
            staffProgress = currentProgress,
            completionRate = "$completionInt%",
            actionStatus = syncedStatus
        )
    }
}
