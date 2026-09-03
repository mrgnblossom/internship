package com.example.internship_project

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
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
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.decodeToImageBitmap

private val MutedBlue = Color(0xFF5F7D95)
private val DarkBlueGray = Color(0xFF2C3E50)
private val SoftGray = Color(0xFFF5F7F9)
private val BorderGray = Color(0xFFE0E6E9)

@Composable
fun LoginScreen(users: List<User>, onLoginSuccess: (User) -> Unit, onProceedAsGuest: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Row(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Left Side Color Panel
        Box(
            modifier = Modifier
                .weight(1.5f)
                .fillMaxHeight()
                .background(MutedBlue)
        )

        // Right Side Login Form
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "DashBoard Login",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkBlueGray,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(48.dp))

                val textFieldColors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = SoftGray,
                    focusedContainerColor = SoftGray,
                    unfocusedBorderColor = BorderGray,
                    focusedBorderColor = MutedBlue,
                    cursorColor = DarkBlueGray
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; error = null },
                    placeholder = { Text("Email address", color = Color.Gray) },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(20.dp), tint = MutedBlue) },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = textFieldColors,
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; error = null },
                    placeholder = { Text("Password", color = Color.Gray) },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(20.dp), tint = MutedBlue) },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = textFieldColors,
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )

                if (error != null) {
                    Text(
                        text = error!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(40.dp))

                Button(
                    onClick = {
                        val trimmedEmail = email.trim()
                        val trimmedPass = password.trim()
                        val user = users.find {
                            it.mailAddress.trim().equals(trimmedEmail, ignoreCase = true) &&
                            it.password.trim() == trimmedPass
                        }
                        if (user != null) onLoginSuccess(user) else error = "Invalid email address or password"
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MutedBlue),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                ) {
                    Text("Log In", fontWeight = FontWeight.ExtraBold, color = Color.White)
                }

                Spacer(modifier = Modifier.height(32.dp))
                
                HorizontalDivider(modifier = Modifier.fillMaxWidth(), thickness = 1.dp, color = BorderGray.copy(alpha = 0.5f))
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    "Continue without credentials",
                    modifier = Modifier.clickable { onProceedAsGuest() },
                    style = MaterialTheme.typography.bodySmall.copy(textDecoration = TextDecoration.Underline),
                    color = MutedBlue,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

data class DashboardSegment(
    val label: String,
    val count: Int,
    val percentage: Int,
    val color: Color,
    val onClick: () -> Unit
)

@Composable
fun DonutChart(
    percentage: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(contentAlignment = Alignment.Center, modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 24.dp.toPx()
            val radius = (size.minDimension / 2) - (strokeWidth / 2)

            // Background Circle
            drawCircle(
                color = color.copy(alpha = 0.1f),
                radius = radius,
                style = Stroke(width = strokeWidth)
            )

            // Progress Arc
            val sweepAngle = 360f * (percentage.toFloat() / 100f)
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(center.x - radius, center.y - radius),
                size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        
        Text(
            text = "$percentage%",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Black,
            color = DarkBlueGray
        )
    }
}

@Composable
fun RadialBarChart(
    segments: List<DashboardSegment>,
    modifier: Modifier = Modifier
) {
    Box(contentAlignment = Alignment.Center, modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 12.dp.toPx()
            val spacing = 8.dp.toPx()
            var currentRadius = (size.minDimension / 2) - strokeWidth

            segments.forEach { segment ->
                // Background track
                drawArc(
                    color = segment.color.copy(alpha = 0.1f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = androidx.compose.ui.geometry.Offset(center.x - currentRadius, center.y - currentRadius),
                    size = androidx.compose.ui.geometry.Size(currentRadius * 2, currentRadius * 2),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Progress arc
                val sweepAngle = 360f * (segment.percentage.toFloat() / 100f)
                if (sweepAngle > 0) {
                    drawArc(
                        color = segment.color,
                        startAngle = -90f,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        topLeft = androidx.compose.ui.geometry.Offset(center.x - currentRadius, center.y - currentRadius),
                        size = androidx.compose.ui.geometry.Size(currentRadius * 2, currentRadius * 2),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                currentRadius -= (strokeWidth + spacing)
            }
        }
    }
}

@Composable
fun DashboardLegend(
    segments: List<DashboardSegment>,
    showPercentages: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        segments.forEach { segment ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { segment.onClick() }
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(segment.color, CircleShape)
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = segment.label,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = if (showPercentages) "${segment.percentage}%" else "${segment.count}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = DarkBlueGray
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ActivityDashboard(
    activities: List<Activity>,
    statusList: List<Status>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedStatus: String,
    onStatusChange: (String) -> Unit,
    selectedStaffList: List<String>,
    onStaffToggle: (String) -> Unit,
    selectedPriority: String,
    onPriorityChange: (String) -> Unit,
    selectedChannel: String,
    onChannelChange: (String) -> Unit,
    selectedSubChannel: String,
    onSubChannelChange: (String) -> Unit,
    selectedCategory: String,
    onCategoryChange: (String) -> Unit,
    selectedSubCategory: String,
    onSubCategoryChange: (String) -> Unit,
    selectedSubCategory2: String,
    onSubCategory2Change: (String) -> Unit,
    selectedStartDate: Long?,
    selectedEndDate: Long?,
    filterActionId: String,
    onActionIdChange: (String) -> Unit,
    filterCompletionRate: String,
    onCompletionRateChange: (String) -> Unit,
    selectedAssignedByList: List<String>,
    onAssignedByToggle: (String) -> Unit,
    showPercentages: Boolean,
    onTogglePercentages: (Boolean) -> Unit,
    showMyActionsOnly: Boolean,
    onMyActionsOnlyChange: (Boolean) -> Unit,
    showAssignedByMeOnly: Boolean,
    onAssignedByMeOnlyChange: (Boolean) -> Unit,
    onResetFilters: () -> Unit,
    onShowFilterScreen: () -> Unit,
    onExport: () -> Unit
) {
    val total = activities.size
    val effectiveStatusList = statusList.ifEmpty {
        listOf(Status(1, "assigned"), Status(2, "in progress"), Status(3, "finished"), Status(4, "cancelled"))
    }

    val segments = effectiveStatusList.map { status ->
        val count = activities.count { it.actionStatus == status.id }
        val percentage = if (total > 0) (count * 100) / total else 0
        DashboardSegment(
            label = status.name.uppercase(),
            count = count,
            percentage = percentage,
            color = Utils.getStatusColor(status.name),
            onClick = { onStatusChange(status.name) }
        )
    }

    Surface(
        color = Color.White,
        modifier = Modifier.fillMaxWidth().graphicsLayer(shadowElevation = 1f)
    ) {
        Column(modifier = Modifier.padding(32.dp)) {
            // Header Row: Title and Total
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Project Summary",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = DarkBlueGray
                    )
                    Text(
                        text = "Total Actions: $total",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (showPercentages) "Showing %" else "Showing Counts",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedBlue,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = showPercentages,
                        onCheckedChange = onTogglePercentages,
                        scale = 0.8f
                    )
                }
            }

            Spacer(Modifier.height(32.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                // Visualization Group
                DashboardLegend(
                    segments = segments,
                    showPercentages = showPercentages
                )

                Spacer(Modifier.width(40.dp))

                RadialBarChart(
                    segments = segments,
                    modifier = Modifier.size(260.dp).padding(8.dp)
                )

                Spacer(Modifier.width(48.dp))

                // Filters & Chips Group
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onShowFilterScreen() }
                        ) {
                            Text(
                                "Filters",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = DarkBlueGray
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.Default.Add, contentDescription = "Add Filter", tint = DarkBlueGray)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onResetFilters) {
                                Icon(Icons.Default.Refresh, contentDescription = "Reset Filters", tint = MutedBlue)
                            }
                            IconButton(onClick = onExport) {
                                Icon(Icons.Default.Share, contentDescription = "Export Records", tint = Color(0xFF27AE60))
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        placeholder = { Text("Search actions...", style = MaterialTheme.typography.bodyMedium) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(20.dp)) },
                        shape = RoundedCornerShape(26.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SoftGray,
                            unfocusedContainerColor = SoftGray,
                            unfocusedBorderColor = BorderGray,
                            focusedBorderColor = MutedBlue
                        ),
                        singleLine = true
                    )

                    Spacer(Modifier.height(16.dp))

                    // Active Filter Chips Container
                    Surface(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp),
                        color = SoftGray,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderGray)
                    ) {
                        FlowRow(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (selectedStatus != "All") {
                                FilterChipItem("Status: $selectedStatus") { onStatusChange("All") }
                            }
                            if (selectedPriority != "All") {
                                FilterChipItem("Priority: $selectedPriority") { onPriorityChange("All") }
                            }
                            selectedStaffList.forEach { staff ->
                                FilterChipItem("Staff: $staff") { onStaffToggle(staff) }
                            }
                            if (filterActionId.isNotEmpty()) {
                                FilterChipItem("ID: $filterActionId") { onActionIdChange("") }
                            }
                            if (filterCompletionRate.isNotEmpty()) {
                                FilterChipItem("Rate: $filterCompletionRate%") { onCompletionRateChange("") }
                            }
                            if (selectedChannel != "All") {
                                FilterChipItem("Channel: $selectedChannel") { onChannelChange("All") }
                            }
                            if (selectedSubChannel != "All") {
                                FilterChipItem("Sub-Channel: $selectedSubChannel") { onSubChannelChange("All") }
                            }
                            if (selectedCategory != "All") {
                                FilterChipItem("Category: $selectedCategory") { onCategoryChange("All") }
                            }
                            if (selectedSubCategory != "All") {
                                FilterChipItem("Sub-Category: $selectedSubCategory") { onSubCategoryChange("All") }
                            }
                            if (selectedSubCategory2 != "All") {
                                FilterChipItem("2nd Sub-Category: $selectedSubCategory2") { onSubCategory2Change("All") }
                            }
                            selectedAssignedByList.forEach { assignedBy ->
                                FilterChipItem("Assigned By: $assignedBy") { onAssignedByToggle(assignedBy) }
                            }
                            if (showMyActionsOnly) {
                                FilterChipItem("My Actions Only") { onMyActionsOnlyChange(false) }
                            }
                            if (showAssignedByMeOnly) {
                                FilterChipItem("Assigned By Me Only") { onAssignedByMeOnlyChange(false) }
                            }
                            if (selectedStartDate != null || selectedEndDate != null) {
                                val dateLabel = if (selectedStartDate != null && selectedEndDate != null) {
                                    "Date: ${Utils.formatDate(selectedStartDate)} - ${Utils.formatDate(selectedEndDate)}"
                                } else if (selectedStartDate != null) {
                                    "From: ${Utils.formatDate(selectedStartDate)}"
                                } else {
                                    "To: ${Utils.formatDate(selectedEndDate!!)}"
                                }
                                FilterChipItem(dateLabel) { 
                                    onResetFilters() 
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FilterChipItem(label: String, onRemove: () -> Unit) {
    Surface(
        color = MutedBlue.copy(alpha = 0.1f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MutedBlue.copy(alpha = 0.2f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MutedBlue,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Remove",
                tint = MutedBlue,
                modifier = Modifier
                    .size(16.dp)
                    .clickable { onRemove() }
            )
        }
    }
}

@Composable
fun FilterDropdown(label: String, selected: String, options: List<String>, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = DarkBlueGray)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("$label: $selected", fontSize = 12.sp)
                Icon(Icons.Default.ArrowDropDown, null)
            }
        }
        DropdownMenu(
            expanded = expanded, 
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Color.White),
            containerColor = Color.White
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, fontSize = 13.sp, color = DarkBlueGray) }, 
                    onClick = { onSelect(option); expanded = false }
                )
            }
        }
    }
}

