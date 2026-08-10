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
                val fetchedStaff = apiService.getStaff()
                val fetchedStatus = apiService.getStatusList()
                val fetchedChannels = apiService.getChannelsFull()
                val fetchedSubChannels = apiService.getSubChannels()
                val fetchedCategories = apiService.getCategories()
                val fetchedSubCategories = apiService.getSubCategories()
                val fetchedPriorities = apiService.getPriorities()

                activities = fetchedActivities.map { activity ->
                    val matchingPriority = fetchedPriorities.find { it.actionNumber == activity.actionNumber }?.priority ?: activity.priority
                    activity.copy(
                        subTasks = fetchedSubTasks.filter { sub ->
                            sub.actionId.trim().equals(activity.actionNumber.trim(), ignoreCase = true)
                        },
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
        fetchInitialData() // Reload users on logout to ensure fresh data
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

                    if (activityWithAudit.actionStatus.lowercase() == "finished") {
                        activityWithAudit.subTasks.forEach { subTask ->
                            if (subTask.status.lowercase() != "finished") {
                                apiService.updateSubTask(subTask.copy(status = "finished"))
                            }
                        }
                    }
                    activityWithAudit.actionNumber
                }
                
                // Keep this row expanded and tracked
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

    fun addOrUpdateSubTask(subTask: SubTask) {
        scope.launch {
            try {
                val parentActivity = activities.find { it.actionNumber.trim().equals(subTask.actionId.trim(), ignoreCase = true) }
                val subTaskWithChannel = if (parentActivity != null) subTask.copy(channel = parentActivity.channel) else subTask

                if (editingSubTask == null) {
                    apiService.addSubTask(subTaskWithChannel)
                } else {
                    apiService.updateSubTask(subTaskWithChannel)
                }

                if (parentActivity != null) {
                    val latestSubTasks = apiService.getSubTasks().filter {
                        it.actionId.trim().equals(subTask.actionId.trim(), ignoreCase = true)
                    }

                    val newRate = Utils.calculateCompletionRate(latestSubTasks)
                    val allFinished = latestSubTasks.isNotEmpty() && latestSubTasks.all { it.status.lowercase() == "finished" }

                    var updatedParent = parentActivity.copy(
                        completionRate = newRate,
                        lastUpdatedBy = currentUser?.staffId ?: "Unknown"
                    )

                    if (allFinished) {
                        if (parentActivity.actionStatus.lowercase() != "finished") {
                            updatedParent = updatedParent.copy(actionStatus = "finished")
                        }
                    } else {
                        if (parentActivity.actionStatus.lowercase() == "finished") {
                            updatedParent = updatedParent.copy(actionStatus = "in progress")
                        } else if (parentActivity.actionStatus.lowercase() == "assigned" && newRate != "0%") {
                            updatedParent = updatedParent.copy(actionStatus = "in progress")
                        }
                    }
                    apiService.updateActivity(updatedParent)
                }

                refresh()
                showSubTaskDialog = false
            } catch (e: Exception) {
                refresh()
            }
        }
    }

    fun deleteSubTask(subTaskId: String) {
        scope.launch {
            try {
                val parentActivity = activities.find { act -> act.subTasks.any { it.subtaskId == subTaskId } }
                apiService.deleteSubTask(subTaskId)

                if (parentActivity != null) {
                    val remainingSubTasks = apiService.getSubTasks().filter {
                        it.actionId.trim().equals(parentActivity.actionNumber.trim(), ignoreCase = true)
                    }
                    val newRate = Utils.calculateCompletionRate(remainingSubTasks)
                    apiService.updateActivity(parentActivity.copy(
                        completionRate = newRate,
                        lastUpdatedBy = currentUser?.staffId ?: "Unknown"
                    ))
                }
                refresh()
            } catch (e: Exception) {
                refresh()
            }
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
        showMyActionsOnly = false
        selectedSortOrder = "Lately Added"
    }

    fun toggleExpansion(actionNumber: String) {
        expandedActionId = if (expandedActionId == actionNumber) null else actionNumber
    }

    fun getFilteredActivities(): List<Activity> {
        val scopeFiltered = getScopeFilteredActivities()

        return scopeFiltered.filter { activity ->
            when (selectedStatus) {
                "All" -> true
                "Overdue" -> activity.actionStatus.lowercase() != "finished" && Utils.isOverdue(activity.targetDate)
                "Due Today" -> activity.actionStatus.lowercase() != "finished" && Utils.isDueToday(activity.targetDate)
                "Urgent" -> activity.priority == "High"
                else -> activity.actionStatus.equals(selectedStatus, ignoreCase = true)
            }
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
}
