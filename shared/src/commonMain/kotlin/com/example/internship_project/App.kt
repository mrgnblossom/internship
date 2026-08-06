package com.example.internship_project

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

enum class Screen {
    Login,
    Dashboard,
    ActivityForm
}

private val MutedBlue = Color(0xFF5F7D95)
private val DarkBlueGray = Color(0xFF2C3E50)
private val SoftGray = Color(0xFFF5F7F9)
private val BorderGray = Color(0xFFE0E6E9)

// Helper to calculate completion rate based on subtasks
fun calculateCompletionRate(subTasks: List<SubTask>): String {
    if (subTasks.isEmpty()) return "0%"
    val totalPoints = subTasks.sumOf {
        when (it.status.lowercase()) {
            "finished" -> 1.0
            "in progress" -> 0.5
            else -> 0.0
        }
    }
    val average = (totalPoints / subTasks.size) * 100
    return "${average.toInt()}%"
}

// Helper to parse date strings
fun parseDate(date: String): Triple<Int, Int, Int>? {
    return try {
        if (date.contains("/")) {
            val parts = date.split("/")
            Triple(parts[0].toInt(), parts[1].toInt(), parts[2].toInt())
        } else if (date.contains("-")) {
            val parts = date.split("-")
            // yyyy-mm-dd
            Triple(parts[2].toInt(), parts[1].toInt(), parts[0].toInt())
        } else null
    } catch (e: Exception) { null }
}

// Helper to check if an activity is overdue
fun isOverdue(targetDate: String): Boolean {
    if (targetDate.isBlank()) return false
    val target = parseDate(targetDate)
    val current = parseDate(getPlatform().currentDate)
    if (target == null || current == null) return false
    if (target.third != current.third) return target.third < current.third
    if (target.second != current.second) return target.second < current.second
    return target.first < current.first
}

