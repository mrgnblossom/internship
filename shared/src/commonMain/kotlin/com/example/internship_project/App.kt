package com.example.internship_project

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    MaterialTheme {
        val apiService = remember { ApiService() }
        val scope = rememberCoroutineScope()
        var activities by remember { mutableStateOf<List<Activity>>(emptyList()) }
        var staffList by remember { mutableStateOf<List<String>>(emptyList()) }
        var statusList by remember { mutableStateOf<List<String>>(emptyList()) }
        var isLoading by remember { mutableStateOf(true) }
        var errorMessage by remember { mutableStateOf<String?>(null) }

        // Filter States
        var searchQuery by remember { mutableStateOf("") }
        var selectedStatus by remember { mutableStateOf("All") }
        var selectedStaff by remember { mutableStateOf("All") }

        var showDialog by remember { mutableStateOf(false) }
        var editingActivity by remember { mutableStateOf<Activity?>(null) }

        fun refresh() {
            scope.launch {
                isLoading = true
                try {
                    val result = apiService.getActivities()
                    activities = result
                    staffList = apiService.getStaff()
                    statusList = apiService.getStatusList()
                    errorMessage = null
                } catch (e: Exception) {
                    errorMessage = e.message ?: "Failed to fetch data"
                } finally {
                    isLoading = false
                }
            }
        }

        LaunchedEffect(Unit) {
            refresh()
        }

        val filteredActivities = activities.filter { activity ->
            val matchesSearch = activity.description.contains(searchQuery, ignoreCase = true) || 
                              activity.actionNumber.contains(searchQuery, ignoreCase = true)
            val matchesStatus = selectedStatus == "All" || activity.actionStatus.equals(selectedStatus, ignoreCase = true)
            val matchesStaff = selectedStaff == "All" || activity.assignedTo.equals(selectedStaff, ignoreCase = true)
            
            matchesSearch && matchesStatus && matchesStaff
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Bank Actions Dashboard", fontWeight = FontWeight.ExtraBold) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = {
                        editingActivity = null
                        showDialog = true
                    },
                    icon = { Icon(Icons.Default.Add, null) },
                    text = { Text("New Action") }
                )
            }
        ) { padding ->
            Surface(
                modifier = Modifier.fillMaxSize().padding(padding),
                color = MaterialTheme.colorScheme.surface
            ) {
                if (isLoading && activities.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (errorMessage != null) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                            Text(text = errorMessage!!, color = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.height(16.dp))
                            Button(onClick = { refresh() }) { Text("Retry") }
                        }
                    }
                } else {
                    // Main Layout: Persistent Dashboard + Filter Bar + Scrollable List
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (activities.isNotEmpty()) {
                            ActivityDashboard(activities, statusList)
                        }

                        FilterBar(
                            searchQuery = searchQuery,
                            onSearchChange = { searchQuery = it },
                            selectedStatus = selectedStatus,
                            onStatusChange = { selectedStatus = it },
                            selectedStaff = selectedStaff,
                            onStaffChange = { selectedStaff = it },
                            statusOptions = listOf("All") + statusList.ifEmpty { listOf("assigned", "in progress", "finished") },
                            staffOptions = listOf("All") + staffList,
                            onReset = {
                                searchQuery = ""
                                selectedStatus = "All"
                                selectedStaff = "All"
                            }
                        )

                        if (filteredActivities.isEmpty()) {
                            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (activities.isEmpty()) "No actions found." else "No matches found for filters.",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(filteredActivities) { activity ->
                                    ActivityItem(
                                        activity = activity,
                                        onEdit = {
                                            editingActivity = it
                                            showDialog = true
                                        },
                                        onDelete = {
                                            scope.launch {
                                                try {
                                                    apiService.deleteActivity(activity.actionNumber)
                                                    refresh()
                                                } catch (_: Exception) {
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
        }

        if (showDialog) {
            ActivityDialog(
                activity = editingActivity,
                staffList = staffList,
                statusList = statusList,
                onDismiss = { showDialog = false },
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
                            }
                            refresh()
                            showDialog = false
                        } catch (_: Exception) {
                            refresh()
                        }
                    }
                }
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
    statusOptions: List<String>,
    staffOptions: List<String>,
    onReset: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Search Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.weight(1.5f),
                placeholder = { Text("Search actions...", fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Search, null, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Color.Transparent)
            )

            // Status Filter Dropdown
            FilterDropdown(
                label = "Status",
                selected = selectedStatus,
                options = statusOptions,
                onSelect = onStatusChange,
                modifier = Modifier.weight(1f)
            )

            // Staff Filter Dropdown
            FilterDropdown(
                label = "Owner",
                selected = selectedStaff,
                options = staffOptions,
                onSelect = onStaffChange,
                modifier = Modifier.weight(1f)
            )

            // Reset Button
            IconButton(
                onClick = onReset,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Reset Filters",
                    tint = MaterialTheme.colorScheme.primary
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
            label = { Text(label, fontSize = 10.sp) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(),
            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp),
            shape = RoundedCornerShape(8.dp),
            singleLine = true
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, fontSize = 12.sp) },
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
fun ActivityDashboard(activities: List<Activity>, statusList: List<String>) {
    val total = activities.size
    
    Surface(
        tonalElevation = 8.dp,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val displayStatuses = statusList.ifEmpty { listOf("assigned", "in progress", "finished") }
                
                displayStatuses.forEach { status ->
                    val count = activities.count { it.actionStatus.equals(status, ignoreCase = true) }
                    val percentage = if (total > 0) (count.toFloat() / total.toFloat() * 100).toInt() else 0
                    
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$percentage%",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = getStatusColor(status)
                        )
                        Text(
                            text = status.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                VerticalDivider(modifier = Modifier.height(32.dp).padding(horizontal = 8.dp))

                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(0.8f)) {
                    Text(
                        text = total.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "TOTAL",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun ActivityItem(
    activity: Activity,
    onEdit: (Activity) -> Unit,
    onDelete: (Activity) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    val rotationState by animateFloatAsState(targetValue = if (isExpanded) 180f else 0f)
    val statusColor = getStatusColor(activity.actionStatus)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { isExpanded = !isExpanded },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isExpanded) 
                MaterialTheme.colorScheme.surfaceVariant 
            else 
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        )
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Max)) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(6.dp)
                    .background(statusColor)
            )

            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(width = 12.dp, height = 4.dp)
                                    .clip(CircleShape)
                                    .background(statusColor)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = activity.actionNumber,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = activity.description,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 20.sp,
                            maxLines = if (isExpanded) Int.MAX_VALUE else 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onEdit(activity) }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Edit, "Edit", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = { onDelete(activity) }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                        }
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Expand",
                            modifier = Modifier.rotate(rotationState).size(24.dp)
                        )
                    }
                }

                AnimatedVisibility(visible = isExpanded) {
                    Column(modifier = Modifier.padding(top = 12.dp)) {
                        val rateInt = activity.completionRate.replace("%", "").toIntOrNull() ?: 0
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LinearProgressIndicator(
                                progress = { (rateInt / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier.weight(1f).height(6.dp).clip(CircleShape),
                                color = if (rateInt >= 100) Color(0xFF43A047) else MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = activity.completionRate,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            InfoLabel(Icons.Default.Star, "Status: ${activity.actionStatus.uppercase()}", statusColor)
                            InfoLabel(Icons.Default.Person, "Assigned to: ${activity.assignedTo}")
                            InfoLabel(Icons.Default.Info, "Channel: ${activity.channel} (${activity.subChannel})")
                            InfoLabel(Icons.AutoMirrored.Filled.List, "Category: ${activity.category} > ${activity.subCategory}")
                            InfoLabel(Icons.Default.DateRange, "Target Date: ${activity.targetDate}")
                        }

                        if (activity.actionResponse.isNotEmpty()) {
                            HorizontalDivider(Modifier.padding(vertical = 12.dp))
                            Text(
                                text = "ACTION RESPONSE",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = activity.actionResponse,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

fun getStatusColor(status: String): Color {
    return when (status.lowercase()) {
        "finished" -> Color(0xFF43A047)
        "in progress" -> Color(0xFF1976D2)
        "assigned" -> Color(0xFFFFA000)
        else -> Color.Gray
    }
}

@Composable
fun InfoLabel(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, color: Color = MaterialTheme.colorScheme.outline) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, modifier = Modifier.size(12.dp), tint = color)
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = color)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityDialog(
    activity: Activity?,
    staffList: List<String>,
    statusList: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (Activity) -> Unit
) {
    var descState by remember { mutableStateOf(activity?.description ?: "") }
    var assignedToState by remember { mutableStateOf(activity?.assignedTo ?: staffList.firstOrNull().orEmpty()) }
    var channelState by remember { mutableStateOf(activity?.channel ?: "") }
    var subChannelState by remember { mutableStateOf(activity?.subChannel ?: "") }
    var categoryState by remember { mutableStateOf(activity?.category ?: "") }
    var subCategoryState by remember { mutableStateOf(activity?.subCategory ?: "") }
    var subCategory2State by remember { mutableStateOf(activity?.subCategory2 ?: "") }
    var completionRateState by remember { mutableStateOf(activity?.completionRate ?: "0%") }
    var statusState by remember { mutableStateOf(activity?.actionStatus ?: statusList.firstOrNull().orEmpty()) }
    var targetDateState by remember { mutableStateOf(activity?.targetDate ?: "") }
    var actionResponseState by remember { mutableStateOf(activity?.actionResponse ?: "") }

    var staffExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { onDismiss() },
        title = { Text(if (activity == null) "New Action Plan" else "Modify Action Profile", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 500.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Core Information", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                OutlinedTextField(
                    value = descState,
                    onValueChange = { descState = it },
                    label = { Text("Task Description") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Info, null) }
                )
                
                ExposedDropdownMenuBox(expanded = staffExpanded, onExpandedChange = { staffExpanded = it }) {
                    OutlinedTextField(
                        value = assignedToState, onValueChange = {}, readOnly = true,
                        label = { Text("Lead Responsible") },
                        leadingIcon = { Icon(Icons.Default.Person, null) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = staffExpanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = staffExpanded, onDismissRequest = { staffExpanded = false }) {
                        staffList.forEach { staff ->
                            DropdownMenuItem(text = { Text(staff) }, onClick = { assignedToState = staff; staffExpanded = false })
                        }
                    }
                }

                ExposedDropdownMenuBox(expanded = statusExpanded, onExpandedChange = { statusExpanded = it }) {
                    OutlinedTextField(
                        value = statusState, onValueChange = {}, readOnly = true,
                        label = { Text("Action Status") },
                        leadingIcon = { Icon(Icons.Default.Star, null) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = statusExpanded, onDismissRequest = { statusExpanded = false }) {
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
                                        completionRateState = "0%"
                                    }
                                }
                            )
                        }
                    }
                }

                Text("Service Channel", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = channelState, onValueChange = { channelState = it }, label = { Text("Channel") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = subChannelState, onValueChange = { subChannelState = it }, label = { Text("Sub-Channel") }, modifier = Modifier.weight(1f))
                }

                Text("Categorization", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                OutlinedTextField(value = categoryState, onValueChange = { categoryState = it }, label = { Text("Category") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subCategoryState, onValueChange = { subCategoryState = it }, label = { Text("Sub-Category") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subCategory2State, onValueChange = { subCategory2State = it }, label = { Text("Sub-Category 2") }, modifier = Modifier.fillMaxWidth())

                Text("Timeline & Feedback", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = completionRateState, onValueChange = { completionRateState = it }, label = { Text("Progress (%)") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = targetDateState, onValueChange = { targetDateState = it }, label = { Text("Target Date") }, leadingIcon = { Icon(Icons.Default.DateRange, null) }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(
                    value = actionResponseState,
                    onValueChange = { actionResponseState = it },
                    label = { Text("Action Response") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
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
                        targetDate = targetDateState,
                        actionResponse = actionResponseState
                    )
                )
            }) {
                Text("Confirm Changes")
            }
        },
        dismissButton = { TextButton(onClick = { onDismiss() }) { Text("Cancel") } }
    )
}
