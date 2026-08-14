package com.example.internship_project

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import internship_project.shared.generated.resources.*
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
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
            var isSidebarVisible by remember { mutableStateOf(false) }
            var showDateFilterDialog by remember { mutableStateOf(false) }

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    if (viewModel.currentScreen != Screen.FileViewer) {
                        TopAppBar(
                            title = { 
                                Column {
                                    Text(
                                        when (viewModel.currentScreen) {
                                            Screen.Dashboard -> stringResource(Res.string.app_name)
                                            Screen.ActivityForm -> if (viewModel.editingActivity == null) stringResource(Res.string.new_action_plan) else stringResource(Res.string.modify_action_profile)
                                            Screen.Attachments -> "File Repository"
                                            else -> stringResource(Res.string.app_name)
                                        }, 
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
                                if (viewModel.currentScreen == Screen.ActivityForm || viewModel.currentScreen == Screen.Attachments) {
                                    IconButton(onClick = { viewModel.currentScreen = Screen.Dashboard }) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.back))
                                    }
                                } else {
                                    IconButton(onClick = { isSidebarVisible = !isSidebarVisible }) {
                                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                                    }
                                }
                            },
                            actions = {
                                if (viewModel.currentScreen == Screen.Dashboard) {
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
                }
            ) { padding ->
                Box(modifier = Modifier.padding(if (viewModel.currentScreen == Screen.FileViewer) PaddingValues(0.dp) else padding)) {
                    when (viewModel.currentScreen) {
                        Screen.Dashboard -> {
                            val filteredActivities = viewModel.getFilteredActivities()
                            
                            LaunchedEffect(viewModel.selectedSortOrder) {
                                if (filteredActivities.isNotEmpty()) {
                                    listState.animateScrollToItem(0)
                                }
                            }

                            LaunchedEffect(viewModel.lastEditedActionId, filteredActivities) {
                                viewModel.lastEditedActionId?.let { id ->
                                    val index = filteredActivities.indexOfFirst { it.actionNumber == id }
                                    if (index >= 0) {
                                        listState.animateScrollToItem(index)
                                    }
                                    viewModel.lastEditedActionId = null
                                }
                            }

                            Box(modifier = Modifier.fillMaxSize()) {
                                // 1. MAIN CONTENT
                                Column(modifier = Modifier.fillMaxSize()) {
                                    ActivityDashboard(
                                        activities = viewModel.getScopeFilteredActivities(), 
                                        statusList = viewModel.statusList,
                                        showPercentages = viewModel.showDashboardPercentages,
                                        onTogglePercentages = { viewModel.showDashboardPercentages = it },
                                        onStatusSelect = { status: String -> viewModel.selectedStatus = status }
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

                                    FilterBar(
                                        searchQuery = viewModel.searchQuery,
                                        onSearchChange = { query: String -> viewModel.searchQuery = query },
                                        selectedStatus = viewModel.selectedStatus,
                                        onStatusChange = { status: String -> viewModel.selectedStatus = status },
                                        selectedStaff = viewModel.selectedStaff,
                                        onStaffChange = { staff: String -> viewModel.selectedStaff = staff },
                                        selectedSortOrder = viewModel.selectedSortOrder,
                                        onSortOrderChange = { order: String -> viewModel.selectedSortOrder = order },
                                        startDate = viewModel.selectedStartDate,
                                        endDate = viewModel.selectedEndDate,
                                        onOpenDatePicker = { showDateFilterDialog = true },
                                        selectedChannel = viewModel.selectedChannel,
                                        onChannelChange = { ch -> 
                                            viewModel.selectedChannel = ch
                                            viewModel.selectedSubChannel = "All"
                                        },
                                        channelOptions = listOf("All") + viewModel.channelList.map { it.name },
                                        selectedSubChannel = viewModel.selectedSubChannel,
                                        onSubChannelChange = { viewModel.selectedSubChannel = it },
                                        subChannelOptions = listOf("All") + viewModel.subChannelList
                                            .filter { sub -> viewModel.selectedChannel == "All" || viewModel.channelList.find { it.name == viewModel.selectedChannel }?.id == sub.channelId }
                                            .map { it.name },
                                        selectedCategory = viewModel.selectedCategory,
                                        onCategoryChange = { cat -> 
                                            viewModel.selectedCategory = cat
                                            viewModel.selectedSubCategoryFilter = "All"
                                        },
                                        categoryOptions = listOf("All") + viewModel.categoryList.map { it.name },
                                        selectedSubCategory = viewModel.selectedSubCategoryFilter,
                                        onSubCategoryChange = { viewModel.selectedSubCategoryFilter = it },
                                        subCategoryOptions = listOf("All") + viewModel.subCategoryList
                                            .filter { sub -> viewModel.selectedCategory == "All" || viewModel.categoryList.find { it.name == viewModel.selectedCategory }?.id == sub.categoryId }
                                            .map { it.name },
                                        statusOptions = listOf(stringResource(Res.string.filter_all), stringResource(Res.string.filter_overdue), stringResource(Res.string.filter_due_today), stringResource(Res.string.filter_urgent)) + viewModel.statusList.ifEmpty { listOf(stringResource(Res.string.status_assigned), stringResource(Res.string.status_in_progress), stringResource(Res.string.status_finished)) },
                                        staffOptions = listOf(stringResource(Res.string.filter_all)) + viewModel.staffList,
                                        onReset = { viewModel.resetFilters() },
                                        onExport = {
                                            val filtered = viewModel.getFilteredActivities()
                                            val csvContent = Utils.convertToCSV(filtered, viewModel.userCredentials)
                                            getPlatform().saveFile("exported_actions.csv", csvContent)
                                            scope.launch {
                                                snackbarHostState.showSnackbar(exportInitiatedMsg)
                                            }
                                        }
                                    )

                                    Box(modifier = Modifier.weight(1f)) {
                                        if (filteredActivities.isEmpty()) {
                                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = if (viewModel.activities.isEmpty()) stringResource(Res.string.no_actions_found) else stringResource(Res.string.no_matches_found),
                                                    style = MaterialTheme.typography.bodyLarge
                                                )
                                            }
                                        } else {
                                            LazyColumn(
                                                state = listState,
                                                modifier = Modifier.fillMaxSize(),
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
                                                        currentUser = viewModel.currentUser,
                                                        onToggleExpansion = { viewModel.toggleExpansion(activity.actionNumber) },
                                                        onEdit = { act: Activity ->
                                                            viewModel.editingActivity = act
                                                            viewModel.currentScreen = Screen.ActivityForm
                                                        },
                                                        onDelete = { act: Activity -> viewModel.deleteActivity(act.actionNumber) },
                                                        onAddAttachment = { id: String ->
                                                            viewModel.pickAndAddAttachment(id)
                                                        },
                                                        onDeleteAttachment = { id: String -> viewModel.deleteAttachment(id) },
                                                        onOpenAttachment = { att -> viewModel.openAttachment(att) },
                                                        onUpdateStaffProgress = { staff, progress ->
                                                            viewModel.updateStaffProgress(activity.actionNumber, staff, progress)
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // 2. HOVER TRIGGER AREA (Left edge)
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .width(20.dp)
                                        .background(Color.Transparent)
                                        .onPointerEvent(PointerEventType.Enter) { isSidebarVisible = true }
                                )

                                // 3. SIDEBAR OVERLAY
                                AnimatedVisibility(
                                    visible = isSidebarVisible,
                                    enter = slideInHorizontally(initialOffsetX = { -it }),
                                    exit = slideOutHorizontally(targetOffsetX = { -it })
                                ) {
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .width(280.dp)
                                            .onPointerEvent(PointerEventType.Exit) { isSidebarVisible = false },
                                        color = Color.White,
                                        shadowElevation = 8.dp,
                                        tonalElevation = 4.dp
                                    ) {
                                        Column(modifier = Modifier.padding(24.dp)) {
                                            // User Info Section
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(modifier = Modifier.size(56.dp).background(Color(0xFF5F7D95), CircleShape), contentAlignment = Alignment.Center) {
                                                    Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(28.dp))
                                                }
                                                Spacer(Modifier.width(16.dp))
                                                Column {
                                                    Text(
                                                        viewModel.currentUser?.name ?: "Guest User", 
                                                        style = MaterialTheme.typography.titleMedium, 
                                                        fontWeight = FontWeight.Bold, 
                                                        color = Color(0xFF2C3E50)
                                                    )
                                                    Text(
                                                        viewModel.currentUser?.role ?: "Limited Access", 
                                                        style = MaterialTheme.typography.labelSmall, 
                                                        color = Color.Gray
                                                    )
                                                }
                                            }
                                            
                                            HorizontalDivider(Modifier.padding(vertical = 24.dp), color = Color(0xFFE0E6E9))
                                            
                                            // Actions Section
                                            Text("ACTIONS", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, color = Color.Gray)
                                            Spacer(Modifier.height(16.dp))
                                            
                                            // New Action Button
                                            Button(
                                                onClick = {
                                                    viewModel.editingActivity = null
                                                    viewModel.currentScreen = Screen.ActivityForm
                                                    isSidebarVisible = false
                                                },
                                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5F7D95)),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Icon(Icons.Default.Add, null)
                                                Spacer(Modifier.width(8.dp))
                                                Text("New Action Profile", fontWeight = FontWeight.Bold)
                                            }
                                            
                                            Spacer(Modifier.height(12.dp))
                                            
                                            // Attachments Button
                                            OutlinedButton(
                                                onClick = {
                                                    viewModel.currentScreen = Screen.Attachments
                                                    isSidebarVisible = false
                                                },
                                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                                shape = RoundedCornerShape(8.dp),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF5F7D95), containerColor = Color.White)
                                            ) {
                                                Icon(Icons.Default.Info, null)
                                                Spacer(Modifier.width(8.dp))
                                                Text("File Repository", fontWeight = FontWeight.Bold)
                                            }
                                            
                                            Spacer(Modifier.height(32.dp))
                                            
                                            // My Actions Toggle
                                            Text("PERSONAL", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, color = Color.Gray)
                                            Spacer(Modifier.height(12.dp))
                                            
                                            val isGuest = viewModel.currentUser == null
                                            Surface(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable(enabled = !isGuest) { 
                                                        viewModel.showMyActionsOnly = !viewModel.showMyActionsOnly
                                                        if (viewModel.showMyActionsOnly) {
                                                            viewModel.resetFilters()
                                                            viewModel.showMyActionsOnly = true
                                                        }
                                                    },
                                                color = if (viewModel.showMyActionsOnly) Color(0xFF5F7D95).copy(alpha = 0.1f) else Color.Transparent,
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(12.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        Icons.Default.Person, 
                                                        null, 
                                                        tint = if (viewModel.showMyActionsOnly) Color(0xFF5F7D95) else Color.Gray,
                                                        modifier = Modifier.size(20.dp).graphicsLayer(alpha = if (isGuest) 0.5f else 1f)
                                                    )
                                                    Spacer(Modifier.width(12.dp))
                                                    Text(
                                                        "My Actions Only", 
                                                        style = MaterialTheme.typography.bodyMedium, 
                                                        color = if (viewModel.showMyActionsOnly) Color(0xFF5F7D95) else Color(0xFF2C3E50),
                                                        fontWeight = if (viewModel.showMyActionsOnly) FontWeight.Bold else FontWeight.Medium,
                                                        modifier = Modifier.graphicsLayer(alpha = if (isGuest) 0.5f else 1f)
                                                    )
                                                    Spacer(Modifier.weight(1f))
                                                    if (!isGuest) {
                                                        Switch(
                                                            checked = viewModel.showMyActionsOnly,
                                                            onCheckedChange = { 
                                                                viewModel.showMyActionsOnly = it
                                                                if (it) {
                                                                    viewModel.resetFilters()
                                                                    viewModel.showMyActionsOnly = true
                                                                }
                                                            },
                                                            scale = 0.8f // Slightly smaller switch
                                                        )
                                                    }
                                                }
                                            }
                                            
                                            Spacer(Modifier.height(8.dp))
                                            
                                            // Assigned By Me Toggle
                                            Surface(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable(enabled = !isGuest) { 
                                                        viewModel.showAssignedByMeOnly = !viewModel.showAssignedByMeOnly
                                                        if (viewModel.showAssignedByMeOnly) {
                                                            viewModel.resetFilters()
                                                            viewModel.showAssignedByMeOnly = true
                                                        }
                                                    },
                                                color = if (viewModel.showAssignedByMeOnly) Color(0xFF5F7D95).copy(alpha = 0.1f) else Color.Transparent,
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(12.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        Icons.AutoMirrored.Filled.Send, 
                                                        null, 
                                                        tint = if (viewModel.showAssignedByMeOnly) Color(0xFF5F7D95) else Color.Gray,
                                                        modifier = Modifier.size(20.dp).graphicsLayer(alpha = if (isGuest) 0.5f else 1f)
                                                    )
                                                    Spacer(Modifier.width(12.dp))
                                                    Text(
                                                        "Assigned By Me", 
                                                        style = MaterialTheme.typography.bodyMedium, 
                                                        color = if (viewModel.showAssignedByMeOnly) Color(0xFF5F7D95) else Color(0xFF2C3E50),
                                                        fontWeight = if (viewModel.showAssignedByMeOnly) FontWeight.Bold else FontWeight.Medium,
                                                        modifier = Modifier.graphicsLayer(alpha = if (isGuest) 0.5f else 1f)
                                                    )
                                                    Spacer(Modifier.weight(1f))
                                                    if (!isGuest) {
                                                        Switch(
                                                            checked = viewModel.showAssignedByMeOnly,
                                                            onCheckedChange = { 
                                                                viewModel.showAssignedByMeOnly = it
                                                                if (it) {
                                                                    viewModel.resetFilters()
                                                                    viewModel.showAssignedByMeOnly = true
                                                                }
                                                            },
                                                            scale = 0.8f // Slightly smaller switch
                                                        )
                                                    }
                                                }
                                            }
                                            
                                            if (isGuest) {
                                                Text(
                                                    "Login to see your actions", 
                                                    style = MaterialTheme.typography.labelSmall, 
                                                    color = Color.Gray,
                                                    modifier = Modifier.padding(start = 44.dp)
                                                )
                                            }
                                            
                                            Spacer(Modifier.weight(1f))
                                            
                                            // Logout Section
                                            TextButton(
                                                onClick = { viewModel.logout(); isSidebarVisible = false },
                                                modifier = Modifier.fillMaxWidth(),
                                                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFE74C3C))
                                            ) {
                                                Icon(if (viewModel.currentUser != null) Icons.AutoMirrored.Filled.ExitToApp else Icons.Default.AccountCircle, null)
                                                Spacer(Modifier.width(12.dp))
                                                Text(if (viewModel.currentUser != null) "Sign Out" else "Sign In", fontWeight = FontWeight.Bold)
                                            }
                                            
                                            Spacer(Modifier.height(8.dp))
                                            Text("Internal Dashboard v1.2", style = MaterialTheme.typography.labelSmall, color = Color.LightGray)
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
                        Screen.Attachments -> {
                            AttachmentsScreen(
                                activities = viewModel.activities,
                                onOpenAttachment = { att -> viewModel.openAttachment(att) },
                                onDeleteAttachment = { id -> viewModel.deleteAttachment(id) }
                            )
                        }
                        Screen.FileViewer -> {
                            val attachment = viewModel.viewingAttachment
                            val content = viewModel.viewingFileContent
                            val imageBytes = viewModel.viewingFileBytes
                            if (attachment != null) {
                                FileViewerScreen(
                                    attachment = attachment,
                                    content = content,
                                    imageBytes = imageBytes,
                                    isLoading = viewModel.isLoading,
                                    onBack = { 
                                        viewModel.currentScreen = Screen.Attachments
                                        viewModel.viewingAttachment = null
                                        viewModel.viewingFileContent = null
                                        viewModel.viewingFileBytes = null
                                    },
                                    onOpenExternal = { viewModel.openExternally(attachment) }
                                )
                            }
                        }
                        Screen.Login -> {}
                    }
                }
            }

            if (showDateFilterDialog) {
                DateFilterDialog(
                    initialStartDate = viewModel.selectedStartDate,
                    initialEndDate = viewModel.selectedEndDate,
                    onDismiss = { showDateFilterDialog = false },
                    onConfirm = { start: Long?, end: Long? ->
                        viewModel.selectedStartDate = start
                        viewModel.selectedEndDate = end
                        showDateFilterDialog = false
                    }
                )
            }
        }
    }
}

// Extension to allow scaling of Switch
@Composable
fun Switch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    scale: Float = 1f,
    enabled: Boolean = true,
    colors: SwitchColors = SwitchDefaults.colors()
) {
    Box(modifier = modifier.graphicsLayer(scaleX = scale, scaleY = scale)) {
        androidx.compose.material3.Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = colors
        )
    }
}
