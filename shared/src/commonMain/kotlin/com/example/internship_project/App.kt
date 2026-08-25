package com.example.internship_project

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.text.style.TextAlign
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
        outline = Color(0xFFE0E6E9),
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
                onLoginSuccess = { user: User -> viewModel.login(user) }
            ) {
                viewModel.currentUser = null
                viewModel.currentScreen = Screen.Filter
                viewModel.refresh()
            }
        } else if (viewModel.currentScreen == Screen.Filter) {
            var tempStartDate by remember { mutableStateOf<Long?>(null) }
            var tempEndDate by remember { mutableStateOf<Long?>(null) }
            var pickingStartDate by remember { mutableStateOf(value = false) }
            var pickingEndDate by remember { mutableStateOf(value = false) }

            FilterScreen(
                actionId = viewModel.filterActionId,
                onActionIdChange = { viewModel.filterActionId = it },
                completionRate = viewModel.filterCompletionRate,
                onCompletionRateChange = { viewModel.filterCompletionRate = it },
                selectedPriority = viewModel.selectedPriority,
                onPriorityChange = { viewModel.selectedPriority = it },
                selectedStatus = viewModel.selectedStatus,
                onStatusChange = { viewModel.selectedStatus = it },
                startDate = tempStartDate ?: viewModel.selectedStartDate,
                onOpenStartDatePicker = { pickingStartDate = true },
                endDate = tempEndDate ?: viewModel.selectedEndDate,
                onOpenEndDatePicker = { pickingEndDate = true },
                selectedAssignedBy = viewModel.selectedAssignedBy,
                onAssignedByChange = { viewModel.selectedAssignedBy = it },
                selectedAssignedTo = viewModel.selectedStaff,
                onAssignedToChange = { viewModel.selectedStaff = it },
                selectedChannel = viewModel.selectedChannel,
                onChannelChange = { ch ->
                    viewModel.selectedChannel = ch
                    viewModel.selectedSubChannel = "All"
                },
                selectedCategory = viewModel.selectedCategory,
                onCategoryChange = { cat ->
                    viewModel.selectedCategory = cat
                    viewModel.selectedSubCategoryFilter = "All"
                },
                selectedSubChannel = viewModel.selectedSubChannel,
                onSubChannelChange = { viewModel.selectedSubChannel = it },
                selectedSubCategory = viewModel.selectedSubCategoryFilter,
                onSubCategoryChange = { viewModel.selectedSubCategoryFilter = it },
                selectedSubCategory2 = viewModel.selectedSubCategory2Filter,
                onSubCategory2Change = { viewModel.selectedSubCategory2Filter = it },
                priorityOptions = listOf("All", "High", "Medium", "Low"),
                statusOptions = listOf("All", "Overdue", "Due Today", "Urgent") + viewModel.statusList.map { it.name },
                staffOptions = listOf("All") + viewModel.staffList.map { it.fullName },
                channelOptions = listOf("All") + viewModel.channelList.map { it.name },
                categoryOptions = listOf("All") + viewModel.categoryList.map { it.name },
                subChannelOptions = listOf("All") + viewModel.subChannelList.asSequence()
                    .filter { sub -> (viewModel.selectedChannel == "All") || (viewModel.channelList.find { it.name == viewModel.selectedChannel }?.id == sub.channelId) }
                    .map { it.name }.toList(),
                subCategoryOptions = listOf("All") + viewModel.subCategoryList.asSequence()
                    .filter { sub -> (viewModel.selectedCategory == "All") || (viewModel.categoryList.find { it.name == viewModel.selectedCategory }?.id == sub.categoryId) }
                    .map { it.name }.toList(),
                subCategory2Options = listOf("All") + viewModel.subCategory2List.asSequence()
                    .filter { sub2 -> (viewModel.selectedSubCategoryFilter == "All") || (viewModel.subCategoryList.find { it.name == viewModel.selectedSubCategoryFilter }?.id == sub2.subCategoryId) }
                    .map { it.name }.toList(),
                onCancel = {
                    viewModel.currentScreen = Screen.Dashboard
                },
                onApply = {
                    if (tempStartDate != null) viewModel.selectedStartDate = tempStartDate
                    if (tempEndDate != null) viewModel.selectedEndDate = tempEndDate
                    viewModel.currentScreen = Screen.Dashboard
                }
            )

            if (pickingStartDate) {
                DateFilterDialog(
                    initialStartDate = tempStartDate ?: viewModel.selectedStartDate,
                    initialEndDate = null,
                    onDismiss = { pickingStartDate = false },
                    onConfirm = { start, _ ->
                        tempStartDate = start
                        pickingStartDate = false
                    }
                )
            }
            if (pickingEndDate) {
                DateFilterDialog(
                    initialStartDate = null,
                    initialEndDate = tempEndDate ?: viewModel.selectedEndDate,
                    onDismiss = { pickingEndDate = false },
                    onConfirm = { _, end ->
                        tempEndDate = end
                        pickingEndDate = false
                    }
                )
            }
        } else {
            var isSidebarVisible by remember { mutableStateOf(value = false) }
            var showDateFilterDialog by remember { mutableStateOf(value = false) }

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
                                            Screen.ActionHistory -> if (viewModel.selectedHistoryActionId != null) "Action History" else "Audit Trail"
                                            else -> stringResource(Res.string.app_name)
                                        }, 
                                        fontWeight = FontWeight.ExtraBold,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    viewModel.currentUser?.let { user ->
                                        Text(stringResource(Res.string.user_info_format, user.fullName, viewModel.getRoleName(user.roleId)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                                    } ?: run {
                                        Text(stringResource(Res.string.guest_session_subtitle), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                                    }
                                }
                            },
                            navigationIcon = {
                                if (viewModel.currentScreen == Screen.ActivityForm || viewModel.currentScreen == Screen.Attachments || viewModel.currentScreen == Screen.ActionHistory) {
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
                                        subChannelOptions = listOf("All") + viewModel.subChannelList.asSequence()
                                            .filter { sub -> (viewModel.selectedChannel == "All") || (viewModel.channelList.find { it.name == viewModel.selectedChannel }?.id == sub.channelId) }
                                            .map { it.name }.toList(),
                                        selectedCategory = viewModel.selectedCategory,
                                        onCategoryChange = { cat ->
                                            viewModel.selectedCategory = cat
                                            viewModel.selectedSubCategoryFilter = "All"
                                        },
                                        categoryOptions = listOf("All") + viewModel.categoryList.map { it.name },
                                        selectedSubCategory = viewModel.selectedSubCategoryFilter,
                                        onSubCategoryChange = { viewModel.selectedSubCategoryFilter = it },
                                        subCategoryOptions = listOf("All") + viewModel.subCategoryList.asSequence()
                                            .filter { sub -> (viewModel.selectedCategory == "All") || (viewModel.categoryList.find { it.name == viewModel.selectedCategory }?.id == sub.categoryId) }
                                            .map { it.name }.toList(),
                                        selectedSubCategory2 = viewModel.selectedSubCategory2Filter,
                                        onSubCategory2Change = { viewModel.selectedSubCategory2Filter = it },
                                        subCategory2Options = listOf("All") + viewModel.subCategory2List.asSequence()
                                            .filter { sub2 -> (viewModel.selectedSubCategoryFilter == "All") || (viewModel.subCategoryList.find { it.name == viewModel.selectedSubCategoryFilter }?.id == sub2.subCategoryId) }
                                            .map { it.name }.toList(),
                                        statusOptions = listOf(stringResource(Res.string.filter_all), stringResource(Res.string.filter_overdue), stringResource(Res.string.filter_due_today), stringResource(Res.string.filter_urgent)) + (if (viewModel.statusList.isEmpty()) listOf(stringResource(Res.string.status_assigned), stringResource(Res.string.status_in_progress), stringResource(Res.string.status_finished)) else viewModel.statusList.map { it.name }),
                                        staffOptions = listOf(stringResource(Res.string.filter_all)) + viewModel.staffList.map { it.fullName },
                                        onReset = { viewModel.resetFilters() },
                                        onExport = {
                                            val filtered = viewModel.getFilteredActivities()
                                            val csvContent = Utils.convertToCSV(
                                                filtered, 
                                                viewModel.userCredentials, 
                                                viewModel.staffList,
                                                viewModel.statusList,
                                                viewModel.channelList, 
                                                viewModel.subChannelList,
                                                viewModel.categoryList,
                                                viewModel.subCategoryList,
                                                viewModel.subCategory2List
                                            )
                                            getPlatform().saveFile("exported_actions.csv", csvContent)
                                            scope.launch {
                                                snackbarHostState.showSnackbar(exportInitiatedMsg)
                                            }
                                        }
                                    )

                                    Box(modifier = Modifier.weight(1f)) {
                                        if (viewModel.errorMessage != null) {
                                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text("Error: ${viewModel.errorMessage}", color = Color.Red, textAlign = TextAlign.Center)
                                                    Spacer(Modifier.height(16.dp))
                                                    Button(onClick = { viewModel.refresh() }) { Text("Retry") }
                                                }
                                            }
                                        } else if (filteredActivities.isEmpty()) {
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
                                                        staffList = viewModel.staffList,
                                                        statusList = viewModel.statusList,
                                                        channelList = viewModel.channelList,
                                                        subChannelList = viewModel.subChannelList,
                                                        categoryList = viewModel.categoryList,
                                                        subCategoryList = viewModel.subCategoryList,
                                                        subCategory2List = viewModel.subCategory2List,
                                                        roleList = viewModel.roleList,
                                                        isExpanded = viewModel.expandedActionId == activity.actionNumber,
                                                        currentUser = viewModel.currentUser,
                                                        history = viewModel.historyCache[activity.actionNumber],
                                                        onToggleExpansion = { viewModel.toggleExpansion(activity.actionNumber) },
                                                        onEdit = { act: Activity ->
                                                            viewModel.editingActivity = act
                                                            viewModel.currentScreen = Screen.ActivityForm
                                                        },
                                                        onDelete = { act: Activity -> viewModel.deleteActivity(act.actionNumber) },
                                                        onViewHistory = { id -> viewModel.viewHistory(id) },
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

                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .width(20.dp)
                                        .background(Color.Transparent)
                                        .onPointerEvent(PointerEventType.Enter) { isSidebarVisible = true }
                                )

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
                                        tonalElevation = 4.dp,
                                        shape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp)
                                    ) {
                                        Row(modifier = Modifier.fillMaxSize()) {
                                            Box(modifier = Modifier.fillMaxHeight().width(5.dp).background(Color(0xFF5F7D95)))

                                            Column(
                                                modifier = Modifier.fillMaxSize().padding(24.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Spacer(Modifier.height(48.dp))

                                                Surface(
                                                    modifier = Modifier.size(110.dp),
                                                    shape = CircleShape,
                                                    color = Color(0xFF5F7D95).copy(alpha = 0.8f),
                                                    border = BorderStroke(1.dp, Color.Black)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(64.dp))
                                                    }
                                                }

                                                Spacer(Modifier.height(20.dp))

                                                Text(
                                                    viewModel.currentUser?.fullName ?: "Employee Name",
                                                    style = MaterialTheme.typography.titleLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF2C3E50),
                                                    textAlign = TextAlign.Center
                                                )
                                                Text(
                                                    viewModel.currentUser?.let { viewModel.getRoleName(it.roleId) } ?: "Employee Position",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color.Gray,
                                                    textAlign = TextAlign.Center
                                                )

                                                Spacer(Modifier.height(56.dp))

                                                val pillButtonModifier = Modifier.fillMaxWidth(0.95f).height(46.dp)
                                                val pillShape = CircleShape
                                                val pillColors = ButtonDefaults.buttonColors(
                                                    containerColor = Color(0xFF5F7D95),
                                                    contentColor = Color.White
                                                )
                                                val pillBorder = BorderStroke(1.dp, Color.Black)

                                                Button(
                                                    onClick = { 
                                                        viewModel.editingActivity = null
                                                        viewModel.currentScreen = Screen.ActivityForm
                                                        isSidebarVisible = false 
                                                    },
                                                    modifier = pillButtonModifier,
                                                    colors = pillColors,
                                                    shape = pillShape,
                                                    border = pillBorder
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp), 
                                                        horizontalArrangement = Arrangement.SpaceBetween, 
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text("Add Action", style = MaterialTheme.typography.bodyMedium)
                                                        Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                                                    }
                                                }

                                                Spacer(Modifier.height(14.dp))

                                                Button(
                                                    onClick = { 
                                                        viewModel.currentScreen = Screen.Filter
                                                        isSidebarVisible = false 
                                                    },
                                                    modifier = pillButtonModifier,
                                                    colors = pillColors,
                                                    shape = pillShape,
                                                    border = pillBorder
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp), 
                                                        horizontalArrangement = Arrangement.SpaceBetween, 
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text("Advanced Filter", style = MaterialTheme.typography.bodyMedium)
                                                        Icon(Icons.Default.Search, null, modifier = Modifier.size(18.dp))
                                                    }
                                                }

                                                Spacer(Modifier.height(14.dp))

                                                Button(
                                                    onClick = { 
                                                        viewModel.currentScreen = Screen.Attachments
                                                        isSidebarVisible = false 
                                                    },
                                                    modifier = pillButtonModifier,
                                                    colors = pillColors,
                                                    shape = pillShape,
                                                    border = pillBorder
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp), 
                                                        horizontalArrangement = Arrangement.SpaceBetween, 
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text("File Repository", style = MaterialTheme.typography.bodyMedium)
                                                        Icon(Icons.Default.Info, null, modifier = Modifier.size(18.dp))
                                                    }
                                                }

                                                Spacer(Modifier.height(14.dp))

                                                Button(
                                                    onClick = { 
                                                        viewModel.viewGlobalHistory()
                                                        isSidebarVisible = false 
                                                    },
                                                    modifier = pillButtonModifier,
                                                    colors = pillColors,
                                                    shape = pillShape,
                                                    border = pillBorder
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp), 
                                                        horizontalArrangement = Arrangement.SpaceBetween, 
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text("Action History", style = MaterialTheme.typography.bodyMedium)
                                                        Icon(Icons.Default.Refresh, null, modifier = Modifier.size(18.dp))
                                                    }
                                                }

                                                Spacer(Modifier.weight(1f))

                                                Row(
                                                    modifier = Modifier
                                                        .clickable { viewModel.logout(); isSidebarVisible = false }
                                                        .padding(vertical = 12.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.Center
                                                ) {
                                                    Icon(Icons.AutoMirrored.Filled.ExitToApp, null, tint = Color(0xFF2C3E50), modifier = Modifier.size(22.dp))
                                                    Spacer(Modifier.width(10.dp))
                                                    Text("Log out", style = MaterialTheme.typography.bodyLarge, color = Color(0xFF2C3E50))
                                                }
                                                Spacer(Modifier.height(8.dp))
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
                                subCategory2List = viewModel.subCategory2List,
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
                        Screen.ActionHistory -> {
                            ActionHistoryScreen(
                                activities = viewModel.activities,
                                historyCache = viewModel.historyCache,
                                staffList = viewModel.staffList,
                                selectedActionId = viewModel.selectedHistoryActionId,
                                onBack = { viewModel.currentScreen = Screen.Dashboard }
                            )
                        }
                        Screen.FileViewer -> {
                            val content = viewModel.viewingFileContent
                            val imageBytes = viewModel.viewingFileBytes
                            viewModel.viewingAttachment?.let { attachment ->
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
                        else -> {}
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

@Composable
fun PriorityFilterBar(
    selectedPriority: String,
    onPrioritySelect: (String) -> Unit
) {
    val priorities = listOf("All", "High", "Medium", "Low")
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        priorities.forEach { priority ->
            val isSelected = selectedPriority == priority
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onPrioritySelect(priority) },
                shape = RoundedCornerShape(8.dp),
                color = if (isSelected) Color(0xFF5F7D95) else Color(0xFFF5F7F9),
                border = BorderStroke(1.dp, if (isSelected) Color(0xFF5F7D95) else Color(0xFFE0E6E9))
            ) {
                Text(
                    text = priority,
                    modifier = Modifier.padding(vertical = 8.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) Color.White else Color(0xFF2C3E50)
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
