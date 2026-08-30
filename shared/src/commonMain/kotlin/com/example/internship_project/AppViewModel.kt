package com.example.internship_project

import androidx.compose.runtime.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class AppViewModel(
    private val apiService: ApiService,
    private val scope: CoroutineScope
) {
    var activities by mutableStateOf<List<Activity>>(emptyList())
        private set
    var staffList by mutableStateOf<List<Staff>>(emptyList())
        private set
    var statusList by mutableStateOf<List<Status>>(emptyList())
        private set
    var channelList by mutableStateOf<List<Channel>>(emptyList())
        private set
    var subChannelList by mutableStateOf<List<SubChannel>>(emptyList())
        private set
    var categoryList by mutableStateOf<List<Category>>(emptyList())
        private set
    var subCategoryList by mutableStateOf<List<SubCategory>>(emptyList())
        private set
    var subCategory2List by mutableStateOf<List<SubCategory2>>(emptyList())
        private set
    var roleList by mutableStateOf<List<Role>>(emptyList())
        private set
    var staffRoleList by mutableStateOf<List<StaffRole>>(emptyList())
        private set
    var userCredentials by mutableStateOf<List<User>>(emptyList())
        private set
    var isLoading by mutableStateOf(true)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    // Local Session Persistence
    private val sessionAttachments = mutableStateListOf<Attachment>()

    // Navigation & Auth State
    var currentScreen by mutableStateOf(Screen.Login)
    var currentUser by mutableStateOf<User?>(null)
    var editingActivity by mutableStateOf<Activity?>(null)
    var selectedDetailId by mutableStateOf<String?>(null)
    
    // File Viewing State
    var viewingAttachment by mutableStateOf<Attachment?>(null)
    var viewingFileContent by mutableStateOf<String?>(null)
    var viewingFileBytes by mutableStateOf<ByteArray?>(null)

    // Filter States (Simplified, removing specialized Filter Screen states if not used on Dashboard)
    var filterActionId by mutableStateOf("")
    var filterCompletionRate by mutableStateOf("")
    var selectedStatus by mutableStateOf("All")
    var selectedStaffList by mutableStateOf<List<String>>(emptyList())
    var selectedPriority by mutableStateOf("All")
    var selectedChannel by mutableStateOf("All")
    var selectedSubChannel by mutableStateOf("All")
    var selectedCategory by mutableStateOf("All")
    var selectedSubCategoryFilter by mutableStateOf("All")
    var selectedSubCategory2Filter by mutableStateOf("All")
    var selectedStartDate by mutableStateOf<Long?>(null)
    var selectedEndDate by mutableStateOf<Long?>(null)
    var selectedAssignedByList by mutableStateOf<List<String>>(emptyList())
    
    // Search query from the Dashboard Top Bar
    var searchQuery by mutableStateOf("")
    
    // UI Preference States
    var showDashboardPercentages by mutableStateOf(false)
    
    var showMyActionsOnly by mutableStateOf(false)
    var showAssignedByMeOnly by mutableStateOf(false)
    var selectedSortOrder by mutableStateOf("Lately Added")

    // UI Persistence States
    var expandedActionId by mutableStateOf<String?>(null)
    var lastEditedActionId by mutableStateOf<String?>(null)

    var priorityDefinitions by mutableStateOf<List<PriorityValue>>(emptyList())
    
    // Action History State
    var historyCache by mutableStateOf<Map<String, List<ActionHistory>>>(emptyMap())
        private set
    var selectedHistoryActionId by mutableStateOf<String?>(null)

    init {
        fetchInitialData()
    }

    private fun fetchInitialData() {
        scope.launch {
            isLoading = true
            try {
                val fetchedStaff = apiService.getStaff()
                val fetchedStaffRoles = apiService.getStaffRoles()
                val fetchedRoles = apiService.getRoles()
                
                staffList = fetchedStaff
                staffRoleList = fetchedStaffRoles
                roleList = fetchedRoles
                priorityDefinitions = apiService.getPriorityValues()
                
                // Build user credentials from staff and their roles
                userCredentials = fetchedStaff.map { staff ->
                    val roleId = fetchedStaffRoles.find { it.staffId == staff.id }?.roleId ?: 0
                    User(
                        staffId = staff.id,
                        name = staff.name,
                        surname = staff.surname,
                        mailAddress = staff.mailAddress,
                        roleId = roleId,
                        password = staff.password
                    )
                }
            } catch (e: Exception) {
                println("Failed to fetch initial data: ${e.message}")
                errorMessage = "Failed to connect to authentication server."
            } finally {
                isLoading = false
            }
        }
    }

    fun getPriorityName(id: Int): String {
        return priorityDefinitions.find { it.id == id }?.name ?: Utils.getPriorityName(id)
    }

    fun getRoleName(id: Int): String {
        return roleList.find { it.id == id }?.name ?: "Unknown Role"
    }

    private fun getStatusId(name: String): Int {
        return statusList.find { it.name.equals(name, ignoreCase = true) }?.id ?: 1
    }

    private fun isPriorityMatch(activityPriority: Int, targetPriority: String): Boolean {
        if (targetPriority == "All") return true
        val name = getPriorityName(activityPriority).lowercase()
        val target = targetPriority.lowercase()
        
        return if (target == "high" || target == "urgent") {
            name == "high" || name == "urgent"
        } else {
            name == target
        }
    }

    fun refresh() {
        scope.launch {
            isLoading = true
            try {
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

                priorityDefinitions = fetchedPriorityValues

                activities = fetchedActivities.map { activity ->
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
                    val pulledAssignedTo = matchingAssignedBy.flatMap { it.assignedTo }
                    
                    val finalAssignedTo = (activity.assignedTo + pulledAssignedTo).distinct()

                    val activityHistory = fetchedHistory.filter { record ->
                        val recordActionId = record.actionId.trim()
                        recordActionId.equals(targetId, ignoreCase = true) || 
                        recordActionId.equals(activity.actionNumber.trim(), ignoreCase = true) ||
                        recordActionId.replace("ACT-", "").equals(targetId, ignoreCase = true)
                    }.sortedWith(compareBy<ActionHistory> { Utils.getTimestamp(it.updatedAt) ?: 0L }.thenBy { it.id })
                    
                    val latestHistory = activityHistory.lastOrNull()
                    val resolvedLastUpdatedBy = latestHistory?.createdBy ?: firstMatch?.assignedById ?: activity.assignedById

                    val nestedAttachments = activity.attachments
                    val standaloneMatch = fetchedAttachments.filter { attachment ->
                        attachment.actionNumber.trim().equals(activity.actionNumber.trim(), ignoreCase = true)
                    }

                    val allAttachments = (nestedAttachments + standaloneMatch + sessionAttachments)
                        .filter { it.actionNumber.trim().equals(activity.actionNumber.trim(), ignoreCase = true) }
                        .distinctBy { it.attachmentId }
                        .filter { it.attachmentId.isNotBlank() }

                    // Reconstruct staff progress from history
                    val reconstructedProgress = finalAssignedTo.associateWith { staffId ->
                        val staffLatest = activityHistory
                            .filter { it.updatedBy.trim().equals(staffId.trim(), ignoreCase = true) }
                            .lastOrNull()
                        staffLatest?.completionRate ?: 0
                    }.toMutableMap()

                    // If the map is empty but there's a completion rate, or if the average doesn't match
                    // and we have an override history record, we should respect the activity's rate.
                    val avgReconstructed = if (reconstructedProgress.isNotEmpty()) reconstructedProgress.values.sum().toFloat() / reconstructedProgress.size else 0f
                    val activityRateInt = activity.completionRate.replace("%", "").toIntOrNull() ?: 0
                    
                    // If no one has progress recorded but the activity has 100%, assume everyone is done
                    if (avgReconstructed == 0f && activityRateInt == 100) {
                        reconstructedProgress.keys.forEach { reconstructedProgress[it] = 100 }
                    }

                    activity.copy(
                        assignedTo = finalAssignedTo,
                        attachments = allAttachments,
                        priority = matchingPriority,
                        assignedById = firstMatch?.assignedById ?: activity.assignedById,
                        assignedByName = firstMatch?.assignedByName ?: activity.assignedByName,
                        lastUpdatedBy = resolvedLastUpdatedBy,
                        staffProgress = reconstructedProgress
                    )
                }

                staffList = fetchedStaff
                statusList = fetchedStatus
                channelList = fetchedChannels
                subChannelList = fetchedSubChannels
                categoryList = fetchedCategories
                subCategoryList = fetchedSubCategories
                subCategory2List = fetchedSubCategories2
                roleList = fetchedRoles
                staffRoleList = fetchedStaffRoles
                errorMessage = null
            } catch (e: Exception) {
                errorMessage = e.message ?: "Failed to fetch data"
            } finally {
                isLoading = false
            }
        }
    }

    fun login(user: User) {
        currentUser = user
        currentScreen = Screen.Filter
        refresh()
    }

    fun logout() {
        currentUser = null
        showMyActionsOnly = false
        showAssignedByMeOnly = false
        currentScreen = Screen.Login
        resetFilters()
        fetchInitialData()
    }

    fun addOrUpdateActivity(activityData: Activity) {
        scope.launch {
            try {
                var finalActivity = activityData.copy(
                    lastUpdatedBy = currentUser?.staffId ?: "Unknown"
                )

                val currentProgress = (editingActivity?.staffProgress ?: emptyMap()).toMutableMap()
                val keysToRemove = currentProgress.keys.filter { it !in finalActivity.assignedTo }
                keysToRemove.forEach { currentProgress.remove(it) }
                finalActivity.assignedTo.forEach { staffId ->
                    if (staffId !in currentProgress) {
                        currentProgress[staffId] = 0
                    }
                }
                
                val avgProgress = if (currentProgress.isNotEmpty()) {
                    currentProgress.values.sum().toFloat() / currentProgress.size
                } else 0f
                
                val assigneesChanged = editingActivity != null && 
                                      editingActivity!!.assignedTo.toSet() != finalActivity.assignedTo.toSet()

                val finalCompletionRate = if (assigneesChanged) {
                    // If assignees changed, force recalculate cumulative progress
                    "${avgProgress.toInt()}%"
                } else if (activityData.completionRate != "${avgProgress.toInt()}%") {
                    // Manual override from form (user specifically typed a value)
                    activityData.completionRate
                } else {
                    "${avgProgress.toInt()}%"
                }
                
                val completionInt = finalCompletionRate.replace("%", "").toIntOrNull() ?: 0
                val isFinished = completionInt == 100

                finalActivity = finalActivity.copy(
                    staffProgress = currentProgress,
                    completionRate = finalCompletionRate,
                    actionStatus = if (isFinished) getStatusId("finished") else if (completionInt > 0) getStatusId("in progress") else finalActivity.actionStatus
                )
                
                val actionId = if (editingActivity == null) {
                    val nextNum = activities
                        .mapNotNull {
                            it.actionNumber.substringAfter("ACT-")
                                .substringBefore("-")
                                .toIntOrNull()
                        }
                        .maxOrNull() ?: 1000
                    val nextId = "ACT-${nextNum + 1}"
                    val newActivity = finalActivity.copy(id = nextId, actionNumber = nextId)
                    apiService.addActivity(newActivity)
                    
                    val assignedBy = AssignedBy(
                        id = nextId,
                        actionNumber = nextId,
                        assignedById = currentUser?.staffId ?: "Anonymous",
                        assignedByName = currentUser?.fullName ?: "Anonymous",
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
                    val activityId = editingActivity?.id?.ifBlank { finalActivity.actionNumber } ?: finalActivity.actionNumber
                    val updatedActivity = finalActivity.copy(id = activityId)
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
                
                // Record this change in history
                val historyRecord = ActionHistory(
                    id = (10000..99999).random().toLong(),
                    actionId = actionId,
                    createdAt = getPlatform().currentDateTime,
                    createdBy = currentUser?.staffId ?: "Anonymous",
                    updatedAt = getPlatform().currentDateTime,
                    updatedBy = currentUser?.staffId ?: "Anonymous", 
                    completionRate = completionInt
                )
                apiService.addHistoryRecord(historyRecord)
                
                expandedActionId = actionId
                lastEditedActionId = actionId
                refresh()
                
                if (selectedDetailId != null) {
                    selectedDetailId = actionId
                    currentScreen = Screen.ActivityDetails
                } else {
                    currentScreen = Screen.Dashboard
                }
            } catch (e: Exception) {
                println("Error saving activity: ${e.message}")
                errorMessage = "Failed to save changes. Please check connection."
                refresh()
            }
        }
    }

    fun updateStaffProgress(actionNumber: String, staffId: String, progress: Int) {
        scope.launch {
            try {
                val activity = activities.find { it.actionNumber == actionNumber } ?: return@launch
                
                val avgProgress: Float
                var finalStatus = activity.actionStatus
                val updatedProgressMap = activity.staffProgress.toMutableMap()

                if (staffId == "AGGREGATED") {
                    // Manual override of the overall completion rate
                    avgProgress = progress.toFloat()
                } else {
                    // Normal per-staff update
                    updatedProgressMap[staffId] = progress.coerceIn(0, 100)
                    avgProgress = if (updatedProgressMap.isNotEmpty()) {
                        updatedProgressMap.values.sum().toFloat() / updatedProgressMap.size
                    } else progress.toFloat()
                }
                
                val isFinished = (staffId == "AGGREGATED" && progress == 100) || 
                                 (staffId != "AGGREGATED" && updatedProgressMap.isNotEmpty() && updatedProgressMap.values.all { it == 100 })
                
                finalStatus = if (isFinished) getStatusId("finished") 
                              else if (avgProgress > 0) getStatusId("in progress") 
                              else activity.actionStatus

                val updatedActivity = activity.copy(
                    id = activity.id.ifBlank { activity.actionNumber },
                    staffProgress = updatedProgressMap,
                    completionRate = "${avgProgress.toInt()}%",
                    actionStatus = finalStatus,
                    lastUpdatedBy = currentUser?.staffId ?: "Anonymous"
                )
                
                apiService.updateActivity(updatedActivity)

                // Record this update in history
                val historyRecord = ActionHistory(
                    id = (10000..99999).random().toLong(),
                    actionId = actionNumber,
                    createdAt = getPlatform().currentDateTime,
                    createdBy = currentUser?.staffId ?: "Anonymous",
                    updatedAt = getPlatform().currentDateTime,
                    updatedBy = currentUser?.staffId ?: "Anonymous",
                    completionRate = avgProgress.toInt()
                )
                apiService.addHistoryRecord(historyRecord)

                refresh()
            } catch (e: Exception) {
                println("Error updating progress: ${e.message}")
                refresh()
            }
        }
    }

    fun deleteActivity(actionNumber: String) {
        scope.launch {
            try {
                apiService.deleteActivity(actionNumber)
                if (expandedActionId == actionNumber) expandedActionId = null
                refresh()
            } catch (_: Exception) {
                refresh()
            }
        }
    }

    fun pickAndAddAttachment(actionNumber: String) {
        val selected = getPlatform().pickFile()

        if (selected != null) {
            scope.launch {
                try {
                    val attachment = Attachment(
                        attachmentId = "ATT-${(1000..9999).random()}",
                        actionNumber = actionNumber,
                        fileName = selected.name,
                        fileSize = Utils.formatFileSize(selected.size),
                        fileType = selected.type,
                        filePath = selected.path,
                        uploadedBy = currentUser?.fullName ?: "Guest",
                        uploadedAt = getPlatform().currentDate
                    )

                    sessionAttachments.add(attachment)
                    
                    activities = activities.map { activity ->
                        if (activity.actionNumber.trim().equals(actionNumber.trim(), ignoreCase = true)) {
                            val merged = (activity.attachments + attachment).distinctBy { it.attachmentId }
                            activity.copy(attachments = merged)
                        } else activity
                    }

                    apiService.addAttachment(attachment)
                    refresh()

                } catch (e: Exception) {
                    println("Failed to save attachment: ${e.message}")
                    refresh()
                }
            }
        }
    }

    fun deleteAttachment(attachmentId: String) {
        scope.launch {
            try {
                sessionAttachments.removeAll { it.attachmentId == attachmentId }
                apiService.deleteAttachment(attachmentId)
                refresh()
            } catch (_: Exception) {
                refresh()
            }
        }
    }

    fun openAttachment(attachment: Attachment) {
        if (attachment.filePath.isNotBlank()) {
            viewingAttachment = attachment
            scope.launch {
                isLoading = true
                try {
                    val extension = attachment.fileName.substringAfterLast(".", "").lowercase()
                    val textExtensions = listOf("txt", "csv", "log", "json", "xml", "kt", "java", "md", "sql", "yaml", "yml")
                    val previewBytes = getPlatform().renderPreview(attachment.filePath)
                    
                    if (previewBytes != null) {
                        viewingFileBytes = previewBytes
                        viewingFileContent = null
                    } else if (textExtensions.contains(extension)) {
                        viewingFileContent = getPlatform().readTextFile(attachment.filePath)
                        viewingFileBytes = null
                    } else {
                        viewingFileContent = null
                        viewingFileBytes = null
                    }
                    currentScreen = Screen.FileViewer
                } catch (e: Exception) {
                    println("Error loading attachment: ${e.message}")
                    viewingFileContent = "Error: Could not load file."
                } finally {
                    isLoading = false
                }
            }
        }
    }
    
    fun openExternally(attachment: Attachment) {
        if (attachment.filePath.isNotBlank()) {
            getPlatform().openFile(attachment.filePath)
        }
    }

    fun resetFilters() {
        filterActionId = ""
        filterCompletionRate = ""
        selectedStatus = "All"
        selectedStaffList = emptyList()
        selectedPriority = "All"
        selectedChannel = "All"
        selectedSubChannel = "All"
        selectedCategory = "All"
        selectedSubCategoryFilter = "All"
        selectedSubCategory2Filter = "All"
        selectedStartDate = null
        selectedEndDate = null
        selectedAssignedByList = emptyList()
        selectedDetailId = null
        
        searchQuery = ""
        showMyActionsOnly = false
        showAssignedByMeOnly = false
        selectedSortOrder = "Lately Added"
    }

    fun toggleStaffFilter(name: String) {
        if (name == "All") {
            selectedStaffList = emptyList()
            return
        }
        val current = selectedStaffList.toMutableList()
        if (current.contains(name)) {
            current.remove(name)
        } else {
            current.add(name)
        }
        selectedStaffList = current
    }

    fun toggleAssignedByFilter(name: String) {
        if (name == "All") {
            selectedAssignedByList = emptyList()
            return
        }
        val current = selectedAssignedByList.toMutableList()
        if (current.contains(name)) {
            current.remove(name)
        } else {
            current.add(name)
        }
        selectedAssignedByList = current
    }

    fun toggleExpansion(actionNumber: String) {
        val expanding = expandedActionId != actionNumber
        expandedActionId = if (expanding) actionNumber else null
        
        if (expanding) {
            fetchHistory(actionNumber)
        }
    }
    
    fun viewHistory(actionNumber: String) {
        selectedHistoryActionId = actionNumber
        currentScreen = Screen.ActionHistory
        fetchHistory(actionNumber)
    }

    fun viewGlobalHistory() {
        selectedHistoryActionId = null
        currentScreen = Screen.ActionHistory
        scope.launch {
            try {
                val history = apiService.getActionHistory(null)
                historyCache = historyCache + ("GLOBAL" to history.sortedByDescending { Utils.getTimestamp(it.updatedAt) ?: 0L })
            } catch (_: Exception) {}
        }
    }

    private fun fetchHistory(actionNumber: String) {
        scope.launch {
            try {
                val history = apiService.getActionHistory(actionNumber)
                val targetId = actionNumber.replace("ACT-", "").trim()
                val filtered = history.filter { record ->
                    val recordActionId = record.actionId.trim()
                    recordActionId.equals(targetId, ignoreCase = true) || 
                    recordActionId.equals(actionNumber.trim(), ignoreCase = true) ||
                    recordActionId.replace("ACT-", "").equals(targetId, ignoreCase = true)
                }.distinctBy { it.id }
                
                historyCache = historyCache + (actionNumber to filtered.sortedByDescending { Utils.getTimestamp(it.updatedAt) ?: 0L })
            } catch (e: Exception) {
                println("Failed to fetch history for $actionNumber: ${e.message}")
            }
        }
    }

    fun getFilteredActivities(excludeStatus: Boolean = false): List<Activity> {
        val rawQueryFromDashboard = searchQuery.trim()
        val normalizedDashboardQuery = Utils.normalizeId(rawQueryFromDashboard)
        
        return activities.filter { activity ->
            val normalizedId = Utils.normalizeId(activity.actionNumber)
            val isDashboardIdMatch = normalizedDashboardQuery.isNotEmpty() && normalizedId.contains(normalizedDashboardQuery)
            val matchesDashboardSearch = rawQueryFromDashboard.isEmpty() || 
                              activity.description.contains(rawQueryFromDashboard, ignoreCase = true) || 
                              isDashboardIdMatch

            val normalizedFilterId = Utils.normalizeId(filterActionId)
            val matchesFilterActionId = filterActionId.isEmpty() || 
                                       normalizedId.contains(normalizedFilterId)
            
            val matchesCompletionRate = filterCompletionRate.isEmpty() || 
                                       activity.completionRate.contains(filterCompletionRate)

            val matchesPriority = isPriorityMatch(activity.priority, selectedPriority)

            val statusName = activity.getStatusName(statusList).lowercase()
            val matchesStatus = if (excludeStatus) true else when (selectedStatus) {
                "All" -> true
                "Overdue" -> !listOf("finished", "cancelled").contains(statusName) && Utils.isOverdue(activity.targetDate)
                "Due Today" -> !listOf("finished", "cancelled").contains(statusName) && Utils.isDueToday(activity.targetDate)
                "Urgent" -> isPriorityMatch(activity.priority, "High")
                else -> statusName.equals(selectedStatus, ignoreCase = true)
            }

            val matchesStaff = selectedStaffList.isEmpty() || activity.getAssignedToNames(staffList).any { staffName ->
                selectedStaffList.any { selected -> staffName.equals(selected, ignoreCase = true) }
            }
            
            val matchesAssignedBy = selectedAssignedByList.isEmpty() || selectedAssignedByList.any { selected ->
                activity.assignedByName.equals(selected, ignoreCase = true) ||
                staffList.find { it.id == activity.assignedById }?.fullName.equals(selected, ignoreCase = true) ||
                staffList.find { it.id == activity.assignedById }?.name.equals(selected, ignoreCase = true)
            }

            val matchesChannel = if (selectedChannel == "All") true 
                                 else channelList.find { it.name == selectedChannel }?.id == activity.channel
            val matchesSubChannel = if (selectedSubChannel == "All") true
                                    else subChannelList.find { it.name == selectedSubChannel }?.id == activity.subChannel
            
            val matchesCategory = if (selectedCategory == "All") true
                                  else categoryList.find { it.name == selectedCategory }?.id == activity.category
            val matchesSubCategory = if (selectedSubCategoryFilter == "All") true
                                     else subCategoryList.find { it.name == selectedSubCategoryFilter }?.id == activity.subCategory
            val matchesSubCategory2 = if (selectedSubCategory2Filter == "All") true
                                      else subCategory2List.find { it.name == selectedSubCategory2Filter }?.id == activity.subCategory2

            val dateMatches = if (selectedStartDate != null) {
                val activityTime = Utils.getTimestamp(activity.targetDate) ?: 0L
                val end = selectedEndDate ?: selectedStartDate!!
                activityTime in selectedStartDate!!..end
            } else true

            val matchesMyActions = !showMyActionsOnly || (currentUser != null && 
                activity.isAssignedTo(currentUser!!.staffId, currentUser?.fullName)
            )
            val matchesAssignedByMe = !showAssignedByMeOnly || (currentUser != null && 
                (activity.assignedById == currentUser?.staffId || activity.assignedByName.equals(currentUser?.fullName, ignoreCase = true))
            )

            matchesDashboardSearch && matchesFilterActionId && matchesCompletionRate &&
            matchesPriority && matchesStatus && matchesStaff && matchesAssignedBy &&
            matchesChannel && matchesSubChannel && matchesCategory &&
            matchesSubCategory && matchesSubCategory2 && dateMatches &&
            matchesMyActions && matchesAssignedByMe
            
        }.sortedWith { a1, a2 ->
            val n1 = a1.actionNumber.substringAfter("ACT-").substringBefore("-").toIntOrNull() ?: 0
            val n2 = a2.actionNumber.substringAfter("ACT-").substringBefore("-").toIntOrNull() ?: 0
            if (selectedSortOrder == "Lately Added") n2.compareTo(n1) else n1.compareTo(n2)
        }
    }

    fun getScopeFilteredActivities(): List<Activity> {
        return getFilteredActivities(excludeStatus = true)
    }

    fun exportRecords() {
        val filtered = getFilteredActivities()
        val csv = Utils.convertToCSV(
            filtered,
            userCredentials,
            staffList,
            statusList,
            channelList,
            subChannelList,
            categoryList,
            subCategoryList,
            subCategory2List
        )
        getPlatform().saveFile("exported_actions.csv", csv)
    }
}