@Composable
fun FilterDropdownSearchable(label: String, selected: String, options: List<String>, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    val filteredOptions = options.filter { it.contains(searchText, ignoreCase = true) }

    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = DarkBlueGray)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("$label: $selected", fontSize = 12.sp)
                Icon(Icons.Default.ArrowDropDown, null)
            }
        }
        DropdownMenu(
            expanded = expanded, 
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Color.White),
            containerColor = Color.White
        ) {
            Column(modifier = Modifier.width(200.dp).padding(8.dp)) {
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    placeholder = { Text("Search...", style = MaterialTheme.typography.bodyMedium) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SoftGray,
                        unfocusedContainerColor = SoftGray,
                        unfocusedBorderColor = BorderGray,
                        focusedBorderColor = MutedBlue
                    )
                )
                Spacer(Modifier.height(8.dp))
                if (filteredOptions.isEmpty()) {
                    DropdownMenuItem(text = { Text("No matches", fontSize = 12.sp, color = Color.Gray) }, onClick = {})
                } else {
                    filteredOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option, fontSize = 12.sp, color = DarkBlueGray) },
                            onClick = {
                                onSelect(option)
                                expanded = false
                                searchText = ""
                            }
                        )
                    }
                }
            }
        }
    }
}
@Composable
fun FormDropdownSearchable(
    label: String,
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Select...",
    icon: ImageVector? = null,
    error: String? = null
) {
    var expanded by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    val filteredOptions = options.filter { it.contains(searchText, ignoreCase = true) }

    Column(modifier = modifier) {
        if (label.isNotBlank()) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = DarkBlueGray, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(bottom = 4.dp))
        }
        Box {
            OutlinedTextField(
                value = selected,
                onValueChange = {},
                modifier = Modifier.fillMaxWidth().height(56.dp).clickable { expanded = true },
                placeholder = { Text(placeholder, color = Color.Gray.copy(alpha = 0.7f)) },
                leadingIcon = icon?.let { { Icon(it, null, modifier = Modifier.size(18.dp), tint = MutedBlue) } },
                trailingIcon = { Icon(Icons.Default.ArrowDropDown, null, modifier = Modifier.clickable { expanded = true }) },
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MutedBlue, focusedLabelColor = MutedBlue, unfocusedTextColor = DarkBlueGray, focusedTextColor = DarkBlueGray),
                readOnly = true,
                enabled = false,
                isError = error != null
            )
            Box(modifier = Modifier.matchParentSize().clickable { expanded = true })
            
            DropdownMenu(
                expanded = expanded, 
                onDismissRequest = { expanded = false },
                modifier = Modifier.width(300.dp).heightIn(max = 400.dp).background(Color.White),
                containerColor = Color.White
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    OutlinedTextField(
                        value = searchText,
                        onValueChange = { searchText = it },
                        placeholder = { Text("Search...", style = MaterialTheme.typography.bodyMedium) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SoftGray,
                            unfocusedContainerColor = SoftGray,
                            unfocusedBorderColor = BorderGray,
                            focusedBorderColor = MutedBlue
                        )
                    )
                    Spacer(Modifier.height(8.dp))
                    if (filteredOptions.isEmpty()) {
                        DropdownMenuItem(text = { Text("No matches", fontSize = 12.sp, color = Color.Gray) }, onClick = {})
                    } else {
                        filteredOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option, fontSize = 13.sp, color = DarkBlueGray) },
                                onClick = {
                                    onSelect(option)
                                    expanded = false
                                    searchText = ""
                                }
                            )
                        }
                    }
                }
            }
        }
        if (error != null) {
            Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

@Composable
fun DetailItem(label: String, value: String, icon: ImageVector, iconColor: Color = MutedBlue, modifier: Modifier = Modifier) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier.padding(vertical = 2.dp)) {
        Surface(color = iconColor.copy(alpha = 0.1f), shape = CircleShape, modifier = Modifier.size(28.dp)) {
            Icon(icon, null, modifier = Modifier.padding(6.dp), tint = iconColor)
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = DarkBlueGray, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.5.sp, fontSize = 9.sp)
            Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = DarkBlueGray)
        }
    }
}

