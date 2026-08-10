package com.example.internship_project

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import internship_project.shared.generated.resources.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    val lightColorScheme = lightColorScheme(
        primary = Color(0xFF5F7D95),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFE3E8EE),
        onPrimaryContainer = Color(0xFF2C3E50),
        secondary = Color(0xFF5F7D95),
        background = Color(0xFFF5F7F9),
        surface = Color.White,
        surfaceVariant = Color(0xFFF8F9FA),
        onSurface = Color(0xFF2C3E50),
        outline = Color(0xFFE0E6E9)
    )

    MaterialTheme(colorScheme = lightColorScheme) {
        val apiService = remember { ApiService() }
        val scope = rememberCoroutineScope()
        val viewModel = remember { AppViewModel(apiService, scope) }
        val listState = rememberLazyListState()
        val snackbarHostState = remember { SnackbarHostState() }
        
        val exportInitiatedMsg = stringResource(Res.string.export_initiated)

        if (viewModel.currentScreen == Screen.Login) {
            LoginScreen(
                users = viewModel.userCredentials,
                onLoginSuccess = { user: User -> viewModel.login(user) },
                onProceedAsGuest = {
                    viewModel.currentUser = null
                    viewModel.currentScreen = Screen.Dashboard
                    viewModel.refresh()
                }
            )
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        title = { 
                            Column {
                                Text(
                                    if (viewModel.currentScreen == Screen.Dashboard) stringResource(Res.string.app_name) 
                                    else if (viewModel.editingActivity == null) stringResource(Res.string.new_action_plan) 
                                    else stringResource(Res.string.modify_action_profile), 
                                    fontWeight = FontWeight.ExtraBold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                viewModel.currentUser?.let { user ->
                                    Text(stringResource(Res.string.user_info_format, user.name, user.role), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                                } ?: run {
                                    Text(stringResource(Res.string.guest_session_subtitle), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                                }
                            }
                        },
                        navigationIcon = {
                            if (viewModel.currentScreen == Screen.ActivityForm) {
                                IconButton(onClick = { viewModel.currentScreen = Screen.Dashboard }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.back))
                                }
                            }
                        },
                        actions = {
                            if (viewModel.currentScreen == Screen.Dashboard) {
                                // Export Button
                                IconButton(onClick = {
                                    val filtered = viewModel.getFilteredActivities()
                                    val csvContent = Utils.convertToCSV(filtered, viewModel.userCredentials)
                                    // This will now open a Save Dialog on Desktop
                                    getPlatform().saveFile("exported_actions.csv", csvContent)
                                    scope.launch {
                                        snackbarHostState.showSnackbar(exportInitiatedMsg)
                                    }
                                }) {
                                    Icon(Icons.Default.Share, contentDescription = stringResource(Res.string.export_description))
                                }
                                IconButton(onClick = { viewModel.refresh() }) {
                                    Icon(Icons.Default.Refresh, contentDescription = stringResource(Res.string.refresh))
                                }
                            }
                            IconButton(onClick = { viewModel.logout() }) {
                                Icon(if (viewModel.currentUser != null) Icons.AutoMirrored.Filled.ExitToApp else Icons.Default.AccountCircle, contentDescription = stringResource(Res.string.auth_action))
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
                    when (viewModel.currentScreen) {
                        Screen.Dashboard -> {
                            val filteredActivities = viewModel.getFilteredActivities()
                            
                            // Scroll to top when sorting changes
                            LaunchedEffect(viewModel.selectedSortOrder) {
                                if (filteredActivities.isNotEmpty()) {
                                    listState.animateScrollToItem(0)
                                }
                            }

                            // Scroll to last edited action
                            LaunchedEffect(viewModel.lastEditedActionId, filteredActivities) {
                                viewModel.lastEditedActionId?.let { id ->
                                    val index = filteredActivities.indexOfFirst { it.actionNumber == id }
                                    if (index >= 0) {
                                        listState.animateScrollToItem(index)
                                    }
                                    viewModel.lastEditedActionId = null
                                }
                            }

                            Row(modifier = Modifier.fillMaxSize()) {
                                ChannelSidebar(
                                    channels = viewModel.channelList,
                                    selectedChannel = viewModel.selectedChannel,
                                    onChannelSelect = { channel: String ->
                                        viewModel.selectedChannel = channel
                                        viewModel.selectedSubChannel = "All"
                                        viewModel.selectedCategory = "All"
                                        viewModel.selectedSubCategoryFilter = "All"
                                    },
                                    subChannels = viewModel.subChannelList,
                                    selectedSubChannel = viewModel.selectedSubChannel,
                                    onSubChannelSelect = { sub: String -> viewModel.selectedSubChannel = sub },
                                    categories = viewModel.categoryList,
                                    selectedCategory = viewModel.selectedCategory,
                                    onCategorySelect = { cat: String -> 
                                        viewModel.selectedCategory = cat 
                                        viewModel.selectedSubCategoryFilter = "All"
                                    },
                                    subCategories = viewModel.subCategoryList,
                                    selectedSubCategory = viewModel.selectedSubCategoryFilter,
                                    onSubCategorySelect = { subCat: String -> viewModel.selectedSubCategoryFilter = subCat },
                                    showMyActionsOnly = viewModel.showMyActionsOnly,
                                    onMyActionsToggle = { toggle: Boolean ->
                                        if (viewModel.currentUser != null) {
                                            viewModel.showMyActionsOnly = toggle
                                            if (toggle) {
                                                viewModel.selectedChannel = "All"
                                                viewModel.selectedSubChannel = "All"
                                                viewModel.selectedCategory = "All"
                                                viewModel.selectedSubCategoryFilter = "All"
                                                viewModel.selectedStaff = "All"
                                                viewModel.selectedPriority = "All"
                                            }
                                        }
                                    },
                                    selectedStatus = viewModel.selectedStatus,
                                    onStatusSelect = { status: String -> viewModel.selectedStatus = status },
                                    onAddAction = {
                                        viewModel.editingActivity = null
                                        viewModel.currentScreen = Screen.ActivityForm
                                    },
                                    isGuest = viewModel.currentUser == null
                                )

                                Column(modifier = Modifier.fillMaxSize()) {
                                    ActivityDashboard(
                                        activities = viewModel.getScopeFilteredActivities(), 
                                        statusList = viewModel.statusList,
                                        onStatusSelect = { status: String -> viewModel.selectedStatus = status }
                                    )

                                    FilterBar(
                                        searchQuery = viewModel.searchQuery,
                                        onSearchChange = { query: String -> viewModel.searchQuery = query },
                                        selectedStatus = viewModel.selectedStatus,
                                        onStatusChange = { status: String -> viewModel.selectedStatus = status },
                                        selectedStaff = viewModel.selectedStaff,
                                        onStaffChange = { staff: String -> viewModel.selectedStaff = staff },
                                        selectedSortOrder = viewModel.selectedSortOrder,
                                        onSortOrderChange = { order: String -> viewModel.selectedSortOrder = order },
                                        statusOptions = listOf(stringResource(Res.string.filter_all), stringResource(Res.string.filter_overdue), stringResource(Res.string.filter_due_today), stringResource(Res.string.filter_urgent)) + viewModel.statusList.ifEmpty { listOf(stringResource(Res.string.status_assigned), stringResource(Res.string.status_in_progress), stringResource(Res.string.status_finished)) },
                                        staffOptions = listOf(stringResource(Res.string.filter_all)) + viewModel.staffList,
                                        onReset = { viewModel.resetFilters() }
                                    )

                                    PriorityFilterBar(
                                        selectedPriority = viewModel.selectedPriority,
                                        onPrioritySelect = { priority: String ->
                                            if (priority != "All" && viewModel.selectedStatus == "Urgent") {
                                                viewModel.selectedStatus = "All"
                                            }
                                            viewModel.selectedPriority = priority 
                                        }
                                    )

                                    if (filteredActivities.isEmpty()) {
                                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                            Text(
                                                text = if (viewModel.activities.isEmpty()) stringResource(Res.string.no_actions_found) else stringResource(Res.string.no_matches_found),
                                                style = MaterialTheme.typography.bodyLarge)
                                        }
                                    } else {
                                        LazyColumn(
                                            state = listState,
                                            modifier = Modifier.weight(1f),
                                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            itemsIndexed(
                                                items = filteredActivities,
                                                key = { _, activity -> activity.actionNumber }
                                            ) { _, activity ->
                                                ActivityItem(
                                                    activity = activity,
                                                    users = viewModel.userCredentials,
                                                    isExpanded = viewModel.expandedActionId == activity.actionNumber,
                                                    onToggleExpansion = { viewModel.toggleExpansion(activity.actionNumber) },
                                                    onEdit = { act: Activity ->
                                                        viewModel.editingActivity = act
                                                        viewModel.currentScreen = Screen.ActivityForm
                                                    },
                                                    onDelete = { act: Activity -> viewModel.deleteActivity(act.actionNumber) },
                                                    onAddSubTask = { id: String ->
                                                        viewModel.parentActionId = id
                                                        viewModel.editingSubTask = null
                                                        viewModel.showSubTaskDialog = true
                                                    },
                                                    onEditSubTask = { sub: SubTask ->
                                                        viewModel.editingSubTask = sub
                                                        viewModel.parentActionId = sub.actionId
                                                        viewModel.showSubTaskDialog = true
                                                    },
                                                    onDeleteSubTask = { id: String -> viewModel.deleteSubTask(id) },
                                                    onAddAttachment = { id: String ->
                                                        viewModel.pickAndAddAttachment(id)
                                                    },
                                                    onDeleteAttachment = { id: String -> viewModel.deleteAttachment(id) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Screen.ActivityForm -> {
                            ActivityFormScreen(
                                activity = viewModel.editingActivity,
                                staffList = viewModel.staffList,
                                statusList = viewModel.statusList,
                                channelList = viewModel.channelList,
                                subChannelList = viewModel.subChannelList,
                                categoryList = viewModel.categoryList,
                                subCategoryList = viewModel.subCategoryList,
                                onBack = { viewModel.currentScreen = Screen.Dashboard },
                                onConfirm = { act: Activity -> viewModel.addOrUpdateActivity(act) }
                            )
                        }
                        Screen.Login -> {}
                    }
                }
            }
        }

        if (viewModel.showSubTaskDialog) {
            val parentActivity = viewModel.activities.find { it.actionNumber == viewModel.parentActionId }
            val currentTotalWeight = parentActivity?.subTasks?.sumOf { it.weight } ?: 0
            val editingWeight = viewModel.editingSubTask?.weight ?: 0
            val availableWeight = 4 - (currentTotalWeight - editingWeight)

            SubTaskDialog(
                subTask = viewModel.editingSubTask,
                actionId = viewModel.parentActionId,
                staffList = viewModel.staffList,
                statusList = viewModel.statusList,
                availableWeight = availableWeight,
                onDismiss = { viewModel.showSubTaskDialog = false },
                onConfirm = { sub: SubTask -> viewModel.addOrUpdateSubTask(sub) }
            )
        }
    }
}
