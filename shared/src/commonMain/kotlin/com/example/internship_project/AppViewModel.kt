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

    // Filter States
    var searchQuery by mutableStateOf("")
    var selectedStatus by mutableStateOf("All")
    var selectedStaff by mutableStateOf("All")
    var selectedPriority by mutableStateOf("All")
    var selectedChannel by mutableStateOf("All")
    var selectedSubChannel by mutableStateOf("All")
    var selectedCategory by mutableStateOf("All")
    var selectedSubCategoryFilter by mutableStateOf("All")
    
    // New Date Filtering State
    var selectedStartDate by mutableStateOf<Long?>(null)
    var selectedEndDate by mutableStateOf<Long?>(null)
    
    var showMyActionsOnly by mutableStateOf(false)
    var selectedSortOrder by mutableStateOf("Lately Added")

    // UI Persistence States
    var expandedActionId by mutableStateOf<String?>(null)
    var lastEditedActionId by mutableStateOf<String?>(null)

    // SubTask States
    var showSubTaskDialog by mutableStateOf(false)
    var editingSubTask by mutableStateOf<SubTask?>(null)
    var parentActionId by mutableStateOf("")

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
                val fetchedSubTasks = apiService.getSubTasks()
                val fetchedAttachments = apiService.getAttachments()
                val fetchedStaff = apiService.getStaff()
                val fetchedStatus = apiService.getStatusList()
                val fetchedChannels = apiService.getChannelsFull()
                val fetchedSubChannels = apiService.getSubChannels()
                val fetchedCategories = apiService.getCategories()
                val fetchedSubCategories = apiService.getSubCategories()
                val fetchedPriorities = apiService.getPriorities()

                activities = fetchedActivities.map { activity ->
                    val matchingPriority = fetchedPriorities.find {
                        it.actionNumber.trim().equals(activity.actionNumber.trim(), ignoreCase = true)
                    }?.priority ?: activity.priority

                    val nestedAttachments = activity.attachments ?: emptyList()
                    val standaloneMatch = fetchedAttachments.filter { attachment ->
                        attachment.actionNumber.trim().equals(activity.actionNumber.trim(), ignoreCase = true)
                    }

                    val allAttachments = (nestedAttachments + standaloneMatch + sessionAttachments)
                        .filter { it.actionNumber.trim().equals(activity.actionNumber.trim(), ignoreCase = true) }
                        .distinctBy { it.attachmentId }
                        .filter { it.attachmentId.isNotBlank() }

                    activity.copy(
                        subTasks = fetchedSubTasks.filter { sub ->
                            sub.actionId.trim().equals(activity.actionNumber.trim(), ignoreCase = true)
                        },
                        attachments = allAttachments,
                        priority = matchingPriority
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
        currentScreen = Screen.Login
        fetchInitialData()
    }

    fun addOrUpdateActivity(activityData: Activity) {
        scope.launch {
            try {
                val activityWithAudit = activityData.copy(
                    lastUpdatedBy = currentUser?.staffId ?: "Unknown"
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
                    val newActivity = activityWithAudit.copy(actionNumber = nextId)
                    apiService.addActivity(newActivity)
                    nextId
                } else {
                    apiService.updateActivity(activityWithAudit)
                    activityWithAudit.actionNumber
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
        selectedSortOrder = "Lately Added"
    }

    fun toggleExpansion(actionNumber: String) {
        expandedActionId = if (expandedActionId == actionNumber) null else actionNumber
    }

    fun getFilteredActivities(): List<Activity> {
        val scopeFiltered = getScopeFilteredActivities()

        return scopeFiltered.filter { activity ->
            // Date Filter
            val dateMatches = if (selectedStartDate != null) {
                val activityTime = Utils.getTimestamp(activity.targetDate) ?: 0L
                if (selectedEndDate != null) {
                    // Range check: between start and end (inclusive of the day)
                    // We add one day to endDate to make it inclusive
                    activityTime in (selectedStartDate!!)..(selectedEndDate!! + 86400000L)
                } else {
                    // Single date check: same day
                    activityTime >= selectedStartDate!! && activityTime < (selectedStartDate!! + 86400000L)
                }
            } else true

            // Status Filter
            val statusMatches = when (selectedStatus) {
                "All" -> true
                "Overdue" -> activity.actionStatus.lowercase() != "finished" && Utils.isOverdue(activity.targetDate)
                "Due Today" -> activity.actionStatus.lowercase() != "finished" && Utils.isDueToday(activity.targetDate)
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
        return activities.filter { activity ->
            val matchesSearch = activity.description.contains(searchQuery, ignoreCase = true) || 
                              activity.actionNumber.contains(searchQuery, ignoreCase = true)
            
            val matchesStaff = showMyActionsOnly || selectedStaff == "All" || activity.assignedTo.any { it.equals(selectedStaff, ignoreCase = true) }
            val matchesChannel = showMyActionsOnly || selectedChannel == "All" || activity.channel.equals(selectedChannel, ignoreCase = true)
            val matchesSubChannel = showMyActionsOnly || selectedSubChannel == "All" || activity.subChannel.equals(selectedSubChannel, ignoreCase = true)
            val matchesCategory = showMyActionsOnly || selectedCategory == "All" || activity.category.equals(selectedCategory, ignoreCase = true)
            val matchesSubCategory = showMyActionsOnly || selectedSubCategoryFilter == "All" || activity.subCategory.equals(selectedSubCategoryFilter, ignoreCase = true)
            val matchesPriority = selectedPriority == "All" || activity.priority == selectedPriority
            
            val matchesMyActions = !showMyActionsOnly || (currentUser != null && (
                activity.assignedTo.any { it.equals(currentUser?.name, ignoreCase = true) } ||
                activity.subTasks.any { it.assignedTo.equals(currentUser?.name, ignoreCase = true) }
            ))
            
            matchesSearch && matchesStaff && matchesChannel && matchesSubChannel && matchesCategory && matchesSubCategory && matchesPriority && matchesMyActions
        }
    }

    fun addOrUpdateSubTask(subTask: SubTask) {
        scope.launch {
            try {
                if (editingSubTask == null) apiService.addSubTask(subTask) else apiService.updateSubTask(subTask)
                refresh()
                showSubTaskDialog = false
            } catch (e: Exception) { refresh() }
        }
    }

    fun deleteSubTask(subTaskId: String) {
        scope.launch {
            try {
                apiService.deleteSubTask(subTaskId)
                refresh()
            } catch (e: Exception) { refresh() }
        }
    }
}