@Composable
fun SectionHeading(title: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.labelSmall, color = DarkBlueGray, fontWeight = FontWeight.Black, letterSpacing = 0.5.sp)
        Spacer(Modifier.width(10.dp))
        HorizontalDivider(modifier = Modifier.weight(1f), color = BorderGray.copy(alpha = 0.5f))
    }
}

@Composable
fun ActivityDetailScreen(
    activity: Activity?,
    staffList: List<Staff>,
    statusList: List<Status>,
    channelList: List<Channel>,
    subChannelList: List<SubChannel>,
    categoryList: List<Category>,
    subCategoryList: List<SubCategory>,
    subCategory2List: List<SubCategory2>,
    currentUser: User?,
    onUpdateStaffProgress: (String, Int, String) -> Unit,
    onAddAttachment: (String) -> Unit,
    onOpenAttachment: (Attachment) -> Unit,
    onEdit: (Activity) -> Unit,
    onViewHistory: (String) -> Unit
) {
    if (activity == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Record not found", color = Color.Gray)
        }
        return
    }

    val currentStaffId = currentUser?.staffId?.trim() ?: ""
    val isCreator = currentStaffId.isNotEmpty() && currentStaffId.equals(activity.assignedById.trim(), ignoreCase = true)
    val isAssigneeOfAction = activity.assignedTo.any { it.equals(currentStaffId, ignoreCase = true) }
    
    var responseText by remember(activity.actionNumber) { mutableStateOf("") }
    var showProgressEditDialogForId by remember { mutableStateOf<String?>(null) }
    
    // We track pending progress updates locally until "Update" is clicked
    val pendingProgressMap = remember(activity.actionNumber) { mutableStateMapOf<String, Int>() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Surface(
            color = Color.White,
            modifier = Modifier.fillMaxWidth().graphicsLayer(shadowElevation = 1f)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = activity.actionNumber,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = DarkBlueGray
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = { onViewHistory(activity.actionNumber) },
                        colors = ButtonDefaults.buttonColors(containerColor = MutedBlue.copy(alpha = 0.1f), contentColor = MutedBlue),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.List, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("View History", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    
                    Spacer(Modifier.width(12.dp))

                    Button(
                        onClick = { onEdit(activity) },
                        colors = ButtonDefaults.buttonColors(containerColor = MutedBlue),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Icon(Icons.Default.Edit, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Edit Record", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Main Content Area
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Top Section: Overall vs Personal
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().graphicsLayer(shadowElevation = 1f)
            ) {
                Row(
                    modifier = Modifier.padding(32.dp),
                    horizontalArrangement = Arrangement.spacedBy(48.dp)
                ) {
                    // Left: Completion Overall / Personal
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            if (isAssigneeOfAction && !isCreator) "Completion Personal :" else "Completion Overall :", 
                            style = MaterialTheme.typography.titleLarge, 
                            fontWeight = FontWeight.Bold,
                            color = DarkBlueGray,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        Spacer(Modifier.height(32.dp))
                        
                        val overallPercentage = activity.completionRate.replace("%", "").toIntOrNull() ?: 0
                        val personalPercentage = activity.staffProgress[currentStaffId] ?: 0
                        val displayPercentage = if (isAssigneeOfAction && !isCreator) personalPercentage else overallPercentage

                        DonutChart(
                            percentage = displayPercentage,
                            color = Utils.getStatusColor(activity.getStatusName(statusList)),
                            modifier = Modifier.size(180.dp)
                        )
                    }

                    // Right: Completion Personal + Response
                    Column(
                        modifier = Modifier.weight(1.5f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            "Completion Personal :", 
                            style = MaterialTheme.typography.titleLarge, 
                            fontWeight = FontWeight.Bold,
                            color = DarkBlueGray
                        )

                        val visibleAssignees = if (isAssigneeOfAction && !isCreator) {
                            activity.assignedTo.filter { it.equals(currentStaffId, ignoreCase = true) }
                        } else {
                            activity.assignedTo
                        }

                        visibleAssignees.forEach { staffId ->
                            val staffName = staffList.find { it.id.trim().equals(staffId, ignoreCase = true) }?.fullName ?: staffId
                            val currentProgress = activity.staffProgress[staffId] ?: 0
                            val displayProgress = pendingProgressMap[staffId] ?: currentProgress
                            val isMe = staffId.equals(currentStaffId, ignoreCase = true) && isAssigneeOfAction

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "$staffName : %$displayProgress",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (isMe) FontWeight.Bold else FontWeight.Normal,
                                    color = DarkBlueGray
                                )
                                if (isMe) {
                                    Spacer(Modifier.width(8.dp))
                                    IconButton(onClick = { showProgressEditDialogForId = staffId }, modifier = Modifier.size(24.dp)) {
                                        Icon(Icons.Default.Edit, "Edit Progress", modifier = Modifier.size(16.dp), tint = MutedBlue)
                                    }
                                }
                            }
                        }

                        if (isAssigneeOfAction) {
                            Spacer(Modifier.height(8.dp))

                            Text(
                                "Action Response :", 
                                style = MaterialTheme.typography.titleLarge, 
                                fontWeight = FontWeight.Bold,
                                color = DarkBlueGray
                            )
                            
                            OutlinedTextField(
                                value = responseText,
                                onValueChange = { responseText = it },
                                modifier = Modifier.fillMaxWidth().height(120.dp),
                                placeholder = { Text("Enter your response here...", color = Color.Gray.copy(alpha = 0.7f)) },
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = SoftGray,
                                    unfocusedContainerColor = SoftGray,
                                    unfocusedBorderColor = BorderGray,
                                    focusedBorderColor = MutedBlue,
                                    unfocusedTextColor = DarkBlueGray,
                                    focusedTextColor = DarkBlueGray
                                ),
                                enabled = true
                            )

                            Button(
                                onClick = {
                                    val myProgress = pendingProgressMap[currentStaffId] ?: activity.staffProgress[currentStaffId] ?: 0
                                    onUpdateStaffProgress(currentStaffId, myProgress, responseText)
                                    responseText = ""
                                    pendingProgressMap.remove(currentStaffId)
                                },
                                enabled = true,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MutedBlue, 
                                    contentColor = Color.White,
                                    disabledContainerColor = MutedBlue.copy(alpha = 0.5f),
                                    disabledContentColor = Color.White.copy(alpha = 0.5f)
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.width(140.dp).align(Alignment.Start).height(40.dp)
                            ) {
                                Text("Update", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }

            // Middle Section: Action Details
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().graphicsLayer(shadowElevation = 1f)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        "Action Details", 
                        style = MaterialTheme.typography.titleLarge, 
                        fontWeight = FontWeight.Bold,
                        color = DarkBlueGray
                    )
                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(color = BorderGray.copy(alpha = 0.5f))
                    Spacer(Modifier.height(16.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            DetailRow("channel", channelList.find { it.id == activity.channel }?.name ?: "N/A")
                            DetailRow("sub-channel", subChannelList.find { it.id == activity.subChannel }?.name ?: "N/A")
                            DetailRow("category", categoryList.find { it.id == activity.category }?.name ?: "N/A")
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            val resolvedAssignedByName = activity.assignedByName.ifBlank { 
                                staffList.find { it.id.trim().equals(activity.assignedById.trim(), ignoreCase = true) }?.fullName ?: activity.assignedById.ifBlank { "N/A" }
                            }.let { if (it.equals("Anonymous", ignoreCase = true)) "N/A" else it }
                            
                            DetailRow("assigned by", resolvedAssignedByName)
                            DetailRow("target date", activity.targetDate.ifBlank { "N/A" })
                            DetailRow("sub-category", subCategoryList.find { it.id == activity.subCategory }?.name ?: "N/A")
                            DetailRow("sub-category 2", subCategory2List.find { it.id == activity.subCategory2 }?.name ?: "N/A")
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                    Text("Description", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkBlueGray)
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = SoftGray,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = activity.description,
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                            color = DarkBlueGray
                        )
                    }
                }
            }


            // Files Section
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Uploaded Files :", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkBlueGray)
                    
                    Button(
                        onClick = { onAddAttachment(activity.actionNumber) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MutedBlue,
                            disabledContainerColor = MutedBlue.copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(32.dp),
                        enabled = isAssigneeOfAction
                    ) {
                        Icon(Icons.Default.Add, null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add File", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                
                if (activity.attachments.isEmpty()) {
                    Text("No files uploaded", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                } else {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp).graphicsLayer(shadowElevation = 1f)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            activity.attachments.forEach { attachment ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenAttachment(attachment) }
                                        .padding(vertical = 4.dp)
                                ) {
                                    Icon(Icons.Default.Info, null, tint = MutedBlue, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = attachment.fileName,
                                        style = MaterialTheme.typography.bodySmall.copy(textDecoration = TextDecoration.Underline),
                                        color = MutedBlue
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showProgressEditDialogForId != null) {
        val staffId = showProgressEditDialogForId!!
        val currentVal = pendingProgressMap[staffId] ?: activity.staffProgress[staffId] ?: 0
        ProgressEditDialog(
            staffName = staffList.find { it.id.trim().equals(staffId, ignoreCase = true) }?.fullName ?: staffId,
            currentProgress = currentVal,
            onDismiss = { showProgressEditDialogForId = null },
            onConfirm = { newVal -> 
                pendingProgressMap[staffId] = newVal
                showProgressEditDialogForId = null
            }
        )
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$label :", 
            modifier = Modifier.width(130.dp),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = DarkBlueGray
        )
        Surface(
            color = SoftGray,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.weight(1f).height(36.dp),
            border = BorderStroke(1.dp, BorderGray.copy(alpha = 0.5f))
        ) {
            Box(contentAlignment = Alignment.CenterStart, modifier = Modifier.padding(horizontal = 12.dp)) {
                Text(text = value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = DarkBlueGray)
            }
        }
    }
}

@Composable
fun HistoryLogItem(
    record: ActionHistory,
    staffList: List<Staff>,
    currentUser: User?,
    activity: Activity?,
    showDescription: Boolean = false
) {
    // Visibility Logic: 
    // 1. If current user is the creator of the action -> See everything.
    // 2. If the update was made by the current user -> See own name.
    // 3. If the update was made by the action creator -> See creator's name.
    // 4. Otherwise -> Mask as "Other Assignee".
    
    val currentUserId = Utils.normalizeId(currentUser?.staffId ?: "")
    val actionCreatorId = Utils.normalizeId(activity?.assignedById ?: "")
    val normalizedUpdaterId = Utils.normalizeId(record.updatedBy)
    
    val isCurrentUserTheActionCreator = currentUserId.isNotEmpty() && currentUserId == actionCreatorId
    val isUpdateByCurrentUser = normalizedUpdaterId == currentUserId
    val isUpdateByActionCreator = normalizedUpdaterId == actionCreatorId

    // Robust name resolution
    val rawUpdatedBy = record.updatedBy.trim()
    val normalizedId = Utils.normalizeId(rawUpdatedBy)
    
    // 1. Try Staff List (most accurate)
    var updaterName = staffList.find { 
        Utils.normalizeId(it.id) == normalizedId || Utils.normalizeId(it.fullName) == normalizedId 
    }?.fullName

    // 2. Try Activity assignedById if match
    if (updaterName == null && activity != null && Utils.normalizeId(activity.assignedById) == normalizedId) {
        updaterName = activity.assignedByName
    }

    // 3. Try Activity assignedTo resolution
    if (updaterName == null && activity != null) {
        val ids = activity.assignedTo
        val names = activity.getAssignedToNames(staffList)
        val idx = ids.indexOfFirst { Utils.normalizeId(it) == normalizedId }
        if (idx != -1 && idx < names.size) {
            updaterName = names[idx]
        }
    }
    
    if (updaterName == null) {
        updaterName = rawUpdatedBy
    }

    val finalUpdaterName = if (isCurrentUserTheActionCreator || isUpdateByCurrentUser || isUpdateByActionCreator) {
        updaterName
    } else {
        "Other Assignee"
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SoftGray.copy(alpha = 0.5f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(record.actionId, fontWeight = FontWeight.Bold, color = MutedBlue, fontSize = 11.sp)
                Text(record.updatedAt, style = MaterialTheme.typography.labelSmall, color = Color.Gray, fontSize = 10.sp)
            }
            if (showDescription) {
                Spacer(Modifier.height(4.dp))
                Text(activity?.description ?: "Activity Description Not Found", style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis, color = DarkBlueGray)
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = MutedBlue.copy(alpha = 0.1f), shape = RoundedCornerShape(4.dp)) {
                    Text("Progress: ${record.completionRate}%", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = DarkBlueGray)
                }
                Spacer(Modifier.width(8.dp))
                Text("By: $finalUpdaterName", style = MaterialTheme.typography.labelSmall, color = DarkBlueGray, fontWeight = FontWeight.Medium)
            }
            
            if (record.actionResponse.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = record.actionResponse,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.DarkGray,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun ProgressEditDialog(
    staffName: String,
    currentProgress: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var progressText by remember { mutableStateOf(currentProgress.toString()) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Progress for $staffName") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column {
                    Text("Enter percentage (0-100):", style = MaterialTheme.typography.labelMedium)
                    OutlinedTextField(
                        value = progressText,
                        onValueChange = { if (it.length <= 3 && it.all { char -> char.isDigit() }) progressText = it },
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val p = progressText.toIntOrNull()?.coerceIn(0, 100) ?: 0
                onConfirm(p)
            }, colors = ButtonDefaults.buttonColors(containerColor = MutedBlue)) {
                Text("Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(12.dp)
    )
}

@Composable
fun DashboardTableHeader(modifier: Modifier = Modifier) {
    Surface(
        color = SoftGray,
        shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
        modifier = modifier.fillMaxWidth().height(44.dp),
        border = BorderStroke(1.dp, BorderGray)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("ID", modifier = Modifier.weight(0.08f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = DarkBlueGray)
            Text("DESCRIPTION", modifier = Modifier.weight(0.3f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = DarkBlueGray)
            Text("PRIORITY", modifier = Modifier.weight(0.1f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = DarkBlueGray)
            Text("STATUS", modifier = Modifier.weight(0.12f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = DarkBlueGray)
            Text("PROGRESS", modifier = Modifier.weight(0.1f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = DarkBlueGray)
            Text("TARGET DATE", modifier = Modifier.weight(0.15f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = DarkBlueGray)
            Text("ACTIONS", modifier = Modifier.weight(0.15f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = MutedBlue, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun ActivityItem(
    activity: Activity,
    staffList: List<Staff>,
    statusList: List<Status>,
    channelList: List<Channel>,
    subChannelList: List<SubChannel>,
    categoryList: List<Category>,
    subCategoryList: List<SubCategory>,
    currentUser: User?,
    isExpanded: Boolean,
    onToggleExpansion: () -> Unit,
    onDoubleTap: (Activity) -> Unit,
    onEdit: (Activity) -> Unit,
    onDelete: (Activity) -> Unit,
    onViewHistory: (String) -> Unit
) {
    val statusName = remember(activity.actionStatus, statusList) { activity.getStatusName(statusList) }
    val statusColor = Utils.getStatusColor(statusName)
    val priorityName = when(activity.priority) { 1 -> "High"; 3 -> "Low"; else -> "Medium" }
    val priorityColor = when(activity.priority) { 1 -> Color(0xFFE67E22); 3 -> Color(0xFF95A5A6); else -> MutedBlue }

    Surface(
        modifier = Modifier.fillMaxWidth().pointerInput(activity) {
            detectTapGestures(
                onTap = { onToggleExpansion() },
                onDoubleTap = { onDoubleTap(activity) }
            )
        },
        color = Color.White,
        border = BorderStroke(0.5.dp, BorderGray.copy(alpha = 0.5f))
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // ID Column
                Text(
                    activity.actionNumber,
                    modifier = Modifier.weight(0.08f),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MutedBlue
                )

                // Description Column
                Text(
                    activity.description,
                    modifier = Modifier.weight(0.3f),
                    style = MaterialTheme.typography.bodyMedium,
                    color = DarkBlueGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Priority Column
                Surface(
                    color = priorityColor.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.weight(0.1f).wrapContentWidth(Alignment.Start)
                ) {
                    Text(
                        priorityName,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = priorityColor,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Status Column
                Surface(
                    color = statusColor.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.weight(0.12f).wrapContentWidth(Alignment.Start)
                ) {
                    Text(
                        statusName.uppercase(),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Progress Column
                Text(
                    activity.completionRate,
                    modifier = Modifier.weight(0.1f),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MutedBlue
                )

                // Date Column
                Text(
                    activity.targetDate,
                    modifier = Modifier.weight(0.15f),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )

                // Actions Column
                Row(
                    modifier = Modifier.weight(0.15f),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { onViewHistory(activity.actionNumber) }, modifier = Modifier.size(28.dp)) { 
                        Icon(Icons.AutoMirrored.Filled.List, null, tint = MutedBlue, modifier = Modifier.size(18.dp)) 
                    }
                    IconButton(onClick = { onEdit(activity) }, modifier = Modifier.size(28.dp)) { 
                        Icon(Icons.Default.Edit, null, tint = MutedBlue, modifier = Modifier.size(18.dp)) 
                    }
                    IconButton(onClick = { onDelete(activity) }, modifier = Modifier.size(28.dp)) { 
                        Icon(Icons.Default.Delete, null, tint = Color(0xFFE74C3C), modifier = Modifier.size(18.dp)) 
                    }
                }
            }

            if (isExpanded) {
                Box(modifier = Modifier.fillMaxWidth().background(SoftGray.copy(alpha = 0.3f)).padding(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                            // Column 1
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                val isCreatorOfAction = currentUser?.staffId == activity.assignedById
                                val isAssigneeOfAction = activity.assignedTo.contains(currentUser?.staffId)
                                val filteredAssignedTo = if (isAssigneeOfAction && !isCreatorOfAction) {
                                    activity.assignedTo.filter { it == currentUser?.staffId }
                                } else {
                                    activity.assignedTo
                                }
                                val assignedToNames = filteredAssignedTo.resolveStaffNames(staffList).joinToString(", ")
                                DetailItem("Assigned To", assignedToNames.ifBlank { "Unassigned" }, Icons.Default.Person)
                                
                                val categoryName = categoryList.find { it.id == activity.category }?.name ?: "N/A"
                                DetailItem("Category", categoryName, Icons.AutoMirrored.Filled.List)

                                val subCategoryName = subCategoryList.find { it.id == activity.subCategory }?.name ?: "N/A"
                                DetailItem("Sub-Category", subCategoryName, Icons.AutoMirrored.Filled.List)
                            }

                            // Column 2
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                val resolvedAssignedByName = activity.assignedByName.ifBlank { 
                                    staffList.find { it.id.trim().equals(activity.assignedById.trim(), ignoreCase = true) }?.fullName ?: activity.assignedById.ifBlank { "Anonymous" }
                                }.let { if (it.equals("Anonymous", ignoreCase = true)) "System" else it }
                                
                                DetailItem("Assigned By", resolvedAssignedByName, Icons.Default.AccountCircle)
                                
                                val channelName = channelList.find { it.id == activity.channel }?.name ?: "N/A"
                                DetailItem("Channel", channelName, Icons.Default.Info)

                                val subChannelName = subChannelList.find { it.id == activity.subChannel }?.name ?: "N/A"
                                DetailItem("Sub-Channel", subChannelName, Icons.Default.Info)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AttachmentItem(attachment: Attachment, onClick: () -> Unit, onDelete: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        color = Color.White,
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)
    ) {
        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = MutedBlue.copy(alpha = 0.1f), shape = RoundedCornerShape(4.dp), modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.Info, null, modifier = Modifier.padding(6.dp), tint = MutedBlue)
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(attachment.fileName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = DarkBlueGray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${attachment.fileSize} • ${attachment.fileType.uppercase()}", style = MaterialTheme.typography.labelSmall, color = Color.Gray, fontSize = 9.sp)
                if (attachment.actionNumber.isNotEmpty()) {
                    Text("Related to: ${attachment.actionNumber}", style = MaterialTheme.typography.labelSmall, color = MutedBlue, fontSize = 8.sp)
                }
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) { Icon(Icons.Default.Delete, null, tint = Color(0xFFE74C3C).copy(alpha = 0.8f), modifier = Modifier.size(14.dp)) }
        }
    }
}

@Composable
fun AttachmentsScreen(
    activities: List<Activity>,
    onOpenAttachment: (Attachment) -> Unit,
    onDeleteAttachment: (String) -> Unit
) {
    val allAttachments = activities.flatMap { it.attachments }.distinctBy { it.attachmentId }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Global Attachments", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = DarkBlueGray)
        Text("Displaying all files associated with active records", style = MaterialTheme.typography.bodySmall, color = Color.Gray)

        Spacer(Modifier.height(16.dp))

        if (allAttachments.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Info, null, modifier = Modifier.size(48.dp), tint = Color.LightGray)
                    Spacer(Modifier.height(8.dp))
                    Text("No attachments found", color = Color.Gray)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(allAttachments) { attachment ->
                    AttachmentItem(
                        attachment = attachment,
                        onClick = { onOpenAttachment(attachment) },
                        onDelete = { onDeleteAttachment(attachment.attachmentId) }
                    )
                }
            }
        }
    }
}

@Composable
fun ActionHistoryScreen(
    activities: List<Activity>,
    historyCache: Map<String, List<ActionHistory>>,
    staffList: List<Staff>,
    currentUser: User?,
    selectedActionId: String?
) {
    val currentUserId = Utils.normalizeId(currentUser?.staffId ?: "")
    val currentActivity = if (selectedActionId != null) {
        activities.find { it.actionNumber == selectedActionId || it.actionNumber.replace("ACT-", "") == selectedActionId }
    } else null
    val isUserCreatorOfThisAction = currentActivity?.assignedById?.let { Utils.normalizeId(it) == currentUserId } == true
    
    var selectedStaffTab by remember(selectedActionId) { mutableStateOf(0) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(if (selectedActionId != null) "History for $selectedActionId" else "Audit Trail", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = DarkBlueGray)
                Text(if (selectedActionId != null) "Complete modification log for this record" else "Detailed modification history for all records", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        }

        Spacer(Modifier.height(16.dp))

        if (isUserCreatorOfThisAction && currentActivity != null) {
            val assignees = currentActivity.assignedTo
            val assigneeNames = assignees.map { id -> staffList.find { it.id == id }?.fullName ?: id }
            val tabs = listOf("All") + assigneeNames
            
            if (tabs.size > 1) {
                ScrollableTabRow(
                    selectedTabIndex = selectedStaffTab,
                    containerColor = Color.Transparent,
                    contentColor = MutedBlue,
                    edgePadding = 0.dp,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedStaffTab]),
                            color = MutedBlue
                        )
                    },
                    divider = {}
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedStaffTab == index,
                            onClick = { selectedStaffTab = index },
                            text = { Text(title, fontWeight = if (selectedStaffTab == index) FontWeight.Bold else FontWeight.Normal, fontSize = 13.sp) }
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }

        val allHistory = if (selectedActionId != null) {
            historyCache[selectedActionId] ?: emptyList()
        } else {
            historyCache.values.flatten()
        }.distinctBy { it.id }.sortedWith(compareByDescending<ActionHistory> { Utils.getTimestamp(it.updatedAt) ?: 0L }.thenByDescending { it.id })

        val filteredHistory = allHistory.filter { record ->
            val activity = activities.find { it.actionNumber == record.actionId || it.actionNumber.replace("ACT-", "") == record.actionId }
            val isCreator = currentUserId.isNotEmpty() && activity?.assignedById?.let { Utils.normalizeId(it) == currentUserId } == true
            val isUpdaterMe = Utils.normalizeId(record.updatedBy) == currentUserId
            
            isCreator || isUpdaterMe
        }

        val finalHistory = if (isUserCreatorOfThisAction && selectedStaffTab > 0 && currentActivity != null) {
            val targetStaffId = currentActivity.assignedTo[selectedStaffTab - 1]
            filteredHistory.filter { Utils.normalizeId(it.updatedBy) == Utils.normalizeId(targetStaffId) }
        } else {
            filteredHistory
        }

        if (finalHistory.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Info, null, modifier = Modifier.size(48.dp), tint = Color.LightGray)
                    Spacer(Modifier.height(8.dp))
                    Text("No history records found.", textAlign = TextAlign.Center, color = Color.Gray)
                }
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(finalHistory) { record ->
                    val activity = activities.find { it.actionNumber == record.actionId || it.actionNumber.replace("ACT-", "") == record.actionId }
                    HistoryLogItem(record, staffList, currentUser, activity, showDescription = true)
                }
            }
        }
    }
}

@OptIn(ExperimentalResourceApi::class)
@Composable
fun FileViewerScreen(
    attachment: Attachment,
    content: String?,
    imageBytes: ByteArray?,
    isLoading: Boolean,
    onBack: () -> Unit,
    onOpenExternal: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MutedBlue,
            contentColor = Color.White
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(attachment.fileName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(attachment.fileSize, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onOpenExternal) {
                    Icon(Icons.Default.ExitToApp, "Open Externally")
                }
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = DarkBlueGray)
            } else {
                if (imageBytes != null) {
                    val bitmap = remember(imageBytes) { imageBytes.decodeToImageBitmap() }
                    Image(
                        bitmap = bitmap,
                        contentDescription = "File Preview",
                        modifier = Modifier.fillMaxSize().padding(16.dp)
                    )
                } else if (content != null) {
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
                        Text(content, style = MaterialTheme.typography.bodySmall, color = Color.Black)
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.Info, null, modifier = Modifier.size(64.dp), tint = Color.LightGray)
                        Spacer(Modifier.height(16.dp))
                        Text("Preview not available for this file type.", color = Color.Gray)
                        TextButton(onClick = onOpenExternal) {
                            Text("Open in External Application", color = DarkBlueGray)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateFilterDialog(
    initialStartDate: Long?,
    initialEndDate: Long?,
    onDismiss: () -> Unit,
    onConfirm: (Long?, Long?) -> Unit
) {
    val state = rememberDateRangePickerState(
        initialSelectedStartDateMillis = initialStartDate,
        initialSelectedEndDateMillis = initialEndDate
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onConfirm(state.selectedStartDateMillis, state.selectedEndDateMillis) }) {
                Text("Confirm", color = DarkBlueGray, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray)
            }
        },
        title = { Text("Select Date Range", style = MaterialTheme.typography.titleMedium) },
        text = {
            Box(modifier = Modifier.height(400.dp)) {
                DateRangePicker(
                    state = state,
                    modifier = Modifier.fillMaxSize(),
                    title = null,
                    headline = null,
                    showModeToggle = false,
                    colors = DatePickerDefaults.colors(
                        selectedDayContainerColor = DarkBlueGray,
                        selectedDayContentColor = Color.White,
                        todayContentColor = DarkBlueGray,
                        todayDateBorderColor = DarkBlueGray,
                        dayContentColor = DarkBlueGray,
                        weekdayContentColor = Color.Gray,
                        headlineContentColor = DarkBlueGray,
                        titleContentColor = Color.Gray,
                        containerColor = Color.White
                    )
                )
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(12.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityFormScreen(
    activity: Activity?,
    staffList: List<Staff>,
    statusList: List<Status>,
    channelList: List<Channel>,
    subChannelList: List<SubChannel>,
    categoryList: List<Category>,
    subCategoryList: List<SubCategory>,
    subCategory2List: List<SubCategory2>,
    currentUser: User?,
    onBack: () -> Unit,
    onConfirm: (Activity) -> Unit
) {
    var description by remember { mutableStateOf(activity?.description ?: "") }
    var selectedChannel by remember { mutableStateOf(channelList.find { it.id == activity?.channel }?.name ?: "All") }
    var selectedSubChannel by remember { mutableStateOf(subChannelList.find { it.id == activity?.subChannel }?.name ?: "All") }
    var selectedCategory by remember { mutableStateOf(categoryList.find { it.id == activity?.category }?.name ?: "All") }
    var selectedSubCategory by remember { mutableStateOf(subCategoryList.find { it.id == activity?.subCategory }?.name ?: "All") }
    var selectedSubCategory2 by remember { mutableStateOf(subCategory2List.find { it.id == activity?.subCategory2 }?.name ?: "All") }
    var selectedPriority by remember { mutableStateOf(Utils.getPriorityName(activity?.priority ?: 2)) }
    var targetDate by remember { mutableStateOf(activity?.targetDate ?: "") }
    var selectedAssignedTo by remember { mutableStateOf(activity?.assignedTo ?: emptyList()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) }

    val currentStatusId = activity?.actionStatus ?: 1

    Column(modifier = Modifier.fillMaxSize().background(SoftGray)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shadowElevation = 2.dp
        ) {
            Column {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
                    Spacer(Modifier.width(16.dp))
                    Text(
                        if (activity == null) "Create New Action" else "Modify Action ${activity.actionNumber}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = DarkBlueGray
                    )
                }
                
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.White,
                    contentColor = MutedBlue,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = MutedBlue
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("General Info", fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Assignment", fontWeight = FontWeight.Bold) }
                    )
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                if (selectedTab == 0) {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().graphicsLayer(shadowElevation = 1f)
                    ) {
                        Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text("Basic Information", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkBlueGray)
                            
                            OutlinedTextField(
                                value = description,
                                onValueChange = { description = it },
                                label = { Text("Description") },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MutedBlue, focusedLabelColor = MutedBlue, unfocusedTextColor = DarkBlueGray, focusedTextColor = DarkBlueGray),
                                shape = RoundedCornerShape(8.dp)
                            )

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                FormDropdownSearchable(
                                    "Priority", selectedPriority, listOf("High", "Medium", "Low"),
                                    { selectedPriority = it }, Modifier.weight(1f), "Priority", Icons.Default.Warning
                                )
                                
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "Target Date", 
                                        style = MaterialTheme.typography.labelSmall, 
                                        color = Color.Gray, 
                                        fontWeight = FontWeight.Bold, 
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )
                                    OutlinedTextField(
                                        value = targetDate,
                                        onValueChange = { targetDate = it },
                                        modifier = Modifier.fillMaxWidth().height(56.dp),
                                        readOnly = true,
                                        trailingIcon = { IconButton(onClick = { showDatePicker = true }) { Icon(Icons.Default.DateRange, null) } },
                                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MutedBlue, focusedLabelColor = MutedBlue, unfocusedTextColor = DarkBlueGray, focusedTextColor = DarkBlueGray),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().graphicsLayer(shadowElevation = 1f)
                    ) {
                        Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text("Assignment & Categories", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkBlueGray)

                            FilterMultiSelectDropdownStyled(
                                "Assigned To", selectedAssignedTo, staffList.map { it.id },
                                { id -> selectedAssignedTo = if (selectedAssignedTo.contains(id)) selectedAssignedTo - id else selectedAssignedTo + id },
                                Icons.Default.Person, Modifier.fillMaxWidth(),
                                labelProvider = { id -> staffList.find { it.id == id }?.fullName ?: id }
                            )

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                FormDropdownSearchable(
                                    "Channel", selectedChannel, listOf("All") + channelList.map { it.name },
                                    { selectedChannel = it; selectedSubChannel = "All" }, Modifier.weight(1f), "Channel", Icons.Default.Info
                                )
                                FormDropdownSearchable(
                                    "Sub-Channel", selectedSubChannel, listOf("All") + subChannelList.filter { sub -> (selectedChannel == "All") || (channelList.find { it.name == selectedChannel }?.id == sub.channelId) }.map { it.name },
                                    {
                                        selectedSubChannel = it
                                        if (it != "All") {
                                            val parentId = subChannelList.find { s -> s.name == it }?.channelId
                                            channelList.find { c -> c.id == parentId }?.name?.let { selectedChannel = it }
                                        }
                                    }, Modifier.weight(1f), "Sub-Channel", Icons.Default.Info
                                )
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                FormDropdownSearchable(
                                    "Category", selectedCategory, listOf("All") + categoryList.map { it.name },
                                    { selectedCategory = it; selectedSubCategory = "All"; selectedSubCategory2 = "All" }, Modifier.weight(1f), "Category", Icons.AutoMirrored.Filled.List
                                )
                                FormDropdownSearchable(
                                    "Sub-Category", selectedSubCategory, listOf("All") + subCategoryList.filter { sub -> (selectedCategory == "All") || (categoryList.find { it.name == selectedCategory }?.id == sub.categoryId) }.map { it.name },
                                    {
                                        selectedSubCategory = it
                                        selectedSubCategory2 = "All"
                                        if (it != "All") {
                                            val parentId = subCategoryList.find { s -> s.name == it }?.categoryId
                                            categoryList.find { c -> c.id == parentId }?.name?.let { selectedCategory = it }
                                        }
                                    }, Modifier.weight(1f), "Sub-Category", Icons.AutoMirrored.Filled.List
                                )
                            }

                            FormDropdownSearchable(
                                "2nd Sub-Category", selectedSubCategory2, listOf("All") + subCategory2List.filter { sub2 -> (selectedSubCategory == "All") || (subCategoryList.find { it.name == selectedSubCategory }?.id == sub2.subCategoryId) }.map { it.name },
                                {
                                    selectedSubCategory2 = it
                                    if (it != "All") {
                                        val sub2 = subCategory2List.find { s -> s.name == it }
                                        val sub1 = subCategoryList.find { s -> s.id == sub2?.subCategoryId }
                                        sub1?.name?.let { s1Name ->
                                            selectedSubCategory = s1Name
                                            val parentId = sub1.categoryId
                                            categoryList.find { c -> c.id == parentId }?.name?.let { cName -> selectedCategory = cName }
                                        }
                                    }
                                }, Modifier.fillMaxWidth(), "2nd Sub-Category", Icons.AutoMirrored.Filled.List
                            )
                        }
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shadowElevation = 8.dp
        ) {
            Box(modifier = Modifier.padding(24.dp)) {
                Button(
                    onClick = {
                        val newActivity = Activity(
                            id = activity?.id ?: "",
                            actionNumber = activity?.actionNumber ?: "",
                            description = description,
                            channel = channelList.find { it.name == selectedChannel }?.id ?: 0,
                            subChannel = subChannelList.find { it.name == selectedSubChannel }?.id ?: 0,
                            category = categoryList.find { it.name == selectedCategory }?.id ?: 0,
                            subCategory = subCategoryList.find { it.name == selectedSubCategory }?.id ?: 0,
                            subCategory2 = subCategory2List.find { it.name == selectedSubCategory2 }?.id ?: 0,
                            completionRate = activity?.completionRate ?: "0%",
                            actionStatus = currentStatusId,
                            targetDate = targetDate,
                            assignedTo = selectedAssignedTo,
                            priority = Utils.getPriorityId(selectedPriority),
                            assignedById = activity?.assignedById ?: (currentUser?.staffId ?: ""),
                            assignedByName = activity?.assignedByName ?: (currentUser?.fullName ?: ""),
                            staffProgress = activity?.staffProgress ?: emptyMap()
                        )
                        onConfirm(newActivity)
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MutedBlue)
                ) {
                    Text(if (activity == null) "Create Action" else "Save Changes", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { targetDate = Utils.formatDate(it) }
                    showDatePicker = false
                }) { Text("OK", color = DarkBlueGray, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            },
            colors = DatePickerDefaults.colors(containerColor = Color.White)
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    selectedDayContainerColor = DarkBlueGray,
                    selectedDayContentColor = Color.White,
                    todayContentColor = DarkBlueGray,
                    todayDateBorderColor = DarkBlueGray,
                    dayContentColor = DarkBlueGray,
                    weekdayContentColor = Color.Gray,
                    headlineContentColor = DarkBlueGray,
                    titleContentColor = Color.Gray,
                    containerColor = Color.White
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterScreen(
    actionId: String,
    onActionIdChange: (String) -> Unit,
    completionRate: String,
    onCompletionRateChange: (String) -> Unit,
    selectedPriority: String,
    onPriorityChange: (String) -> Unit,
    selectedStatus: String,
    onStatusChange: (String) -> Unit,
    startDate: Long?,
    endDate: Long?,
    onOpenDatePicker: () -> Unit,
    selectedAssignedByList: List<String>,
    onAssignedByToggle: (String) -> Unit,
    selectedAssignedToList: List<String>,
    onAssignedToToggle: (String) -> Unit,
    selectedChannel: String,
    onChannelChange: (String) -> Unit,
    selectedCategory: String,
    onCategoryChange: (String) -> Unit,
    selectedSubChannel: String,
    onSubChannelChange: (String) -> Unit,
    selectedSubCategory: String,
    onSubCategoryChange: (String) -> Unit,
    selectedSubCategory2: String,
    onSubCategory2Change: (String) -> Unit,
    priorityOptions: List<String>,
    statusOptions: List<String>,
    staffOptions: List<String>,
    channelOptions: List<String>,
    categoryOptions: List<String>,
    subChannelOptions: List<String>,
    subCategoryOptions: List<String>,
    subCategory2Options: List<String>,
    onApply: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().background(SoftGray).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().weight(1f),
            color = Color.White,
            shape = RoundedCornerShape(12.dp),
            shadowElevation = 2.dp
        ) {
            Column(modifier = Modifier.MaxSize()) {
                // Header - More compact
                Surface(
                    color = MutedBlue,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Search, null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Advanced Filtering", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                // Compact Content - No Scroll if possible
                Column(
                    modifier = Modifier.weight(1f).padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    SectionHeading("IDENTIFIERS & PRIORITY")
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        FilterTextFieldStyled("Action-ID", actionId, onActionIdChange, Icons.Default.Info, Modifier.weight(1f))
                        FilterTextFieldStyled("Rate (%)", completionRate, onCompletionRateChange, Icons.Default.Star, Modifier.weight(1f))
                        FilterDropdownStyled("Priority", selectedPriority, priorityOptions, onPriorityChange, Icons.Default.Warning, Modifier.weight(1f))
                    }

                    SectionHeading("STATUS & DATES")
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        FilterDropdownStyled("Status", selectedStatus, statusOptions, onStatusChange, Icons.Default.Star, Modifier.weight(1f))
                        FilterDateRangeFieldStyled("Target Period", startDate, endDate, onOpenDatePicker, Modifier.weight(2f))
                    }

                    SectionHeading("RESPONSIBILITY")
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        FilterMultiSelectDropdownStyled(
                            "Assigned By", 
                            selectedAssignedByList, 
                            staffOptions.filter { it != "All" }, 
                            onAssignedByToggle, 
                            Icons.Default.AccountCircle, 
                            Modifier.weight(1f)
                        )
                        FilterMultiSelectDropdownStyled(
                            "Assigned To", 
                            selectedAssignedToList, 
                            staffOptions.filter { it != "All" }, 
                            onAssignedToToggle, 
                            Icons.Default.Person, 
                            Modifier.weight(1f)
                        )
                    }

                    SectionHeading("CATEGORIZATION")
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        FilterDropdownStyled("Channel", selectedChannel, channelOptions, onChannelChange, Icons.Default.Info, Modifier.weight(1f))
                        FilterDropdownStyled("Category", selectedCategory, categoryOptions, onCategoryChange, Icons.AutoMirrored.Filled.List, Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        FilterDropdownStyled("Sub-Channel", selectedSubChannel, subChannelOptions, onSubChannelChange, Icons.Default.Info, Modifier.weight(1f))
                        FilterDropdownStyled("Sub-Category", selectedSubCategory, subCategoryOptions, onSubCategoryChange, Icons.AutoMirrored.Filled.List, Modifier.weight(1f))
                        FilterDropdownStyled("2nd Sub-Category", selectedSubCategory2, subCategory2Options, onSubCategory2Change, Icons.AutoMirrored.Filled.List, Modifier.weight(1f))
                    }
                }
            }
        }

        // Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onApply,
                colors = ButtonDefaults.buttonColors(containerColor = MutedBlue),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.height(44.dp).width(180.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Apply Filters", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                }
            }
        }
    }
}

private fun Modifier.MaxSize(): Modifier {
    return this.fillMaxSize()
}

@Composable
fun FilterTextFieldStyled(label: String, value: String, onValueChange: (String) -> Unit, icon: ImageVector, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = DarkBlueGray, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(bottom = 4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            leadingIcon = { Icon(icon, null, modifier = Modifier.size(18.dp), tint = MutedBlue) },
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MutedBlue, focusedLabelColor = MutedBlue, unfocusedTextColor = DarkBlueGray, focusedTextColor = DarkBlueGray),
            singleLine = true
        )
    }
}

@Composable
fun FilterDropdownStyled(label: String, selected: String, options: List<String>, onSelect: (String) -> Unit, icon: ImageVector, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = DarkBlueGray, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(bottom = 4.dp))
        Box {
            OutlinedTextField(
                value = selected,
                onValueChange = {},
                modifier = Modifier.fillMaxWidth().height(56.dp).clickable { expanded = true },
                leadingIcon = { Icon(icon, null, modifier = Modifier.size(18.dp), tint = MutedBlue) },
                trailingIcon = { Icon(Icons.Default.ArrowDropDown, null, modifier = Modifier.clickable { expanded = true }) },
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MutedBlue, focusedLabelColor = MutedBlue, unfocusedTextColor = DarkBlueGray, focusedTextColor = DarkBlueGray),
                readOnly = true,
                enabled = false
            )
            // Overlay a transparent box to capture clicks since the text field is disabled/read-only
            Box(modifier = Modifier.matchParentSize().clickable { expanded = true })
            
            DropdownMenu(
                expanded = expanded, 
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(Color.White),
                containerColor = Color.White
            ) {
                options.forEach { option ->
                    DropdownMenuItem(text = { Text(option, fontSize = 13.sp, color = DarkBlueGray) }, onClick = { onSelect(option); expanded = false })
                }
            }
        }
    }
}

@Composable
fun FilterMultiSelectDropdownStyled(
    label: String, 
    selectedList: List<String>, 
    options: List<String>, 
    onToggle: (String) -> Unit, 
    icon: ImageVector, 
    modifier: Modifier = Modifier,
    labelProvider: (String) -> String = { it }
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = DarkBlueGray, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(bottom = 4.dp))
        Box {
            val displayValue = if (selectedList.isEmpty()) "All" else {
                selectedList.joinToString(", ") { labelProvider(it) }
            }
            
            OutlinedTextField(
                value = displayValue,
                onValueChange = {},
                modifier = Modifier.fillMaxWidth().height(56.dp).clickable { expanded = true },
                leadingIcon = { Icon(icon, null, modifier = Modifier.size(18.dp), tint = MutedBlue) },
                trailingIcon = { Icon(Icons.Default.ArrowDropDown, null, modifier = Modifier.clickable { expanded = true }) },
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MutedBlue, focusedLabelColor = MutedBlue, unfocusedTextColor = DarkBlueGray, focusedTextColor = DarkBlueGray),
                readOnly = true,
                enabled = false
            )
            Box(modifier = Modifier.matchParentSize().clickable { expanded = true })

            DropdownMenu(
                expanded = expanded, 
                onDismissRequest = { expanded = false },
                modifier = Modifier.width(300.dp).heightIn(max = 400.dp).background(Color.White),
                containerColor = Color.White
            ) {
                options.forEach { option ->
                    val isSelected = selectedList.contains(option)
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = isSelected, onCheckedChange = null, colors = CheckboxDefaults.colors(checkedColor = MutedBlue))
                                Spacer(Modifier.width(8.dp))
                                Text(labelProvider(option), fontSize = 13.sp, color = DarkBlueGray)
                            }
                        },
                        onClick = { onToggle(option) }
                    )
                }
            }
        }
    }
}

