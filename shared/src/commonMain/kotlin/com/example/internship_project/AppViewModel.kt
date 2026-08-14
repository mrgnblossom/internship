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
    var staffList by mutableStateOf<List<String>>(emptyList())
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

    // Filter States
    var searchQuery by mutableStateOf("")
    var selectedStatus by mutableStateOf("All")
    var selectedStaff by mutableStateOf("All")
    var selectedPriority by mutableStateOf("All")
    var selectedChannel by mutableStateOf("All")
    var selectedSubChannel by mutableStateOf("All")
    var selectedCategory by mutableStateOf("All")
    var selectedSubCategoryFilter by mutableStateOf("All")
    
    // UI Preference States
    var showDashboardPercentages by mutableStateOf(false)
    
    // New Date Filtering State
    var selectedStartDate by mutableStateOf<Long?>(null)
    var selectedEndDate by mutableStateOf<Long?>(null)
    
    var showMyActionsOnly by mutableStateOf(false)
    var showAssignedByMeOnly by mutableStateOf(false)
    var selectedSortOrder by mutableStateOf("Lately Added")

    // UI Persistence States
    var expandedActionId by mutableStateOf<String?>(null)
    var lastEditedActionId by mutableStateOf<String?>(null)

    init {
        fetchInitialData()
    }

    private fun fetchInitialData() {
        scope.launch {
            isLoading = true
            try {
                userCredentials = apiService.getUsers()
            } catch (e: Exception) {
                println("Failed to fetch credentials: ${e.message}")
                errorMessage = "Failed to connect to authentication server."
            } finally {
                isLoading = false
            }
        }
    }

    fun refresh() {
        scope.launch {
            isLoading = true
            try {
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

                activities = fetchedActivities.map { activity ->
                    val matchingPriority = fetchedPriorities.find {
                        it.actionNumber.trim().equals(activity.actionNumber.trim(), ignoreCase = true)
                    }?.priority ?: activity.priority

                    val matchingAssignedBy = fetchedAssignedBy.find {
                        it.actionNumber.trim().equals(activity.actionNumber.trim(), ignoreCase = true)
                    }

                    val nestedAttachments = activity.attachments ?: emptyList()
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
        fetchInitialData()
    }

    fun addOrUpdateActivity(activityData: Activity) {
        scope.launch {
            try {
                var finalActivity = activityData.copy(
                    lastUpdatedBy = currentUser?.staffId ?: "Unknown"
                )

                // Sync staff progress map with assigned staff list
                val currentProgress = (editingActivity?.staffProgress ?: emptyMap()).toMutableMap()
                val keysToRemove = currentProgress.keys.filter { it !in finalActivity.assignedTo }
                keysToRemove.forEach { currentProgress.remove(it) }
                finalActivity.assignedTo.forEach { staff ->
                    if (staff !in currentProgress) {
                        currentProgress[staff] = 0 // Initialize new staff with 0% contribution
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
            } catch (e: Exception) {
                refresh()
            }
        }
    }

    fun updateStaffProgress(actionNumber: String, staffName: String, progress: Int) {
        scope.launch {
            try {
                val activity = activities.find { it.actionNumber == actionNumber } ?: return@launch
                val updatedProgressMap = activity.staffProgress.toMutableMap()
                updatedProgressMap[staffName] = progress.coerceIn(0, 100)
                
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
            } catch (e: Exception) {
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
            } catch (e: Exception) {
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
            } catch (e: Exception) {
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
                    
                    // Try to render a preview (supports Images, PDF, HEIC on macOS)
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
        searchQuery = ""
        selectedStatus = "All"
        selectedStaff = "All"
        selectedPriority = "All"
        selectedChannel = "All"
        selectedSubChannel = "All"
        selectedCategory = "All"
        selectedSubCategoryFilter = "All"
        selectedStartDate = null
        selectedEndDate = null
        showMyActionsOnly = false
        showAssignedByMeOnly = false
        selectedSortOrder = "Lately Added"
    }

    fun toggleExpansion(actionNumber: String) {
        expandedActionId = if (expandedActionId == actionNumber) null else actionNumber
    }

    fun getFilteredActivities(): List<Activity> {
        val rawQuery = searchQuery.trim()
        val normalizedQuery = Utils.normalizeId(rawQuery)
        val scopeFiltered = getScopeFilteredActivities()

        return scopeFiltered.filter { activity ->
            // Case-Insensitive \u0026 Symbol-Insensitive ID match logic
            // If user provides a query that matches the Action ID (normalized),
            // we display it regardless of current Status or Date filters.
            val normalizedId = Utils.normalizeId(activity.actionNumber)
            val isIdMatch = normalizedQuery.isNotEmpty() && normalizedId.contains(normalizedQuery)
            
            if (isIdMatch) return@filter true

            // Date Filter
            val dateMatches = if (selectedStartDate != null) {
                val activityTime = Utils.getTimestamp(activity.targetDate) ?: 0L
                val end = selectedEndDate ?: selectedStartDate!!
                activityTime in selectedStartDate!!..end
            } else true

            // Status Filter
            val statusMatches = when (selectedStatus) {
                "All" -> true
                "Overdue" -> !listOf("finished", "cancelled").contains(activity.actionStatus.lowercase()) && Utils.isOverdue(activity.targetDate)
                "Due Today" -> !listOf("finished", "cancelled").contains(activity.actionStatus.lowercase()) && Utils.isDueToday(activity.targetDate)
                "Urgent" -> activity.priority == "High"
                else -> activity.actionStatus.equals(selectedStatus, ignoreCase = true)
            }

            dateMatches && statusMatches
        }.sortedWith { a1, a2 ->
            val n1 = a1.actionNumber.substringAfter("ACT-").substringBefore("-").toIntOrNull() ?: 0
            val n2 = a2.actionNumber.substringAfter("ACT-").substringBefore("-").toIntOrNull() ?: 0
            if (selectedSortOrder == "Lately Added") {
                n2.compareTo(n1)
            } else {
                n1.compareTo(n2)
            }
        }
    }

    fun getScopeFilteredActivities(): List<Activity> {
        val rawQuery = searchQuery.trim()
        val normalizedQuery = Utils.normalizeId(rawQuery)
        
        return activities.filter { activity ->
            // Case-Insensitive \u0026 Symbol-Insensitive ID match logic
            val normalizedId = Utils.normalizeId(activity.actionNumber)
            val isIdMatch = normalizedQuery.isNotEmpty() && normalizedId.contains(normalizedQuery)
            
            if (isIdMatch) {
                // If it's an ID match, we show it, but still respect the 'My Actions Only' toggle if active.
                val allowedByMyActions = !showMyActionsOnly || (currentUser != null && activity.assignedTo.any { it.equals(currentUser?.name, ignoreCase = true) })
                val allowedByAssignedByMe = !showAssignedByMeOnly || (currentUser != null && (activity.assignedById == currentUser?.staffId || activity.assignedByName.equals(currentUser?.name, ignoreCase = true)))
                
                if (allowedByMyActions && allowedByAssignedByMe) return@filter true
            }

            val matchesSearch = rawQuery.isEmpty() || 
                              activity.description.contains(rawQuery, ignoreCase = true) || 
                              normalizedId.contains(normalizedQuery)
            
            val matchesStaff = showMyActionsOnly || selectedStaff == "All" || activity.assignedTo.any { it.equals(selectedStaff, ignoreCase = true) }
            val matchesChannel = showMyActionsOnly || selectedChannel == "All" || activity.channel.equals(selectedChannel, ignoreCase = true)
            val matchesSubChannel = showMyActionsOnly || selectedSubChannel == "All" || activity.subChannel.equals(selectedSubChannel, ignoreCase = true)
            val matchesCategory = showMyActionsOnly || selectedCategory == "All" || activity.category.equals(selectedCategory, ignoreCase = true)
            val matchesSubCategory = showMyActionsOnly || selectedSubCategoryFilter == "All" || activity.subCategory.equals(selectedSubCategoryFilter, ignoreCase = true)
            val matchesPriority = selectedPriority == "All" || activity.priority == selectedPriority
            
            val matchesMyActions = !showMyActionsOnly || (currentUser != null && 
                activity.assignedTo.any { it.equals(currentUser?.name, ignoreCase = true) }
            )

            val matchesAssignedByMe = !showAssignedByMeOnly || (currentUser != null && 
                (activity.assignedById == currentUser?.staffId || activity.assignedByName.equals(currentUser?.name, ignoreCase = true))
            )
            
            matchesSearch && matchesStaff && matchesChannel && matchesSubChannel && matchesCategory && matchesSubCategory && matchesPriority && matchesMyActions && matchesAssignedByMe
        }
    }
}
