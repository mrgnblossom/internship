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
    var statusList by mutableStateOf<List<String>>(emptyList())
        private set
    var channelList by mutableStateOf<List<Channel>>(emptyList())
        private set
    var subChannelList by mutableStateOf<List<SubChannel>>(emptyList())
        private set
    var categoryList by mutableStateOf<List<Category>>(emptyList())
        private set
    var subCategoryList by mutableStateOf<List<SubCategory>>(emptyList())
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
    
    // File Viewing State
    var viewingAttachment by mutableStateOf<Attachment?>(null)
    var viewingFileContent by mutableStateOf<String?>(null)
    var viewingFileBytes by mutableStateOf<ByteArray?>(null)

    // Filter States (Simplified, removing specialized Filter Screen states if not used on Dashboard)
    var filterActionId by mutableStateOf("")
    var filterCompletionRate by mutableStateOf("")
    var selectedStatus by mutableStateOf("All")
    var selectedStaff by mutableStateOf("All")
    var selectedPriority by mutableStateOf("All")
    var selectedChannel by mutableStateOf("All")
    var selectedSubChannel by mutableStateOf("All")
    var selectedCategory by mutableStateOf("All")
    var selectedSubCategoryFilter by mutableStateOf("All")
    var selectedSubCategory2Filter by mutableStateOf("")
    var selectedStartDate by mutableStateOf<Long?>(null)
    var selectedEndDate by mutableStateOf<Long?>(null)
    var selectedAssignedBy by mutableStateOf("All")
    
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
                userCredentials = apiService.getUsers()
                priorityDefinitions = apiService.getPriorityValues()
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
                val fetchedPriorities = apiService.getPriorities()
                val fetchedAssignedBy = apiService.getAssignedBy()

                priorityDefinitions = fetchedPriorityValues

                activities = fetchedActivities.map { activity ->
                    val matchingPriority = fetchedPriorities.find {
                        it.actionNumber.trim().equals(activity.actionNumber.trim(), ignoreCase = true)
                    }?.priority ?: activity.priority

                    val matchingAssignedBy = fetchedAssignedBy.find {
                        it.actionNumber.trim().equals(activity.actionNumber.trim(), ignoreCase = true)
                    }

                    val nestedAttachments = activity.attachments
                    val standaloneMatch = fetchedAttachments.filter { attachment ->
                        attachment.actionNumber.trim().equals(activity.actionNumber.trim(), ignoreCase = true)
                    }

                    val allAttachments = (nestedAttachments + standaloneMatch + sessionAttachments)
                        .filter { it.actionNumber.trim().equals(activity.actionNumber.trim(), ignoreCase = true) }
                        .distinctBy { it.attachmentId }
                        .filter { it.attachmentId.isNotBlank() }

                    activity.copy(
                        attachments = allAttachments,
                        priority = matchingPriority,
                        assignedById = matchingAssignedBy?.assignedById ?: activity.assignedById,
                        assignedByName = matchingAssignedBy?.assignedByName ?: activity.assignedByName
                    )
                }

                staffList = fetchedStaff
                statusList = fetchedStatus
                channelList = fetchedChannels
                subChannelList = fetchedSubChannels
                categoryList = fetchedCategories
                subCategoryList = fetchedSubCategories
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
        currentScreen = Screen.Dashboard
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
                val isFinished = currentProgress.isNotEmpty() && currentProgress.values.all { it == 100 }

                finalActivity = finalActivity.copy(
                    staffProgress = currentProgress,
                    completionRate = "${avgProgress.toInt()}%",
                    actionStatus = if (isFinished) "finished" else if (avgProgress > 0) "in progress" else finalActivity.actionStatus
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
                    val newActivity = finalActivity.copy(actionNumber = nextId)
                    apiService.addActivity(newActivity)
                    nextId
                } else {
                    apiService.updateActivity(finalActivity)
                    finalActivity.actionNumber
                }
                
                expandedActionId = actionId
                lastEditedActionId = actionId
                refresh()
                currentScreen = Screen.Dashboard
            } catch (_: Exception) {
                refresh()
            }
        }
    }

    fun updateStaffProgress(actionNumber: String, staffId: String, progress: Int) {
        scope.launch {
            try {
                val activity = activities.find { it.actionNumber == actionNumber } ?: return@launch
                val updatedProgressMap = activity.staffProgress.toMutableMap()
                updatedProgressMap[staffId] = progress.coerceIn(0, 100)
                
                val avgProgress = if (updatedProgressMap.isNotEmpty()) {
                    updatedProgressMap.values.sum().toFloat() / updatedProgressMap.size
                } else 0f
                
                val isFinished = updatedProgressMap.isNotEmpty() && updatedProgressMap.values.all { it == 100 }
                
                val updatedActivity = activity.copy(
                    staffProgress = updatedProgressMap,
                    completionRate = "${avgProgress.toInt()}%",
                    actionStatus = if (isFinished) "finished" else if (avgProgress > 0) "in progress" else activity.actionStatus,
                    lastUpdatedBy = currentUser?.staffId ?: "Unknown"
                )
                
                apiService.updateActivity(updatedActivity)
                refresh()
            } catch (_: Exception) {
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
                        uploadedBy = currentUser?.name ?: "Guest",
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
        selectedStaff = "All"
        selectedPriority = "All"
        selectedChannel = "All"
        selectedSubChannel = "All"
        selectedCategory = "All"
        selectedSubCategoryFilter = "All"
        selectedSubCategory2Filter = ""
        selectedStartDate = null
        selectedEndDate = null
        selectedAssignedBy = "All"
        
        searchQuery = ""
        showMyActionsOnly = false
        showAssignedByMeOnly = false
        selectedSortOrder = "Lately Added"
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
                historyCache = historyCache + ("GLOBAL" to history)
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
                
                historyCache = historyCache + (actionNumber to filtered)
            } catch (e: Exception) {
                println("Failed to fetch history for $actionNumber: ${e.message}")
            }
        }
    }

    fun getFilteredActivities(): List<Activity> {
        val rawQueryFromDashboard = searchQuery.trim()
        val normalizedDashboardQuery = Utils.normalizeId(rawQueryFromDashboard)
        
        return activities.filter { activity ->
            val normalizedId = Utils.normalizeId(activity.actionNumber)
            val isDashboardIdMatch = normalizedDashboardQuery.isNotEmpty() && normalizedId.contains(normalizedDashboardQuery)
            val matchesDashboardSearch = rawQueryFromDashboard.isEmpty() || 
                              activity.description.contains(rawQueryFromDashboard, ignoreCase = true) || 
                              isDashboardIdMatch

            val matchesFilterActionId = filterActionId.isEmpty() || 
                                       activity.actionNumber.contains(filterActionId, ignoreCase = true)
            
            val matchesCompletionRate = filterCompletionRate.isEmpty() || 
                                       activity.completionRate.contains(filterCompletionRate)

            val matchesPriority = isPriorityMatch(activity.priority, selectedPriority)

            val matchesStatus = when (selectedStatus) {
                "All" -> true
                "Overdue" -> !listOf("finished", "cancelled").contains(activity.actionStatus.lowercase()) && Utils.isOverdue(activity.targetDate)
                "Due Today" -> !listOf("finished", "cancelled").contains(activity.actionStatus.lowercase()) && Utils.isDueToday(activity.targetDate)
                "Urgent" -> isPriorityMatch(activity.priority, "High")
                else -> activity.actionStatus.equals(selectedStatus, ignoreCase = true)
            }

            val matchesStaff = selectedStaff == "All" || activity.assignedTo.any { id ->
                val staffName = staffList.find { it.id == id }?.name ?: id
                staffName.equals(selectedStaff, ignoreCase = true)
            }
            
            val matchesAssignedBy = selectedAssignedBy == "All" || (
                activity.assignedByName.equals(selectedAssignedBy, ignoreCase = true) ||
                staffList.find { it.id == activity.assignedById }?.name.equals(selectedAssignedBy, ignoreCase = true)
            )

            val matchesChannel = if (selectedChannel == "All") true 
                                 else channelList.find { it.name == selectedChannel }?.id == activity.channel
            val matchesSubChannel = if (selectedSubChannel == "All") true
                                    else subChannelList.find { it.name == selectedSubChannel }?.id == activity.subChannel
            
            val matchesCategory = if (selectedCategory == "All") true
                                  else categoryList.find { it.name == selectedCategory }?.id == activity.category
            val matchesSubCategory = if (selectedSubCategoryFilter == "All") true
                                     else subCategoryList.find { it.name == selectedSubCategoryFilter }?.id == activity.subCategory
            val matchesSubCategory2 = selectedSubCategory2Filter.isEmpty() || 
                                      activity.subCategory2.contains(selectedSubCategory2Filter, ignoreCase = true)

            val dateMatches = if (selectedStartDate != null) {
                val activityTime = Utils.getTimestamp(activity.targetDate) ?: 0L
                val end = selectedEndDate ?: selectedStartDate!!
                activityTime in selectedStartDate!!..end
            } else true

            val matchesMyActions = !showMyActionsOnly || (currentUser != null && 
                activity.isAssignedTo(currentUser!!.staffId)
            )
            val matchesAssignedByMe = !showAssignedByMeOnly || (currentUser != null && 
                (activity.assignedById == currentUser?.staffId || activity.assignedByName.equals(currentUser?.name, ignoreCase = true))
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
        return activities.filter { activity ->
            val matchesStaff = selectedStaff == "All" || activity.assignedTo.any { id ->
                val staffName = staffList.find { it.id == id }?.name ?: id
                staffName.equals(selectedStaff, ignoreCase = true)
            }
            val matchesPriority = isPriorityMatch(activity.priority, selectedPriority)
            
            matchesStaff && matchesPriority
        }
    }
}