@Composable
fun FilterDateRangeFieldStyled(label: String, start: Long?, end: Long?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val dateText = if (start != null && end != null) {
        "${Utils.formatDate(start)} - ${Utils.formatDate(end)}"
    } else if (start != null) {
        "From ${Utils.formatDate(start)}"
    } else if (end != null) {
        "To ${Utils.formatDate(end)}"
    } else "Select Period"

    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = DarkBlueGray, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(bottom = 4.dp))
        Box {
            OutlinedTextField(
                value = dateText,
                onValueChange = {},
                modifier = Modifier.fillMaxWidth().height(56.dp).clickable { onClick() },
                leadingIcon = { Icon(Icons.Default.DateRange, null, modifier = Modifier.size(18.dp), tint = MutedBlue) },
                trailingIcon = { Icon(Icons.Default.KeyboardArrowDown, null, modifier = Modifier.clickable { onClick() }) },
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MutedBlue, focusedLabelColor = MutedBlue, unfocusedTextColor = DarkBlueGray, focusedTextColor = DarkBlueGray),
                readOnly = true,
                enabled = false
            )
            Box(modifier = Modifier.matchParentSize().clickable { onClick() })
        }
    }
}

@Composable
fun SimpleVerticalScrollbar(
    listState: LazyListState,
    modifier: Modifier = Modifier
) {
    val scrollbarAlpha by animateFloatAsState(
        targetValue = if (listState.isScrollInProgress) 0.8f else 0.4f,
        animationSpec = tween(durationMillis = 500)
    )

    Canvas(modifier = modifier.fillMaxHeight().width(4.dp)) {
        val totalItems = listState.layoutInfo.totalItemsCount
        if (totalItems > 0) {
            val visibleItems = listState.layoutInfo.visibleItemsInfo.size
            val scrollbarHeight = (size.height * (visibleItems.toFloat() / totalItems)).coerceAtLeast(20.dp.toPx())
            val scrollOffset = (size.height * (listState.firstVisibleItemIndex.toFloat() / totalItems))
            
            drawRoundRect(
                color = MutedBlue.copy(alpha = scrollbarAlpha),
                topLeft = androidx.compose.ui.geometry.Offset(0f, scrollOffset),
                size = androidx.compose.ui.geometry.Size(size.width, scrollbarHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
        }
    }
}