// Helper to check if an activity is due today
fun isDueToday(targetDate: String): Boolean {
    if (targetDate.isBlank()) return false
    val target = parseDate(targetDate)
    val current = parseDate(getPlatform().currentDate)
    return target != null && current != null && target == current
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    val lightColorScheme = lightColorScheme(
        primary = MutedBlue,
        onPrimary = Color.White,
        primaryContainer = Color(0xFFE3E8EE),
        onPrimaryContainer = DarkBlueGray,
        secondary = MutedBlue,
        background = SoftGray,
        surface = Color.White,
        surfaceVariant = Color(0xFFF8F9FA),
        onSurface = DarkBlueGray,
        outline = BorderGray
    )

    MaterialTheme(colorScheme = lightColorScheme) {
        val apiService = remember { ApiService() }
        val scope = rememberCoroutineScope()
        var activities by remember { mutableStateOf<List<Activity>>(emptyList()) }
        var staffList by remember { mutableStateOf<List<String>>(emptyList()) }
        var statusList by remember { mutableStateOf<List<String>>(emptyList()) }
        var channelList by remember { mutableStateOf<List<Channel>>(emptyList()) }
        var subChannelList by remember { mutableStateOf<List<SubChannel>>(emptyList()) }
        var userCredentials by remember { mutableStateOf<List<User>>(emptyList()) }
        var isLoading by remember { mutableStateOf(true) }
        var errorMessage by remember { mutableStateOf<String?>(null) }

        // Navigation & Auth State
        var currentScreen by remember { mutableStateOf(Screen.Login) }
        var currentUser by remember { mutableStateOf<User?>(null) }
        var editingActivity by remember { mutableStateOf<Activity?>(null) }

        // Filter States
        var searchQuery by remember { mutableStateOf("") }
        var selectedStatus by remember { mutableStateOf("All") }
        var selectedStaff by remember { mutableStateOf("All") }
        var selectedPriority by remember { mutableStateOf("All") }
        var selectedChannel by remember { mutableStateOf("All") }
        var selectedSubChannel by remember { mutableStateOf("All") }
        var showMyActionsOnly by remember { mutableStateOf(false) }
        var selectedSortOrder by remember { mutableStateOf("Lately Added") }
        
        // SubTask States
        var showSubTaskDialog by remember { mutableStateOf(false) }
        var editingSubTask by remember { mutableStateOf<SubTask?>(null) }
        var parentActionId by remember { mutableStateOf("") }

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
                    errorMessage = null
                } catch (e: Exception) {
                    errorMessage = e.message ?: "Failed to fetch data"
                } finally {
                    isLoading = false
                }
            }
        }

        // Initial fetch for login credentials
        LaunchedEffect(Unit) {
            try {
                userCredentials = apiService.getUsers()
            } catch (e: Exception) {
                println("Failed to fetch credentials: ${e.message}")
            }
        }

        LaunchedEffect(currentUser, currentScreen) {
            if (currentScreen != Screen.Login) {
                refresh()
            }
        }

        // 1. Scope Filter: Filter activities based on the current context (Channel, Staff, Priority, "My Actions", Search)
        // These filters update the ActivityDashboard as well.
        val scopeFilteredActivities = activities.filter { activity ->
            val matchesSearch = activity.description.contains(searchQuery, ignoreCase = true) || 
                              activity.actionNumber.contains(searchQuery, ignoreCase = true)
            
            val matchesStaff = showMyActionsOnly || selectedStaff == "All" || activity.assignedTo.any { it.equals(selectedStaff, ignoreCase = true) }
            val matchesChannel = showMyActionsOnly || selectedChannel == "All" || activity.channel.equals(selectedChannel, ignoreCase = true)
            val matchesSubChannel = showMyActionsOnly || selectedSubChannel == "All" || activity.subChannel.equals(selectedSubChannel, ignoreCase = true)
            val matchesPriority = selectedPriority == "All" || activity.priority == selectedPriority
            
            val matchesMyActions = !showMyActionsOnly || (currentUser != null && (
                activity.assignedTo.any { it.equals(currentUser?.name, ignoreCase = true) } ||
                activity.subTasks.any { it.assignedTo.equals(currentUser?.name, ignoreCase = true) }
            ))
            
            matchesSearch && matchesStaff && matchesChannel && matchesSubChannel && matchesPriority && matchesMyActions
        }

        // 2. Display Filter: Further filter by the specific Status selected (All, Overdue, etc.)
        val filteredActivities = scopeFilteredActivities.filter { activity ->
            when (selectedStatus) {
                "All" -> true
                "Overdue" -> activity.actionStatus.lowercase() != "finished" && isOverdue(activity.targetDate)
                "Due Today" -> activity.actionStatus.lowercase() != "finished" && isDueToday(activity.targetDate)
                "Urgent" -> activity.priority == "High"
                else -> activity.actionStatus.equals(selectedStatus, ignoreCase = true)
            }
        }.sortedWith { a1, a2 ->
            if (selectedSortOrder == "Lately Added") {
                a2.actionNumber.compareTo(a1.actionNumber)
            } else {
                a1.actionNumber.compareTo(a2.actionNumber)
            }
        }

        if (currentScreen == Screen.Login) {
            LoginScreen(
                users = userCredentials,
                onLoginSuccess = { user ->
                    currentUser = user
                    currentScreen = Screen.Dashboard
                },
                onProceedAsGuest = {
                    currentUser = null
                    currentScreen = Screen.Dashboard
                }
            )
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                topBar = {
                    TopAppBar(
                        title = { 
                            Column {
                                Text(
                                    if (currentScreen == Screen.Dashboard) "Bank Actions Dashboard" else if (editingActivity == null) "New Action Plan" else "Modify Action Profile", 
                                    fontWeight = FontWeight.ExtraBold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                if (currentUser != null) {
                                    Text("${currentUser?.name} • ${currentUser?.role}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                                } else {
                                    Text("Guest Session • Login for personal features", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                                }
                            }
                        },
                        navigationIcon = {
                            if (currentScreen == Screen.ActivityForm) {
                                IconButton(onClick = { currentScreen = Screen.Dashboard }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                                }
                            }
                        },
                        actions = {
                            IconButton(onClick = { 
                                currentUser = null
                                showMyActionsOnly = false
                                currentScreen = Screen.Login
                            }) {
                                Icon(if (currentUser != null) Icons.AutoMirrored.Filled.ExitToApp else Icons.Default.AccountCircle, contentDescription = "Auth Action")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface,
                            navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                            actionIconContentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.graphicsLayer(shadowElevation = 4f)
                    )
                }
            ) { padding ->
                Box(modifier = Modifier.padding(padding)) {
                    when (currentScreen) {
                        Screen.Dashboard -> {
                            Row(modifier = Modifier.fillMaxSize()) {
                                // Sidebar
                                ChannelSidebar(
                                    channels = channelList,
                                    selectedChannel = selectedChannel,
                                    onChannelSelect = { 
                                        selectedChannel = if (selectedChannel == it) "All" else it
                                        selectedSubChannel = "All" // Reset sub-channel when channel changes
                                    },
                                    subChannels = subChannelList,
                                    selectedSubChannel = selectedSubChannel,
                                    onSubChannelSelect = { selectedSubChannel = it },
                                    showMyActionsOnly = showMyActionsOnly,
                                    onMyActionsToggle = { 
                                        if (currentUser != null) {
                                            showMyActionsOnly = it
                                            // Fix: Reset department and staff filters when switching to personal actions
                                            if (it) {
                                                selectedChannel = "All"
                                                selectedSubChannel = "All"
                                                selectedStaff = "All"
                                                selectedPriority = "All"
                                            }
                                        }
                                    },
                                    selectedStatus = selectedStatus,
                                    onStatusSelect = { selectedStatus = it },
                                    onAddAction = {
                                        editingActivity = null
                                        currentScreen = Screen.ActivityForm
                                    },
                                    isGuest = currentUser == null
                                )

                                // Main Content
                                Column(modifier = Modifier.fillMaxSize()) {
                                    // Use scopeFilteredActivities so the dashboard remains clickable and shows context-wide stats
                                    ActivityDashboard(
                                        activities = scopeFilteredActivities, 
                                        statusList = statusList,
                                        onStatusSelect = { selectedStatus = it }
                                    )

                                    FilterBar(
                                        searchQuery = searchQuery,
                                        onSearchChange = { searchQuery = it },
                                        selectedStatus = selectedStatus,
                                        onStatusChange = { selectedStatus = it },
                                        selectedStaff = selectedStaff,
                                        onStaffChange = { selectedStaff = it },
                                        selectedSortOrder = selectedSortOrder,
                                        onSortOrderChange = { selectedSortOrder = it },
                                        statusOptions = listOf("All", "Overdue", "Due Today", "Urgent") + statusList.ifEmpty { listOf("assigned", "in progress", "finished") },
                                        staffOptions = listOf("All") + staffList,
                                        onReset = {
                                            searchQuery = ""
                                            selectedStatus = "All"
                                            selectedStaff = "All"
                                            selectedPriority = "All"
                                            selectedChannel = "All"
                                            selectedSubChannel = "All"
                                            showMyActionsOnly = false
                                            selectedSortOrder = "Lately Added"
                                        }
                                    )

                                    PriorityFilterBar(
                                        selectedPriority = selectedPriority,
                                        onPrioritySelect = { 
                                            // If we select a specific priority, we clear the "Urgent" status filter to avoid conflict
                                            if (it != "All" && selectedStatus == "Urgent") {
                                                selectedStatus = "All"
                                            }
                                            selectedPriority = it 
                                        }
                                    )

                                    if (filteredActivities.isEmpty()) {
                                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                            Text(
                                                text = if (activities.isEmpty()) "No actions found." else "No matches found for filters.",
                                                style = MaterialTheme.typography.bodyLarge)
                                        }
                                    } else {
                                        LazyColumn(
                                            modifier = Modifier.weight(1f),
                                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            items(filteredActivities) { activity ->
                                                ActivityItem(
                                                    activity = activity,
                                                    onEdit = {
                                                        editingActivity = it
                                                        currentScreen = Screen.ActivityForm
                                                    },
                                                    onDelete = {
                                                        scope.launch {
                                                            try {
                                                                apiService.deleteActivity(activity.actionNumber)
                                                                refresh()
                                                            } catch (e: Exception) {
                                                                refresh()
                                                            }
                                                        }
                                                    },
                                                    onAddSubTask = { id ->
                                                        parentActionId = id
                                                        editingSubTask = null
                                                        showSubTaskDialog = true
                                                    },
                                                    onEditSubTask = { subTask ->
                                                        editingSubTask = subTask
                                                        parentActionId = subTask.actionId
                                                        showSubTaskDialog = true
                                                    },
                                                    onDeleteSubTask = { id ->
                                                        scope.launch {
                                                            try {
                                                                // Find parent before deleting
                                                                val parentActivity = activities.find { act -> act.subTasks.any { it.subtaskId == id } }
                                                                apiService.deleteSubTask(id)
                                                                
                                                                // Recalculate parent completion rate
                                                                if (parentActivity != null) {
                                                                    val remainingSubTasks = apiService.getSubTasks().filter { 
                                                                        it.actionId.trim().equals(parentActivity.actionNumber.trim(), ignoreCase = true) 
                                                                    }
                                                                    val newRate = calculateCompletionRate(remainingSubTasks)
                                                                    apiService.updateActivity(parentActivity.copy(completionRate = newRate))
                                                                }
                                                                refresh()
                                                            } catch (e: Exception) {
                                                                refresh()
                                                            }
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Screen.ActivityForm -> {
                            ActivityFormScreen(
                                activity = editingActivity,
                                staffList = staffList,
                                statusList = statusList,
                                channelList = channelList,
                                subChannelList = subChannelList,
                                onBack = { currentScreen = Screen.Dashboard },
                                onConfirm = { activityData ->
                                    scope.launch {
                                        try {
                                            if (editingActivity == null) {
                                                val nextNum = activities
                                                    .mapNotNull { 
                                                        it.actionNumber.substringAfter("ACT-")
                                                            .substringBefore("-")
                                                            .toIntOrNull() 
                                                    }
                                                    .maxOrNull() ?: 1000
                                                val newActivity = activityData.copy(actionNumber = "ACT-${nextNum + 1}")
                                                apiService.addActivity(newActivity)
                                            } else {
                                                apiService.updateActivity(activityData)
                                                
                                                // Automatic logic: if main activity is marked finished, mark all subtasks as finished
                                                if (activityData.actionStatus.lowercase() == "finished") {
                                                    activityData.subTasks.forEach { subTask ->
                                                        if (subTask.status.lowercase() != "finished") {
                                                            apiService.updateSubTask(subTask.copy(status = "finished"))
                                                        }
                                                    }
                                                }
                                            }
                                            refresh()
                                            currentScreen = Screen.Dashboard
                                        } catch (e: Exception) {
                                            refresh()
                                        }
                                    }
                                }
                            )
                        }
                        Screen.Login -> {
                            // Handled at top level
                        }
                    }
                }
            }
        }

        if (showSubTaskDialog) {
            SubTaskDialog(
                subTask = editingSubTask,
                actionId = parentActionId,
                staffList = staffList,
                statusList = statusList,
                onDismiss = { showSubTaskDialog = false },
                onConfirm = { subTask ->
                    scope.launch {
                        try {
                            // Inherit channel from parent activity
                            val parentActivity = activities.find { it.actionNumber.trim().equals(subTask.actionId.trim(), ignoreCase = true) }
                            val subTaskWithChannel = if (parentActivity != null) subTask.copy(channel = parentActivity.channel) else subTask

                            if (editingSubTask == null) {
                                apiService.addSubTask(subTaskWithChannel)
                            } else {
                                apiService.updateSubTask(subTaskWithChannel)
                            }
                            
                            // Automatic logic: calculate completion rate based on subtasks
                            if (parentActivity != null) {
                                val latestSubTasks = apiService.getSubTasks().filter { 
                                    it.actionId.trim().equals(subTask.actionId.trim(), ignoreCase = true) 
                                }
                                
                                val newRate = calculateCompletionRate(latestSubTasks)
                                val allFinished = latestSubTasks.isNotEmpty() && latestSubTasks.all { it.status.lowercase() == "finished" }
                                
                                var updatedParent = parentActivity.copy(completionRate = newRate)
                                
                                // Automatically update status based on subtask progress
                                if (allFinished) {
                                    if (parentActivity.actionStatus.lowercase() != "finished") {
                                        updatedParent = updatedParent.copy(actionStatus = "finished")
                                    }
                                } else {
                                    // If some subtasks are not finished, the parent cannot be 'finished'
                                    if (parentActivity.actionStatus.lowercase() == "finished") {
                                        updatedParent = updatedParent.copy(actionStatus = "in progress")
                                    } else if (parentActivity.actionStatus.lowercase() == "assigned" && newRate != "0%") {
                                        // If we started working on subtasks, move from 'assigned' to 'in progress'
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
            )
        }
    }
}

@Composable
fun LoginScreen(users: List<User>, onLoginSuccess: (User) -> Unit, onProceedAsGuest: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize().background(Color.White), contentAlignment = Alignment.Center) {
        Card(
            modifier = Modifier.width(400.dp).padding(16.dp),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    Icons.Default.Lock, 
                    contentDescription = null, 
                    modifier = Modifier.size(64.dp),
                    tint = MutedBlue
                )
                
                Text(
                    "Internal Action Dashboard",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    color = DarkBlueGray
                )
                
                Text(
                    "Please sign in to continue",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; error = null },
                    label = { Text("Email Address") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Email, null, tint = MutedBlue) },
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; error = null },
                    label = { Text("Password") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    leadingIcon = { Icon(Icons.Default.Info, null, tint = MutedBlue) },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(if (passwordVisible) Icons.Default.Info else Icons.Default.Lock, null)
                        }
                    },
                    shape = RoundedCornerShape(8.dp)
                )

                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                }

                Button(
                    onClick = {
                        val user = users.find { it.email.equals(email.trim(), ignoreCase = true) && it.password == password }
                        if (user != null) {
                            onLoginSuccess(user)
                        } else {
                            error = "Invalid email or password"
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MutedBlue)
                ) {
                    Text("SIGN IN", fontWeight = FontWeight.Bold)
                }

                Text(
                    "Proceed without credentials",
                    modifier = Modifier.clickable { onProceedAsGuest() }.padding(8.dp),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MutedBlue,
                        textDecoration = TextDecoration.Underline
                    )
                )
            }
        }
    }
}

@Composable
fun ChannelSidebar(
    channels: List<Channel>,
    selectedChannel: String,
    onChannelSelect: (String) -> Unit,
    subChannels: List<SubChannel>,
    selectedSubChannel: String,
    onSubChannelSelect: (String) -> Unit,
    showMyActionsOnly: Boolean,
    onMyActionsToggle: (Boolean) -> Unit,
    selectedStatus: String,
    onStatusSelect: (String) -> Unit,
    onAddAction: () -> Unit,
    isGuest: Boolean = false
) {
    Surface(
        modifier = Modifier.width(260.dp).fillMaxHeight(),
        color = Color.White,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxHeight()
        ) {
            Text(
                text = "PERSONAL",
                style = MaterialTheme.typography.labelLarge,
                color = Color.Gray,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !isGuest) { onMyActionsToggle(!showMyActionsOnly) },
                color = if (showMyActionsOnly) MutedBlue else Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp).graphicsLayer(alpha = if (isGuest) 0.5f else 1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Person, 
                        null, 
                        tint = if (showMyActionsOnly) Color.White else MutedBlue,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "My Actions",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (showMyActionsOnly) Color.White else DarkBlueGray,
                        fontWeight = if (showMyActionsOnly) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
            if (isGuest) {
                Text(
                    "Login to see your actions", 
                    style = MaterialTheme.typography.labelSmall, 
                    color = Color.Gray,
                    modifier = Modifier.padding(start = 12.dp, top = 4.dp)
                )
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = "QUICK FILTERS",
                style = MaterialTheme.typography.labelLarge,
                color = Color.Gray,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            QuickFilterItem(
                label = "Overdue",
                icon = Icons.Default.Warning,
                isSelected = selectedStatus == "Overdue",
                color = Color(0xFFE74C3C),
                onClick = { onStatusSelect(if (selectedStatus == "Overdue") "All" else "Overdue") }
            )

            QuickFilterItem(
                label = "Due Today",
                icon = Icons.Default.DateRange,
                isSelected = selectedStatus == "Due Today",
                color = Color(0xFFF1C40F),
                onClick = { onStatusSelect(if (selectedStatus == "Due Today") "All" else "Due Today") }
            )

            QuickFilterItem(
                label = "Urgent",
                icon = Icons.Default.Star,
                isSelected = selectedStatus == "Urgent",
                color = Color(0xFFE67E22),
                onClick = { onStatusSelect(if (selectedStatus == "Urgent") "All" else "Urgent") }
            )

            Spacer(Modifier.height(24.dp))

            Text(
                text = "CHANNELS",
                style = MaterialTheme.typography.labelLarge,
                color = Color.Gray,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // All Channels option
                ChannelItem(
                    name = "All",
                    isSelected = selectedChannel == "All" && !showMyActionsOnly,
                    onClick = { 
                        onChannelSelect("All")
                        onMyActionsToggle(false)
                    }
                )

                channels.forEach { channel ->
                    val isSelected = selectedChannel == channel.name && !showMyActionsOnly
                    
                    Column {
                        ChannelItem(
                            name = channel.name,
                            isSelected = isSelected,
                            onClick = { 
                                onChannelSelect(channel.name)
                                onMyActionsToggle(false)
                            }
                        )
                        
                        // Show Sub-Channels if this channel is selected
                        AnimatedVisibility(visible = isSelected) {
                            Column(modifier = Modifier.padding(start = 16.dp, top = 4.dp, bottom = 8.dp)) {
                                val relevantSubChannels = subChannels.filter { it.channelId == channel.id }
                                
                                SubChannelFilterItem(
                                    name = "All Sub-Channels",
                                    isSelected = selectedSubChannel == "All",
                                    onClick = { onSubChannelSelect("All") }
                                )
                                
                                relevantSubChannels.forEach { sub ->
                                    SubChannelFilterItem(
                                        name = sub.name,
                                        isSelected = selectedSubChannel == sub.name,
                                        onClick = { onSubChannelSelect(sub.name) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = onAddAction,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MutedBlue),
                contentPadding = PaddingValues(vertical = 14.dp),
                shape = RoundedCornerShape(10.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("New Action", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun ChannelItem(name: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        color = if (isSelected) MutedBlue else Color.Transparent,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = name,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = if (isSelected) Color.White else DarkBlueGray,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
fun SubChannelFilterItem(name: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        color = if (isSelected) MutedBlue.copy(alpha = 0.1f) else Color.Transparent,
        shape = RoundedCornerShape(6.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) MutedBlue else Color.LightGray)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.labelMedium,
                color = if (isSelected) MutedBlue else Color.Gray,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Composable
fun QuickFilterItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        color = if (isSelected) color.copy(alpha = 0.1f) else Color.Transparent,
        shape = RoundedCornerShape(8.dp),
        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, color) else null
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon, 
                null, 
                tint = if (isSelected) color else MutedBlue,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isSelected) color else DarkBlueGray,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
fun CircularHaloProgress(
    progress: Float,
    label: String,
    value: String,
    color: Color,
    onSelect: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center, 
        modifier = modifier
            .size(160.dp)
            .then(if (onSelect != null) Modifier.clip(CircleShape).clickable { onSelect() } else Modifier)
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
            val strokeWidth = 10.dp.toPx()
            // Background track
            drawArc(
                color = Color.LightGray.copy(alpha = 0.2f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            // Progress arc
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = DarkBlueGray
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
    }
}

@Composable
fun ActivityDashboard(
    activities: List<Activity>, 
    statusList: List<String>,
    onStatusSelect: (String) -> Unit
) {
    val total = activities.size
    
    Surface(
        color = Color.White,
        modifier = Modifier.fillMaxWidth().graphicsLayer(shadowElevation = 2f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val displayStatuses = statusList.ifEmpty { listOf("assigned", "in progress", "finished") }
            
            displayStatuses.forEach { status ->
                val statusActivities = activities.filter { it.actionStatus.equals(status, ignoreCase = true) }
                val count = statusActivities.size
                val progress = if (total > 0) count.toFloat() / total.toFloat() else 0f
                
                CircularHaloProgress(
                    progress = progress,
                    label = status.uppercase(),
                    value = count.toString(),
                    color = getStatusColor(status),
                    onSelect = { onStatusSelect(status) }
                )
            }
            
            val overdueCount = activities.count { it.actionStatus.lowercase() != "finished" && isOverdue(it.targetDate) }
            val highPriorityCount = activities.count { it.priority == "High" && it.actionStatus.lowercase() != "finished" }

            if (overdueCount > 0) {
                CircularHaloProgress(
                    progress = overdueCount.toFloat() / total.coerceAtLeast(1).toFloat(),
                    label = "OVERDUE",
                    value = overdueCount.toString(),
                    color = Color(0xFFE74C3C),
                    onSelect = { onStatusSelect("Overdue") }
                )
            }

            if (highPriorityCount > 0) {
                CircularHaloProgress(
                    progress = highPriorityCount.toFloat() / total.coerceAtLeast(1).toFloat(),
                    label = "URGENT",
                    value = highPriorityCount.toString(),
                    color = Color(0xFFE67E22),
                    onSelect = { onStatusSelect("Urgent") }
                )
            }

            VerticalDivider(modifier = Modifier.height(80.dp).padding(horizontal = 8.dp), color = BorderGray)

            CircularHaloProgress(
                progress = 1f,
                label = "TOTAL",
                value = total.toString(),
                color = DarkBlueGray,
                onSelect = { onStatusSelect("All") }
            )
        }
    }
}

@Composable
fun FilterBar(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedStatus: String,
    onStatusChange: (String) -> Unit,
    selectedStaff: String,
    onStaffChange: (String) -> Unit,
    selectedSortOrder: String,
    onSortOrderChange: (String) -> Unit,
    statusOptions: List<String>,
    staffOptions: List<String>,
    onReset: () -> Unit
) {
    Surface(
        color = Color.White,
        modifier = Modifier.fillMaxWidth().graphicsLayer(shadowElevation = 1f)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.weight(1.5f),
                placeholder = { Text("Search actions...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, null, modifier = Modifier.size(18.dp), tint = MutedBlue) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = SoftGray,
                    focusedContainerColor = Color.White,
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = MutedBlue
                )
            )

            FilterDropdown(
                label = "Status / Filter",
                selected = selectedStatus,
                options = statusOptions,
                onSelect = onStatusChange,
                modifier = Modifier.weight(1f)
            )

            FilterDropdown(
                label = "Lead",
                selected = selectedStaff,
                options = staffOptions,
                onSelect = onStaffChange,
                modifier = Modifier.weight(1f)
            )

            FilterDropdown(
                label = "Sort By ID",
                selected = selectedSortOrder,
                options = listOf("Lately Added", "Firstly Added"),
                onSelect = onSortOrderChange,
                modifier = Modifier.weight(1f)
            )

            IconButton(onClick = onReset, modifier = Modifier.size(40.dp)) {
                Icon(Icons.Default.Refresh, "Reset", tint = MutedBlue, modifier = Modifier.size(22.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PriorityFilterBar(
    selectedPriority: String,
    onPrioritySelect: (String) -> Unit
) {
    Surface(
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Warning, null, tint = MutedBlue, modifier = Modifier.size(18.dp))
            Text(
                text = "Priority Scope:",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = DarkBlueGray
            )
            
            val priorities = listOf("All", "High", "Medium", "Low")
            priorities.forEach { priority ->
                val isSelected = selectedPriority == priority
                val chipColor = when(priority) {
                    "High" -> Color(0xFFE67E22)
                    "Medium" -> MutedBlue
                    "Low" -> Color(0xFF95A5A6)
                    else -> DarkBlueGray
                }
                
                FilterChip(
                    selected = isSelected,
                    onClick = { onPrioritySelect(priority) },
                    label = { Text(priority, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                    leadingIcon = if (isSelected) {
                        { Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp)) }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = chipColor,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White,
                        labelColor = chipColor
                    ),
                    border = if (!isSelected) FilterChipDefaults.filterChipBorder(enabled = true, selected = false, borderColor = chipColor.copy(alpha = 0.5f)) else null,
                    shape = RoundedCornerShape(8.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterDropdown(
    label: String,
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label, fontSize = 10.sp, color = MutedBlue) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(),
            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = SoftGray,
                unfocusedBorderColor = Color.Transparent,
                focusedBorderColor = MutedBlue
            )
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Color.White)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, fontSize = 13.sp) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun ActivityItem(
    activity: Activity,
    onEdit: (Activity) -> Unit,
    onDelete: (Activity) -> Unit,
    onAddSubTask: (String) -> Unit,
    onEditSubTask: (SubTask) -> Unit,
    onDeleteSubTask: (String) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    val rotationState by animateFloatAsState(targetValue = if (isExpanded) 180f else 0f)
    val statusColor = getStatusColor(activity.actionStatus)

    val isOverdueAction = remember(activity.targetDate, activity.actionStatus) {
        activity.actionStatus.lowercase() != "finished" && isOverdue(activity.targetDate)
    }

    val isDueTodayAction = remember(activity.targetDate, activity.actionStatus) {
        activity.actionStatus.lowercase() != "finished" && isDueToday(activity.targetDate)
    }
    
    val priorityColor = when(activity.priority) {
        "High" -> Color(0xFFE67E22)
        "Low" -> Color(0xFF95A5A6)
        else -> MutedBlue
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (activity.priority == "High" && activity.actionStatus.lowercase() != "finished") Modifier.background(Color(0xFFE67E22).copy(alpha = 0.05f), RoundedCornerShape(12.dp)) else Modifier)
            .clickable { isExpanded = !isExpanded },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Max)) {
            Box(modifier = Modifier.fillMaxHeight().width(6.dp).background(statusColor))

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = activity.actionNumber,
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedBlue,
                                fontWeight = FontWeight.Bold
                            )
                            
                            if (activity.priority == "High") {
                                Surface(
                                    color = Color(0xFFE67E22),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        "URGENT",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }

                            if (isOverdueAction) {
                                Surface(
                                    color = Color(0xFFE74C3C).copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = "OVERDUE",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFE74C3C),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else if (isDueTodayAction) {
                                Surface(
                                    color = Color(0xFFF1C40F).copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = "DUE TODAY",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFD4AC0D),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Text(
                            text = activity.description,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = DarkBlueGray,
                            lineHeight = 22.sp,
                            maxLines = if (isExpanded) Int.MAX_VALUE else 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (activity.subTasks.isNotEmpty()) {
                            Surface(
                                color = SoftGray,
                                shape = CircleShape,
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Text(
                                    text = activity.subTasks.size.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    fontWeight = FontWeight.Bold,
                                    color = MutedBlue
                                )
                            }
                        }
                        IconButton(onClick = { onEdit(activity) }, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Default.Edit, "Edit", tint = MutedBlue, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { onDelete(activity) }, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Default.Delete, "Delete", tint = Color(0xFFE74C3C), modifier = Modifier.size(18.dp))
                        }
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            modifier = Modifier.rotate(rotationState).size(24.dp),
                            tint = Color.Gray
                        )
                    }
                }

                AnimatedVisibility(visible = isExpanded) {
                    Column(modifier = Modifier.padding(top = 10.dp)) {
                        val rateInt = activity.completionRate.replace("%", "").toIntOrNull() ?: 0
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LinearProgressIndicator(
                                progress = { (rateInt / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier.weight(1f).height(6.dp).clip(CircleShape),
                                color = if (rateInt >= 100) Color(0xFF27AE60) else MutedBlue,
                                trackColor = SoftGray
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(text = activity.completionRate, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = DarkBlueGray)
                        }

                        Spacer(Modifier.height(8.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            InfoLabel(Icons.Default.Star, "Status: ${activity.actionStatus.uppercase()}", statusColor)
                            InfoLabel(Icons.Default.Warning, "Priority: ${activity.priority}", priorityColor)
                            InfoLabel(Icons.Default.Person, "Assigned to: ${activity.assignedTo.joinToString(", ")}")
                            InfoLabel(Icons.Default.Info, "Channel: ${activity.channel} (${activity.subChannel})")
                            InfoLabel(Icons.AutoMirrored.Filled.List, "Category: ${activity.category} > ${activity.subCategory}")
                            InfoLabel(
                                Icons.Default.DateRange, 
                                "Target Date: ${activity.targetDate}", 
                                if (isOverdueAction) Color(0xFFE74C3C) else if (isDueTodayAction) Color(0xFFD4AC0D) else Color.Gray
                            )
                        }

                        HorizontalDivider(Modifier.padding(vertical = 16.dp), color = BorderGray)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SUB-TASKS",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.Gray,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(onClick = { onAddSubTask(activity.actionNumber) }, colors = ButtonDefaults.textButtonColors(contentColor = MutedBlue)) {
                                Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                                Text("Add", fontSize = 12.sp)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        activity.subTasks.forEach { subTask ->
                            SubTaskItem(
                                subTask = subTask,
                                onEdit = { onEditSubTask(subTask) },
                                onDelete = { onDeleteSubTask(subTask.subtaskId) }
                            )
                            Spacer(Modifier.height(8.dp))
                        }

                        if (activity.actionResponse.isNotEmpty()) {
                            HorizontalDivider(Modifier.padding(vertical = 16.dp), color = BorderGray)
                            Text(text = "ACTION RESPONSE", style = MaterialTheme.typography.labelLarge, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Text(text = activity.actionResponse, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp), color = Color(0xFF34495E))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SubTaskItem(
    subTask: SubTask,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showExplanation by remember { mutableStateOf(false) }
    val statusColor = getStatusColor(subTask.status)
    
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { showExplanation = !showExplanation },
        colors = CardDefaults.cardColors(containerColor = SoftGray),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(statusColor))
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = subTask.taskName,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = DarkBlueGray
                    )
                    Text(
                        text = "Lead: ${subTask.assignedTo}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                }
                
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Edit, null, tint = MutedBlue, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Delete, null, tint = Color(0xFFE74C3C), modifier = Modifier.size(16.dp))
                    }
                }
            }
            if (showExplanation) {
                Text(
                    text = subTask.explanation,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(top = 8.dp, start = 22.dp),
                    lineHeight = 16.sp,
                    color = Color(0xFF34495E)
                )
                Text(
                    text = "STATUS: ${subTask.status.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(top = 4.dp, start = 22.dp),
                    color = statusColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

fun getStatusColor(status: String): Color {
    return when (status.lowercase()) {
        "finished" -> Color(0xFF27AE60)
        "in progress" -> Color(0xFF2980B9)
        "assigned" -> Color(0xFFF39C12)
        else -> Color(0xFFBDC3C7)
    }
}

@Composable
fun InfoLabel(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, color: Color = Color.Gray) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 1.dp)) {
        Icon(icon, null, modifier = Modifier.size(14.dp), tint = MutedBlue.copy(alpha = 0.8f))
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = if (color == Color.Gray) Color(0xFF34495E) else color, fontWeight = if (color != Color.Gray) FontWeight.Bold else FontWeight.Normal)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityFormScreen(
    activity: Activity?,
    staffList: List<String>,
    statusList: List<String>,
    channelList: List<Channel>,
    subChannelList: List<SubChannel>,
    onBack: () -> Unit,
    onConfirm: (Activity) -> Unit
) {
    var descState by remember { mutableStateOf(activity?.description ?: "") }
    var assignedToState by remember { mutableStateOf(activity?.assignedTo ?: emptyList()) }
    var channelState by remember { mutableStateOf(activity?.channel ?: "") }
    var subChannelState by remember { mutableStateOf(activity?.subChannel ?: "") }
    var categoryState by remember { mutableStateOf(activity?.category ?: "") }
    var subCategoryState by remember { mutableStateOf(activity?.subCategory ?: "") }
    var subCategory2State by remember { mutableStateOf(activity?.subCategory2 ?: "") }
    var completionRateState by remember { mutableStateOf(activity?.completionRate ?: "0%") }
    var statusState by remember { mutableStateOf(activity?.actionStatus ?: statusList.firstOrNull().orEmpty()) }
    var actionResponseState by remember { mutableStateOf(activity?.actionResponse ?: "") }
    var priorityState by remember { mutableStateOf(activity?.priority ?: "Medium") }

    // Date State parsing logic to handle both dd/mm/yyyy and yyyy-mm-dd
    val (day, month, year) = remember(activity) {
        val dateString = activity?.targetDate ?: ""
        when {
            dateString.contains("/") -> {
                val parts = dateString.split("/")
                Triple(parts.getOrNull(0) ?: "", parts.getOrNull(1) ?: "", parts.getOrNull(2) ?: "")
            }
            dateString.contains("-") -> {
                val parts = dateString.split("-")
                // yyyy-mm-dd format
                Triple(parts.getOrNull(2) ?: "", parts.getOrNull(1) ?: "", parts.getOrNull(0) ?: "")
            }
            else -> Triple("", "", "")
        }
    }
    
    var selectedDay by remember { mutableStateOf(day.padStart(2, '0').takeIf { it != "00" } ?: "") }
    var selectedMonth by remember { mutableStateOf(month.padStart(2, '0').takeIf { it != "00" } ?: "") }
    var selectedYear by remember { mutableStateOf(year) }

    var staffExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }
    var channelExpanded by remember { mutableStateOf(false) }
    var subChannelExpanded by remember { mutableStateOf(false) }
    var priorityExpanded by remember { mutableStateOf(false) }

    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("Action Information", "Action Details")

    val dropdownColors = OutlinedTextFieldDefaults.colors(
        unfocusedContainerColor = SoftGray,
        focusedContainerColor = Color.White,
        unfocusedBorderColor = Color.Transparent,
        focusedBorderColor = MutedBlue
    )

    // Filtered sub-channels based on selected channel
    val filteredSubChannels = remember(channelState, subChannelList) {
        val currentChannelObj = channelList.find { it.name == channelState }
        if (currentChannelObj != null) {
            subChannelList.filter { it.channelId == currentChannelObj.id }
        } else {
            emptyList()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .background(Color.White, RoundedCornerShape(12.dp))
            .graphicsLayer(shadowElevation = 2f)
            .padding(16.dp)
    ) {
        // TOP HEADER: Action ID / Title
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = if (activity != null) "Action ID: ${activity.actionNumber}" else "New Action Profile",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkBlueGray
                )
                if (activity == null) {
                    Text(
                        text = "ID will be auto-generated upon saving",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                }
            }
            
            if (activity != null) {
                Surface(
                    color = getStatusColor(statusState).copy(alpha = 0.1f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = statusState.uppercase(),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = getStatusColor(statusState),
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
        
        HorizontalDivider(color = BorderGray, modifier = Modifier.padding(bottom = 16.dp))

        TabRow(
            selectedTabIndex = selectedTabIndex, 
            modifier = Modifier.padding(bottom = 24.dp),
            containerColor = Color.White,
            contentColor = MutedBlue,
            divider = { HorizontalDivider(color = BorderGray) }
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = { Text(title, fontWeight = FontWeight.Bold) }
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            if (selectedTabIndex == 0) {
                Text("Information Overview", style = MaterialTheme.typography.titleLarge, color = DarkBlueGray, fontWeight = FontWeight.ExtraBold)
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Priority Selector
                    ExposedDropdownMenuBox(
                        expanded = priorityExpanded,
                        onExpandedChange = { priorityExpanded = it },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = priorityState, onValueChange = {}, readOnly = true,
                            label = { Text("Priority Level") },
                            leadingIcon = { Icon(Icons.Default.Warning, null, tint = if (priorityState == "High") Color(0xFFE67E22) else MutedBlue) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = priorityExpanded) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = dropdownColors
                        )
                        ExposedDropdownMenu(expanded = priorityExpanded, onDismissRequest = { priorityExpanded = false }, modifier = Modifier.background(Color.White)) {
                            listOf("High", "Medium", "Low").forEach { p ->
                                DropdownMenuItem(
                                    text = { Text(p, color = if (p == "High") Color(0xFFE67E22) else Color.Unspecified) },
                                    onClick = { priorityState = p; priorityExpanded = false }
                                )
                            }
                        }
                    }

                    // Date Dropdowns Placeholder / Spacer to balance UI
                    Spacer(modifier = Modifier.weight(1f))
                }

                // Date Dropdowns
                Column {
                    Text("Target Date (Required)", style = MaterialTheme.typography.labelMedium, color = MutedBlue, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Day Dropdown
                        Box(modifier = Modifier.weight(1f)) {
                            var dayExpanded by remember { mutableStateOf(false) }
                            val mVal = selectedMonth.toIntOrNull() ?: 1
                            val yVal = selectedYear.toIntOrNull() ?: 2024
                            val maxDays = when(mVal) {
                                2 -> if ((yVal % 4 == 0 && yVal % 100 != 0) || (yVal % 400 == 0)) 29 else 28
                                4, 6, 9, 11 -> 30
                                else -> 31
                            }
                            OutlinedTextField(
                                value = selectedDay,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Day") },
                                trailingIcon = { IconButton(onClick = { dayExpanded = true }) { Icon(Icons.Default.ArrowDropDown, null) } },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                colors = dropdownColors
                            )
                            DropdownMenu(expanded = dayExpanded, onDismissRequest = { dayExpanded = false }, modifier = Modifier.background(Color.White)) {
                                (1..maxDays).forEach { d ->
                                    val dString = d.toString().padStart(2, '0')
                                    DropdownMenuItem(text = { Text(dString) }, onClick = { selectedDay = dString; dayExpanded = false })
                                }
                            }
                        }

                        // Month Dropdown
                        Box(modifier = Modifier.weight(1f)) {
                            var monthExpanded by remember { mutableStateOf(false) }
                            OutlinedTextField(
                                value = selectedMonth,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Month") },
                                trailingIcon = { IconButton(onClick = { monthExpanded = true }) { Icon(Icons.Default.ArrowDropDown, null) } },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                colors = dropdownColors
                            )
                            DropdownMenu(expanded = monthExpanded, onDismissRequest = { monthExpanded = false }, modifier = Modifier.background(Color.White)) {
                                (1..12).forEach { m ->
                                    val mString = m.toString().padStart(2, '0')
                                    DropdownMenuItem(text = { Text(mString) }, onClick = { selectedMonth = mString; monthExpanded = false })
                                }
                            }
                        }

                        // Year Dropdown
                        Box(modifier = Modifier.weight(1.2f)) {
                            var yearExpanded by remember { mutableStateOf(false) }
                            OutlinedTextField(
                                value = selectedYear,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Year") },
                                trailingIcon = { IconButton(onClick = { yearExpanded = true }) { Icon(Icons.Default.ArrowDropDown, null) } },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                colors = dropdownColors
                            )
                            DropdownMenu(expanded = yearExpanded, onDismissRequest = { yearExpanded = false }, modifier = Modifier.background(Color.White)) {
                                (1995..2050).forEach { y ->
                                    DropdownMenuItem(text = { Text(y.toString()) }, onClick = { selectedYear = y.toString(); yearExpanded = false })
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = descState,
                    onValueChange = { descState = it },
                    label = { Text("Task Description (Required)") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Info, null, tint = MutedBlue) },
                    minLines = 5,
                    shape = RoundedCornerShape(8.dp),
                    colors = dropdownColors
                )
            } else {
                Text("Core Details", style = MaterialTheme.typography.titleLarge, color = DarkBlueGray, fontWeight = FontWeight.ExtraBold)
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    ExposedDropdownMenuBox(
                        expanded = staffExpanded, 
                        onExpandedChange = { staffExpanded = it },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = assignedToState.joinToString(", "), onValueChange = {}, readOnly = true,
                            label = { Text("Leads Responsible (Required)") },
                            leadingIcon = { Icon(Icons.Default.Person, null, tint = MutedBlue) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = staffExpanded) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = dropdownColors
                        )
                        ExposedDropdownMenu(expanded = staffExpanded, onDismissRequest = { staffExpanded = false }, modifier = Modifier.background(Color.White)) {
                            staffList.forEach { staff ->
                                val isSelected = assignedToState.contains(staff)
                                DropdownMenuItem(
                                    text = { 
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Checkbox(checked = isSelected, onCheckedChange = null, colors = CheckboxDefaults.colors(checkedColor = MutedBlue))
                                            Spacer(Modifier.width(8.dp))
                                            Text(staff) 
                                        }
                                    }, 
                                    onClick = { 
                                        assignedToState = if (isSelected) {
                                            assignedToState - staff
                                        } else {
                                            assignedToState + staff
                                        }
                                    }
                                )
                            }
                        }
                    }

                    ExposedDropdownMenuBox(
                        expanded = statusExpanded, 
                        onExpandedChange = { statusExpanded = it },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = statusState, onValueChange = {}, readOnly = true,
                            label = { Text("Action Status") },
                            leadingIcon = { Icon(Icons.Default.Star, null, tint = MutedBlue) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = dropdownColors
                        )
                        ExposedDropdownMenu(expanded = statusExpanded, onDismissRequest = { statusExpanded = false }, modifier = Modifier.background(Color.White)) {
                            val displayStatuses = statusList.ifEmpty { listOf("assigned", "in progress", "finished") }
                            displayStatuses.forEach { status ->
                                DropdownMenuItem(
                                    text = { Text(status) }, 
                                    onClick = { 
                                        statusState = status
                                        statusExpanded = false
                                        if (status.equals("finished", ignoreCase = true)) {
                                            completionRateState = "100%"
                                        } else if (status.equals("assigned", ignoreCase = true)) {
                                            if (completionRateState == "100%") completionRateState = "0%"
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                Text("Channel & Categorization", style = MaterialTheme.typography.titleLarge, color = DarkBlueGray, fontWeight = FontWeight.ExtraBold)
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    ExposedDropdownMenuBox(
                        expanded = channelExpanded, 
                        onExpandedChange = { channelExpanded = it },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = channelState, onValueChange = {}, readOnly = true,
                            label = { Text("Channel (Required)") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = channelExpanded) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = dropdownColors
                        )
                        ExposedDropdownMenu(expanded = channelExpanded, onDismissRequest = { channelExpanded = false }, modifier = Modifier.background(Color.White)) {
                            channelList.forEach { channel ->
                                DropdownMenuItem(
                                    text = { Text(channel.name) }, 
                                    onClick = { 
                                        channelState = channel.name
                                        subChannelState = "" // Reset sub-channel when channel changes
                                        channelExpanded = false 
                                    }
                                )
                            }
                        }
                    }

                    // Dependent Sub-Channel Dropdown
                    ExposedDropdownMenuBox(
                        expanded = subChannelExpanded, 
                        onExpandedChange = { subChannelExpanded = it },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = subChannelState, 
                            onValueChange = {}, 
                            readOnly = true,
                            label = { Text("Sub-Channel") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subChannelExpanded) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = dropdownColors,
                            placeholder = { if (channelState.isBlank()) Text("Select channel first") }
                        )
                        ExposedDropdownMenu(
                            expanded = subChannelExpanded, 
                            onDismissRequest = { subChannelExpanded = false }, 
                            modifier = Modifier.background(Color.White)
                        ) {
                            if (filteredSubChannels.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text(if (channelState.isBlank()) "Select channel first" else "No sub-channels available", color = Color.Gray, fontSize = 12.sp) },
                                    onClick = { subChannelExpanded = false }
                                )
                            } else {
                                filteredSubChannels.forEach { sub ->
                                    DropdownMenuItem(
                                        text = { Text(sub.name) }, 
                                        onClick = { 
                                            subChannelState = sub.name
                                            subChannelExpanded = false 
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(value = categoryState, onValueChange = { categoryState = it }, label = { Text("Category") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), colors = dropdownColors)
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(value = subCategoryState, onValueChange = { subCategoryState = it }, label = { Text("Sub-Category") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp), colors = dropdownColors)
                    OutlinedTextField(value = subCategory2State, onValueChange = { subCategory2State = it }, label = { Text("Sub-Category 2") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp), colors = dropdownColors)
                }

                Text("Progress & Feedback", style = MaterialTheme.typography.titleLarge, color = DarkBlueGray, fontWeight = FontWeight.ExtraBold)
                
                OutlinedTextField(value = completionRateState, onValueChange = { completionRateState = it }, label = { Text("Progress (%)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), colors = dropdownColors)

                OutlinedTextField(
                    value = actionResponseState,
                    onValueChange = { actionResponseState = it },
                    label = { Text("Action Response Detail") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4,
                    shape = RoundedCornerShape(8.dp),
                    colors = dropdownColors
                )
            }
            
            Spacer(Modifier.height(24.dp))
        }

        Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onBack, colors = ButtonDefaults.textButtonColors(contentColor = Color.Gray)) { Text("Cancel") }
            Spacer(Modifier.width(16.dp))
            Button(
                enabled = assignedToState.isNotEmpty() && 
                          descState.isNotBlank() && 
                          channelState.isNotBlank() && 
                          selectedDay.isNotEmpty() && 
                          selectedMonth.isNotEmpty() && 
                          selectedYear.isNotEmpty(),
                onClick = {
                    onConfirm(
                        Activity(
                            actionNumber = activity?.actionNumber ?: "",
                            assignedTo = assignedToState,
                            description = descState,
                            channel = channelState,
                            subChannel = subChannelState,
                            category = categoryState,
                            subCategory = subCategoryState,
                            subCategory2 = subCategory2State,
                            completionRate = if (completionRateState.endsWith("%")) completionRateState else "$completionRateState%",
                            actionStatus = statusState,
                            targetDate = "$selectedDay/$selectedMonth/$selectedYear",
                            actionResponse = actionResponseState,
                            priority = priorityState,
                            subTasks = activity?.subTasks ?: emptyList()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = MutedBlue),
                shape = RoundedCornerShape(8.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                Text("Save Action Profile", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubTaskDialog(
    subTask: SubTask?,
    actionId: String,
    staffList: List<String>,
    statusList: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (SubTask) -> Unit
) {
    var taskName by remember { mutableStateOf(subTask?.taskName ?: "") }
    var assignedTo by remember { mutableStateOf(subTask?.assignedTo ?: "") }
    var explanation by remember { mutableStateOf(subTask?.explanation ?: "") }
    var status by remember { mutableStateOf(subTask?.status ?: statusList.firstOrNull().orEmpty()) }

    var staffExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }

    val dropdownColors = OutlinedTextFieldDefaults.colors(
        unfocusedContainerColor = SoftGray,
        focusedContainerColor = Color.White,
        unfocusedBorderColor = Color.Transparent,
        focusedBorderColor = MutedBlue
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.widthIn(max = 500.dp).padding(16.dp),
        title = { Text(if (subTask == null) "Create New Sub-Task" else "Edit Sub-Task", fontWeight = FontWeight.Bold, color = DarkBlueGray) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Parent Action: $actionId", style = MaterialTheme.typography.labelMedium, color = MutedBlue, fontWeight = FontWeight.Bold)
                
                Surface(
                    color = MutedBlue.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, null, tint = MutedBlue, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "Saving will automatically recalculate the completion rate of the main action.",
                            style = MaterialTheme.typography.labelSmall,
                            color = DarkBlueGray
                        )
                    }
                }

                OutlinedTextField(
                    value = taskName,
                    onValueChange = { taskName = it },
                    label = { Text("Sub-Task Name (Required)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = dropdownColors
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ExposedDropdownMenuBox(expanded = staffExpanded, onExpandedChange = { staffExpanded = it }, modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = assignedTo, onValueChange = {}, readOnly = true,
                            label = { Text("Assign To (Required)") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = staffExpanded) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = dropdownColors
                        )
                        ExposedDropdownMenu(expanded = staffExpanded, onDismissRequest = { staffExpanded = false }, modifier = Modifier.background(Color.White)) {
                            staffList.forEach { staff ->
                                DropdownMenuItem(text = { Text(staff) }, onClick = { assignedTo = staff; staffExpanded = false })
                            }
                        }
                    }

                    ExposedDropdownMenuBox(expanded = statusExpanded, onExpandedChange = { statusExpanded = it }, modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = status, onValueChange = {}, readOnly = true,
                            label = { Text("Status") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = dropdownColors
                        )
                        ExposedDropdownMenu(expanded = statusExpanded, onDismissRequest = { statusExpanded = false }, modifier = Modifier.background(Color.White)) {
                            val displayStatuses = statusList.ifEmpty { listOf("assigned", "in progress", "finished") }
                            displayStatuses.forEach { s ->
                                DropdownMenuItem(text = { Text(s) }, onClick = { status = s; statusExpanded = false })
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = explanation,
                    onValueChange = { explanation = it },
                    label = { Text("Explanation / Instructions") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4,
                    shape = RoundedCornerShape(8.dp),
                    colors = dropdownColors
                )
            }
        },
        confirmButton = {
            Button(
                enabled = assignedTo.isNotBlank() && taskName.isNotBlank(),
                onClick = {
                    onConfirm(
                        SubTask(
                            subtaskId = subTask?.subtaskId ?: "SUB-${actionId.substringAfter("ACT-")}-${(10..99).random()}",
                            actionId = actionId,
                            assignedTo = assignedTo,
                            taskName = taskName,
                            explanation = explanation,
                            status = status
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = MutedBlue),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(if (subTask == null) "Create Sub-Task" else "Save Changes")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss, colors = ButtonDefaults.textButtonColors(contentColor = Color.Gray)) { Text("Cancel") } },
        containerColor = Color.White,
        shape = RoundedCornerShape(12.dp)
    )
}
