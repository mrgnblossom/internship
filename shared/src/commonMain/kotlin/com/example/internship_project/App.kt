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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import internship_project.shared.generated.resources.*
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
        val repository = remember { AppRepositoryImpl(apiService) }
        val scope = rememberCoroutineScope()
        val viewModel = remember { AppViewModel(repository, scope) }
        val listState = rememberLazyListState()
        val snackbarHostState = remember { SnackbarHostState() }
        


        // so like basically the viewmodel.currentScreen is a variable we use to keep the state of the screen,
        // in this file we change the screens if the current screen changes.
        // what we compare it with in a enum that we have defined inside the Activity.kt file.
        if (viewModel.currentScreen == Screen.Login) {
            LoginScreen(
                //if we are indeed inside the login screen then we first fetch the list of users from the api,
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
            var pickingDate by remember { mutableStateOf(value = false) }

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
                endDate = tempEndDate ?: viewModel.selectedEndDate,
                onOpenDatePicker = { pickingDate = true },
                selectedAssignedByList = viewModel.selectedAssignedByList,
                onAssignedByToggle = { viewModel.toggleAssignedByFilter(it) },
                selectedAssignedToList = viewModel.selectedStaffList,
                onAssignedToToggle = { viewModel.toggleStaffFilter(it) },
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
                staffOptions = listOf("All") + (if (viewModel.currentUser != null) listOf("Me") else emptyList()) + viewModel.staffList.map { it.fullName },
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
                onApply = {
                    if (tempStartDate != null) viewModel.selectedStartDate = tempStartDate
                    if (tempEndDate != null) viewModel.selectedEndDate = tempEndDate
                    viewModel.currentScreen = Screen.Dashboard
                },
                onReset = {
                    viewModel.resetFilters()
                    tempStartDate = null
                    tempEndDate = null
                }
            )

            if (pickingDate) {
                DateFilterDialog(
                    initialStartDate = tempStartDate ?: viewModel.selectedStartDate,
                    initialEndDate = tempEndDate ?: viewModel.selectedEndDate,
                    onDismiss = { pickingDate = false },
                    onConfirm = { start, end ->
                        tempStartDate = start
                        tempEndDate = end
                        pickingDate = false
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
                    if (viewModel.currentScreen != Screen.FileViewer && 
                        viewModel.currentScreen != Screen.ActivityDetails &&
                        viewModel.currentScreen != Screen.ActivityForm) {
                        TopAppBar(
                            title = { 
                                Column {
                                    Text(
                                        when (viewModel.currentScreen) {
                                            Screen.Dashboard -> stringResource(Res.string.app_name)
                                            Screen.ActivityForm -> if (viewModel.editingActivity == null) stringResource(Res.string.new_action_plan) else stringResource(Res.string.modify_action_profile)
                                            Screen.Attachments -> "File Repository"
                                            Screen.ActionHistory -> "Action History"
                                            Screen.ActivityDetails -> "Action Detail"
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
                                if (viewModel.currentScreen == Screen.ActivityForm || viewModel.currentScreen == Screen.Attachments || viewModel.currentScreen == Screen.ActionHistory || viewModel.currentScreen == Screen.ActivityDetails) {
                                    IconButton(onClick = { 
                                        if (viewModel.selectedDetailId != null && viewModel.currentScreen != Screen.ActivityDetails) {
                                            viewModel.currentScreen = Screen.ActivityDetails
                                        } else {
                                            viewModel.selectedDetailId = null
                                            viewModel.currentScreen = Screen.Dashboard 
                                        }
                                        viewModel.editingActivity = null
                                    }) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.back))
                                    }
                                } else {
                                    IconButton(onClick = { isSidebarVisible = !isSidebarVisible }) {
                                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                                    }
                                }
                            },
                            actions = {
                                // Removed refresh and profile icons as requested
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
                                        searchQuery = viewModel.searchQuery,
                                        onSearchChange = { viewModel.searchQuery = it },
                                        selectedStatus = viewModel.selectedStatus,
                                        onStatusChange = { viewModel.selectedStatus = it },
                                        selectedStaffList = viewModel.selectedStaffList,
                                        onStaffToggle = { viewModel.toggleStaffFilter(it) },
                                        selectedPriority = viewModel.selectedPriority,
                                        onPriorityChange = { viewModel.selectedPriority = it },
                                        selectedChannel = viewModel.selectedChannel,
                                        onChannelChange = { viewModel.selectedChannel = it },
                                        selectedSubChannel = viewModel.selectedSubChannel,
                                        onSubChannelChange = { viewModel.selectedSubChannel = it },
                                        selectedCategory = viewModel.selectedCategory,
                                        onCategoryChange = { viewModel.selectedCategory = it },
                                        selectedSubCategory = viewModel.selectedSubCategoryFilter,
                                        onSubCategoryChange = { viewModel.selectedSubCategoryFilter = it },
                                        selectedSubCategory2 = viewModel.selectedSubCategory2Filter,
                                        onSubCategory2Change = { viewModel.selectedSubCategory2Filter = it },
                                        selectedStartDate = viewModel.selectedStartDate,
                                        selectedEndDate = viewModel.selectedEndDate,
                                        filterActionId = viewModel.filterActionId,
                                        onActionIdChange = { viewModel.filterActionId = it },
                                        filterCompletionRate = viewModel.filterCompletionRate,
                                        onCompletionRateChange = { viewModel.filterCompletionRate = it },
                                        selectedAssignedByList = viewModel.selectedAssignedByList,
                                        onAssignedByToggle = { viewModel.toggleAssignedByFilter(it) },
                                        showPercentages = viewModel.showDashboardPercentages,
                                        onTogglePercentages = { viewModel.showDashboardPercentages = it },
                                        showMyActionsOnly = viewModel.showMyActionsOnly,
                                        onMyActionsOnlyChange = { viewModel.showMyActionsOnly = it },
                                        showAssignedByMeOnly = viewModel.showAssignedByMeOnly,
                                        onAssignedByMeOnlyChange = { viewModel.showAssignedByMeOnly = it },
                                        onResetFilters = { viewModel.resetFilters() },
                                        onShowFilterScreen = { viewModel.currentScreen = Screen.Filter },
                                        onExport = { viewModel.exportRecords() }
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
                                            Column(modifier = Modifier.fillMaxSize()) {
                                                DashboardTableHeader(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp))
                                                Spacer(Modifier.height(8.dp))
                                                
                                                Box(modifier = Modifier.weight(1f)) {
                                                    LazyColumn(
                                                        state = listState,
                                                        modifier = Modifier.fillMaxSize(),
                                                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 12.dp)
                                                    ) {
                                                        itemsIndexed(
                                                            items = filteredActivities,
                                                            key = { _, activity -> activity.actionNumber }
                                                        ) { _, activity ->
                                                            ActivityItem(
                                                                activity = activity,
                                                                staffList = viewModel.staffList,
                                                                statusList = viewModel.statusList,
                                                                channelList = viewModel.channelList,
                                                                subChannelList = viewModel.subChannelList,
                                                                categoryList = viewModel.categoryList,
                                                                subCategoryList = viewModel.subCategoryList,
                                                                currentUser = viewModel.currentUser,
                                                                isExpanded = viewModel.expandedActionId == activity.actionNumber,
                                                                onToggleExpansion = { viewModel.toggleExpansion(activity.actionNumber) },
                                                                onDoubleTap = { act ->
                                                                    viewModel.selectedDetailId = act.actionNumber
                                                                    viewModel.currentScreen = Screen.ActivityDetails
                                                                },
                                                                onEdit = { act: Activity ->
                                                                    viewModel.editingActivity = act
                                                                    viewModel.selectedDetailId = null
                                                                    viewModel.currentScreen = Screen.ActivityForm
                                                                },
                                                                onDelete = { act: Activity -> viewModel.deleteActivity(act.actionNumber) },
                                                                onViewHistory = { id -> viewModel.viewHistory(id) }
                                                            )
                                                        }
                                                    }

                                                    SimpleVerticalScrollbar(
                                                        listState = listState,
                                                        modifier = Modifier.align(Alignment.CenterEnd).padding(vertical = 12.dp, horizontal = 8.dp)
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
                                        tonalElevation = 2.dp,
                                        shape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp)
                                    ) {
                                        Row(modifier = Modifier.fillMaxSize()) {
                                            Box(modifier = Modifier.fillMaxHeight().width(5.dp).background(Color(0xFF5F7D95)))

                                            Column(
                                                modifier = Modifier.fillMaxSize().padding(24.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Spacer(Modifier.height(48.dp))

                                                Surface(
                                                    modifier = Modifier.size(100.dp),
                                                    shape = CircleShape,
                                                    color = Color(0xFF5F7D95).copy(alpha = 0.1f)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(Icons.Default.Person, null, tint = Color(0xFF5F7D95), modifier = Modifier.size(56.dp))
                                                    }
                                                }

                                                Spacer(Modifier.height(20.dp))

                                                Text(
                                                    viewModel.currentUser?.fullName ?: "Employee Name",
                                                    style = MaterialTheme.typography.titleLarge,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color(0xFF2C3E50),
                                                    textAlign = TextAlign.Center
                                                )
                                                Text(
                                                    viewModel.currentUser?.let { viewModel.getRoleName(it.roleId) } ?: "Employee Position",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color.Gray,
                                                    textAlign = TextAlign.Center,
                                                    fontWeight = FontWeight.Medium
                                                )

                                                Spacer(Modifier.height(56.dp))

                                                val sidebarPillShape = RoundedCornerShape(24.dp)
                                                val sidebarButtonColors = ButtonDefaults.buttonColors(
                                                    containerColor = Color(0xFF5F7D95),
                                                    contentColor = Color.White
                                                )
                                                val sidebarButtonElevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                                                val sidebarButtonModifier = Modifier.fillMaxWidth().height(48.dp)

                                                Button(
                                                    onClick = { 
                                                        viewModel.editingActivity = null
                                                        viewModel.selectedDetailId = null
                                                        viewModel.currentScreen = Screen.ActivityForm
                                                        isSidebarVisible = false 
                                                    },
                                                    modifier = sidebarButtonModifier,
                                                    colors = sidebarButtonColors,
                                                    shape = sidebarPillShape,
                                                    elevation = sidebarButtonElevation
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp), 
                                                        horizontalArrangement = Arrangement.SpaceBetween, 
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text("Add Action", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.ExtraBold)
                                                        Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                                                    }
                                                }

                                                Spacer(Modifier.height(14.dp))

                                                Button(
                                                    onClick = { 
                                                        viewModel.selectedDetailId = null
                                                        viewModel.currentScreen = Screen.Filter
                                                        isSidebarVisible = false 
                                                    },
                                                    modifier = sidebarButtonModifier,
                                                    colors = sidebarButtonColors,
                                                    shape = sidebarPillShape,
                                                    elevation = sidebarButtonElevation
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp), 
                                                        horizontalArrangement = Arrangement.SpaceBetween, 
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text("Advanced Filter", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.ExtraBold)
                                                        Icon(Icons.Default.Search, null, modifier = Modifier.size(18.dp))
                                                    }
                                                }

                                                Spacer(Modifier.height(14.dp))

                                                Button(
                                                    onClick = { 
                                                        viewModel.selectedDetailId = null
                                                        viewModel.currentScreen = Screen.Attachments
                                                        isSidebarVisible = false 
                                                    },
                                                    modifier = sidebarButtonModifier,
                                                    colors = sidebarButtonColors,
                                                    shape = sidebarPillShape,
                                                    elevation = sidebarButtonElevation
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp), 
                                                        horizontalArrangement = Arrangement.SpaceBetween, 
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text("File Repository", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.ExtraBold)
                                                        Icon(Icons.Default.Info, null, modifier = Modifier.size(18.dp))
                                                    }
                                                }

                                                Spacer(Modifier.height(14.dp))

                                                Button(
                                                    onClick = { 
                                                        viewModel.viewGlobalHistory()
                                                        isSidebarVisible = false 
                                                    },
                                                    modifier = sidebarButtonModifier,
                                                    colors = sidebarButtonColors,
                                                    shape = sidebarPillShape,
                                                    elevation = sidebarButtonElevation
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp), 
                                                        horizontalArrangement = Arrangement.SpaceBetween, 
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text("Action History", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.ExtraBold)
                                                        Icon(Icons.Default.Refresh, null, modifier = Modifier.size(18.dp))
                                                    }
                                                }

                                                Spacer(Modifier.weight(1f))

                                                Row(
                                                    modifier = Modifier
                                                        .clip(CircleShape)
                                                        .clickable { 
                                                            if (viewModel.currentUser != null) viewModel.logout() else viewModel.currentScreen = Screen.Login
                                                            isSidebarVisible = false 
                                                        }
                                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.Center
                                                ) {
                                                    Icon(
                                                        if (viewModel.currentUser != null) Icons.AutoMirrored.Filled.ExitToApp else Icons.Default.AccountCircle, 
                                                        null, 
                                                        tint = Color(0xFF2C3E50), 
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                    Spacer(Modifier.width(10.dp))
                                                    Text(
                                                        if (viewModel.currentUser != null) "Log out" else "Log in", 
                                                        style = MaterialTheme.typography.bodyMedium, 
                                                        color = Color(0xFF2C3E50), 
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                                Spacer(Modifier.height(8.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Screen.ActivityDetails -> {
                            val activity = viewModel.activities.find { it.actionNumber == viewModel.selectedDetailId }
                            
                            LaunchedEffect(viewModel.selectedDetailId) {
                                viewModel.selectedDetailId?.let { viewModel.fetchActivityHistory(it) }
                            }
                            
                            ActivityDetailScreen(
                                activity = activity,
                                staffList = viewModel.staffList,
                                statusList = viewModel.statusList,
                                channelList = viewModel.channelList,
                                subChannelList = viewModel.subChannelList,
                                categoryList = viewModel.categoryList,
                                subCategoryList = viewModel.subCategoryList,
                                subCategory2List = viewModel.subCategory2List,
                                roleList = viewModel.roleList,
                                currentUser = viewModel.currentUser,
                                onBack = { viewModel.currentScreen = Screen.Dashboard },
                                onUpdateStaffProgress = { staffId, progress, response ->
                                    activity?.let {
                                        viewModel.updateStaffProgress(it.actionNumber, staffId, progress, response)
                                    }
                                },
                                onAddAttachment = {
                                    viewModel.pickAndAddAttachment(it)
                                },
                                onOpenAttachment = { att -> viewModel.openAttachment(att) },
                                onEdit = { act ->
                                    viewModel.editingActivity = act
                                    viewModel.currentScreen = Screen.ActivityForm
                                },
                                onViewHistory = { id ->
                                    viewModel.viewHistory(id)
                                }
                            )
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
                                currentUser = viewModel.currentUser,
                                onBack = { 
                                    if (viewModel.selectedDetailId != null) {
                                        viewModel.currentScreen = Screen.ActivityDetails
                                    } else {
                                        viewModel.currentScreen = Screen.Dashboard
                                    }
                                },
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
                                currentUser = viewModel.currentUser,
                                selectedActionId = viewModel.selectedHistoryActionId,
                                nameMap = viewModel.globalStaffNameMap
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
                                        if (viewModel.selectedDetailId != null) {
                                            viewModel.currentScreen = Screen.ActivityDetails
                                        } else {
                                            viewModel.currentScreen = Screen.Attachments
                                        }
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
