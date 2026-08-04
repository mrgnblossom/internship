package com.example.internship_project

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
                when {
                    isLoading && activities.isEmpty() -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    errorMessage != null -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                                Text(text = errorMessage!!, color = MaterialTheme.colorScheme.error)
                                Spacer(Modifier.height(16.dp))
                                Button(onClick = { refresh() }) { Text("Retry") }
                            }
                        }
                    }
                    activities.isEmpty() -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No actions found. Create one to get started!", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(activities) { activity ->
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
fun ActivityItem(
    activity: Activity,
    onEdit: (Activity) -> Unit,
    onDelete: (Activity) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    val rotationState by animateFloatAsState(targetValue = if (isExpanded) 180f else 0f)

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
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Always Visible
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activity.actionNumber,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = activity.description,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 22.sp,
                        maxLines = if (isExpanded) Int.MAX_VALUE else 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onEdit(activity) }) {
                        Icon(Icons.Default.Edit, "Edit", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { onDelete(activity) }) {
                        Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Expand",
                        modifier = Modifier.rotate(rotationState)
                    )
                }
            }

            // Expanded Details
            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 16.dp)) {
                    // Progress Section
                    val rateInt = activity.completionRate.replace("%", "").toIntOrNull() ?: 0
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LinearProgressIndicator(
                            progress = { (rateInt / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier.weight(1f).height(8.dp).clip(CircleShape),
                            color = if (rateInt >= 100) Color(0xFF43A047) else MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = activity.completionRate,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        InfoLabel(Icons.Default.Star, "Status: ${activity.actionStatus.uppercase()}")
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

@Composable
fun InfoLabel(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.outline)
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.outline)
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
    var assignedToState by remember { mutableStateOf(activity?.assignedTo ?: if (staffList.isNotEmpty()) staffList[0] else "") }
    var channelState by remember { mutableStateOf(activity?.channel ?: "") }
    var subChannelState by remember { mutableStateOf(activity?.subChannel ?: "") }
    var categoryState by remember { mutableStateOf(activity?.category ?: "") }
    var subCategoryState by remember { mutableStateOf(activity?.subCategory ?: "") }
    var subCategory2State by remember { mutableStateOf(activity?.subCategory2 ?: "") }
    var completionRateState by remember { mutableStateOf(activity?.completionRate ?: "0%") }
    var statusState by remember { mutableStateOf(activity?.actionStatus ?: if (statusList.isNotEmpty()) statusList[0] else "assigned") }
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
                        statusList.forEach { status ->
                            DropdownMenuItem(text = { Text(status) }, onClick = { statusState = status; statusExpanded = false })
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
