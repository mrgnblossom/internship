package com.example.internship_project

import androidx.compose.runtime.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class AppViewModel(
    private val repository: AppRepository,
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
    
    // Global name cache to resolve IDs to names from all available data sources
    var globalStaffNameMap by mutableStateOf<Map<String, String>>(emptyMap())
        private set
    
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
                val data = repository.getInitialData()
                
                staffList = data.staff
                staffRoleList = data.staffRoles
                roleList = data.roles
                priorityDefinitions = data.priorityDefinitions
                
                // Pre-populate global name map from initial staff data
                val initialNameMap = mutableMapOf<String, String>()
                data.staff.forEach { 
                    if (it.fullName.isNotBlank()) {
                        initialNameMap[it.id.trim()] = it.fullName
                        initialNameMap[Utils.normalizeId(it.id)] = it.fullName
                        initialNameMap[Utils.getNumericId(it.id)] = it.fullName
                    }
                }
                globalStaffNameMap = initialNameMap
                
                // Build user credentials from staff and their roles
                userCredentials = data.staff.map { staff ->
                    val roleId = data.staffRoles.find { it.staffId == staff.id }?.roleId ?: 0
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

    private fun resolveStaffId(idOrName: String): String {
        val trimmed = idOrName.trim()
        if (trimmed.isEmpty()) return ""
        
        // Handle "Me" for logged-in users
        if (trimmed.equals("Me", ignoreCase = true) && currentUser != null) {
            return currentUser?.staffId ?: ""
        }
        
        val norm = Utils.normalizeId(trimmed)
        val num = Utils.getNumericId(trimmed)
        
        // Try to find by ID first
        val byId = staffList.find { 
            val sid = it.id.trim()
            sid.equals(trimmed, ignoreCase = true) || 
            Utils.normalizeId(sid) == norm || 
            (num.isNotEmpty() && Utils.getNumericId(sid) == num)
        }
        if (byId != null) return byId.id
        
        // Try to find by Name
        val byName = staffList.find { 
            it.fullName.trim().equals(trimmed, ignoreCase = true) || 
            it.name.trim().equals(trimmed, ignoreCase = true) ||
            Utils.normalizeId(it.fullName) == norm
        }
        return byName?.id ?: trimmed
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
        scope.launch { refreshInternal() }
    }

    private suspend fun refreshInternal() {
        isLoading = true
        try {
            val result = repository.refresh(currentUser, sessionAttachments)

            activities = result.activities
            staffList = result.staff
            statusList = result.status
            channelList = result.channels
            subChannelList = result.subChannels
            categoryList = result.categories
            subCategoryList = result.subCategories
            subCategory2List = result.subCategories2
            roleList = result.roles
            staffRoleList = result.staffRoles
            priorityDefinitions = result.priorityDefinitions
            globalStaffNameMap = result.nameMap

            errorMessage = null
        } catch (e: Exception) {
            errorMessage = e.message ?: "Failed to fetch data"
        } finally {
            isLoading = false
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
                val result = repository.addOrUpdateActivity(
                    activityData = activityData,
                    currentUser = currentUser,
                    editingActivity = editingActivity,
                    activities = activities
                )
                
                val currentActivity = result.activity
                val actionId = result.actionId
                val historyRecord = result.historyRecord

                activities = if (editingActivity == null) {
                    activities + currentActivity
                } else {
                    activities.map { if (it.actionNumber == actionId) currentActivity else it }
                }
                
                val currentHistory = historyCache[actionId] ?: emptyList()
                historyCache = historyCache + (actionId to (listOf(historyRecord) + currentHistory).distinctBy { it.id }.sortedWith(compareByDescending<ActionHistory> { Utils.getTimestamp(it.updatedAt) ?: 0L }.thenByDescending { it.id }))

                expandedActionId = actionId
                lastEditedActionId = actionId
                editingActivity = null
                
                // Refresh to ensure everything is synced with backend
                refreshInternal()
                fetchActivityHistoryInternal(actionId)
                
                if (selectedDetailId != null) {
                    selectedDetailId = actionId
                    currentScreen = Screen.ActivityDetails
                } else {
                    currentScreen = Screen.Dashboard
                }
            } catch (e: Exception) {
                println("Error saving activity: ${e.message}")
                editingActivity = null
                errorMessage = "Failed to save changes: ${e.message}"
                refresh()
            }
        }
    }

    fun updateStaffProgress(actionNumber: String, staffId: String, progress: Int, response: String = "") {
        scope.launch {
            try {
                val result = repository.updateStaffProgress(
                    actionNumber = actionNumber,
                    staffId = staffId,
                    progress = progress,
                    response = response,
                    currentUser = currentUser,
                    activities = activities,
                    statusList = statusList,
                    staffList = staffList
                )
                
                val updatedActivity = result.activity
                val historyRecord = result.historyRecord

                activities = activities.map { if (it.actionNumber == actionNumber) updatedActivity else it }

                val currentHistory = historyCache[actionNumber] ?: emptyList()
                historyCache = historyCache + (actionNumber to (listOf(historyRecord) + currentHistory)
                    .distinctBy { it.id }
                    .sortedWith(compareByDescending<ActionHistory> { Utils.getTimestamp(it.updatedAt) ?: 0L }.thenByDescending { it.id }))

                refreshInternal()
                fetchActivityHistoryInternal(actionNumber)
            } catch (e: Exception) {
                println("Error updating progress: ${e.message}")
                refreshInternal()
            }
        }
    }

    fun deleteActivity(actionNumber: String) {
        scope.launch {
            try {
                repository.deleteActivity(actionNumber)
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
                    
                    val result = repository.addAttachment(
                        attachment = attachment,
                        currentUser = currentUser,
                        activities = activities
                    )
                    
                    val updatedActivity = result.activity
                    val historyRecord = result.historyRecord

                    activities = activities.map { activity ->
                        if (activity.actionNumber.trim().equals(actionNumber.trim(), ignoreCase = true)) {
                            updatedActivity
                        } else activity
                    }
                    
                    val currentHistory = historyCache[actionNumber] ?: emptyList()
                    historyCache = historyCache + (actionNumber to (listOf(historyRecord) + currentHistory)
                        .distinctBy { it.id }
                        .sortedWith(compareByDescending<ActionHistory> { Utils.getTimestamp(it.updatedAt) ?: 0L }.thenByDescending { it.id }))

                    refreshInternal()
                    fetchActivityHistoryInternal(actionNumber)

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
                repository.deleteAttachment(attachmentId)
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
            fetchActivityHistory(actionNumber)
        }
    }
    
    fun viewHistory(actionNumber: String) {
        selectedHistoryActionId = actionNumber
        currentScreen = Screen.ActionHistory
        fetchActivityHistory(actionNumber)
    }

    fun viewGlobalHistory() {
        selectedHistoryActionId = null
        currentScreen = Screen.ActionHistory
        scope.launch {
            try {
                val history = repository.fetchActionHistory(null)
                historyCache = historyCache + ("GLOBAL" to history.sortedWith(compareByDescending<ActionHistory> { Utils.getTimestamp(it.updatedAt) ?: 0L }.thenByDescending { it.id }))
            } catch (_: Exception) {}
        }
    }

    fun fetchActivityHistory(actionNumber: String) {
        scope.launch { fetchActivityHistoryInternal(actionNumber) }
    }

    private suspend fun fetchActivityHistoryInternal(actionNumber: String) {
        try {
            val history = repository.fetchActionHistory(actionNumber)
            val targetId = actionNumber.replace("ACT-", "").trim()
            val currentLocalHistory = historyCache[actionNumber] ?: emptyList()
            val combined = (history + currentLocalHistory).distinctBy { it.id }
            val finalFiltered = combined.filter { record ->
                val recordActionId = record.actionId.trim()
                recordActionId.equals(targetId, ignoreCase = true) || 
                recordActionId.equals(actionNumber.trim(), ignoreCase = true) ||
                recordActionId.replace("ACT-", "").equals(targetId, ignoreCase = true)
            }
            
            historyCache = historyCache + (actionNumber to finalFiltered.sortedWith(compareByDescending<ActionHistory> { Utils.getTimestamp(it.updatedAt) ?: 0L }.thenByDescending { it.id }))
        } catch (e: Exception) {
            println("Failed to fetch history for $actionNumber: ${e.message}")
        }
    }

    fun getFilteredActivities(excludeStatus: Boolean = false): List<Activity> {
        val rawQueryFromDashboard = searchQuery.trim()
        val normalizedDashboardQuery = Utils.normalizeId(rawQueryFromDashboard)
        
        return activities.filter { activity ->
            val normalizedId = Utils.normalizeId(activity.actionNumber)
            val isDashboardIdMatch = normalizedDashboardQuery.isNotEmpty() && normalizedId.contains(normalizedDashboardQuery)
            
            val staffNames = activity.getAssignedToNames(staffList)
            val matchesStaffSearch = staffNames.any { it.contains(rawQueryFromDashboard, ignoreCase = true) }
            val matchesAssignedBySearch = activity.assignedByName.contains(rawQueryFromDashboard, ignoreCase = true) ||
                                          staffList.find { it.id == activity.assignedById }?.fullName?.contains(rawQueryFromDashboard, ignoreCase = true) == true

            val matchesDashboardSearch = rawQueryFromDashboard.isEmpty() || 
                              activity.description.contains(rawQueryFromDashboard, ignoreCase = true) || 
                              isDashboardIdMatch || matchesStaffSearch || matchesAssignedBySearch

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

            val matchesStaff = selectedStaffList.isEmpty() || activity.assignedTo.any { staffId ->
                selectedStaffList.any { selected -> 
                    staffId.equals(resolveStaffId(selected), ignoreCase = true) ||
                    staffList.find { it.id == staffId }?.fullName.equals(selected, ignoreCase = true)
                }
            }
            
            val matchesAssignedBy = selectedAssignedByList.isEmpty() || selectedAssignedByList.any { selected ->
                val selectedId = resolveStaffId(selected)
                activity.assignedById.equals(selectedId, ignoreCase = true) ||
                activity.assignedByName.equals(selected, ignoreCase = true) ||
                staffList.find { it.id == activity.assignedById }?.fullName.equals(selected, ignoreCase = true)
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

            val currentUserId = currentUser?.staffId?.let { resolveStaffId(it) } ?: ""
            val matchesMyActions = !showMyActionsOnly || (currentUserId.isNotEmpty() && 
                activity.assignedTo.any { it.equals(currentUserId, ignoreCase = true) }
            )
            val matchesAssignedByMe = !showAssignedByMeOnly || (currentUserId.isNotEmpty() && 
                activity.assignedById.equals(currentUserId, ignoreCase = true)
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
