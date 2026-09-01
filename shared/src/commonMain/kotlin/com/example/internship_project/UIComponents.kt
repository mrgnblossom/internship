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

    Row(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Box(
            modifier = Modifier
                .weight(1.8f)
                .fillMaxHeight()
                .background(BorderGray)
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "DashBoard Login",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Normal,
                    color = Color.Black,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(60.dp))

                val textFieldColors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = SoftGray,
                    focusedContainerColor = SoftGray,
                    unfocusedBorderColor = Color.Black,
                    focusedBorderColor = Color.Black,
                    cursorColor = Color.Black
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; error = null },
                    placeholder = { 
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("email", color = Color.Gray) 
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = textFieldColors,
                    singleLine = true,
                    textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center)
                )

                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; error = null },
                    placeholder = { 
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("password", color = Color.Gray) 
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = textFieldColors,
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center)
                )

                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 12.dp))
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
                        if (user != null) onLoginSuccess(user) else error = "Invalid mail address or password"
                    },
                    modifier = Modifier.wrapContentSize().height(40.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MutedBlue),
                    contentPadding = PaddingValues(horizontal = 32.dp, vertical = 0.dp),
                    border = BorderStroke(1.dp, Color.Black)
                ) {
                    Text("Login", fontWeight = FontWeight.Normal, color = Color.White)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HorizontalDivider(modifier = Modifier.fillMaxWidth(), thickness = 1.dp, color = BorderGray)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "login without credentials",
                    modifier = Modifier.clickable { onProceedAsGuest() },
                    style = MaterialTheme.typography.bodySmall.copy(textDecoration = TextDecoration.Underline),
                    color = Color.Black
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
        color = Color.White,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, BorderGray),
        modifier = Modifier.height(32.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = DarkBlueGray
            )
            Spacer(Modifier.width(4.dp))
            Icon(
                Icons.Default.Close,
                contentDescription = "Remove",
                modifier = Modifier.size(14.dp).clickable { onRemove() },
                tint = Color.Gray
            )
        }
    }
}






@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterDropdown(label: String, selected: String, options: List<String>, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }, modifier = modifier) {
        OutlinedTextField(
            value = selected, onValueChange = {}, readOnly = true,
            label = { Text(label, fontSize = 9.sp, color = MutedBlue) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth().heightIn(min = 40.dp),
            textStyle = LocalTextStyle.current.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = SoftGray, unfocusedBorderColor = Color.Transparent, focusedBorderColor = MutedBlue)
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.background(Color.White)) {
            options.forEach { option -> DropdownMenuItem(text = { Text(option, fontSize = 12.sp) }, onClick = { onSelect(option); expanded = false }) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterDropdownSearchable(label: String, selected: String, options: List<String>, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }

    val filteredOptions = remember(searchText, options) {
        if (searchText.isBlank()) options
        else options.filter { it.contains(searchText, ignoreCase = true) }
    }

    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }, modifier = modifier) {
        OutlinedTextField(
            value = selected, onValueChange = {}, readOnly = true,
            label = { Text(label, fontSize = 9.sp, color = MutedBlue) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth().heightIn(min = 40.dp),
            textStyle = LocalTextStyle.current.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = SoftGray, unfocusedBorderColor = Color.Transparent, focusedBorderColor = MutedBlue)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
                searchText = ""
            },
            modifier = Modifier.background(Color.White).width(IntrinsicSize.Min)
        ) {
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp).fillMaxWidth(),
                placeholder = { Text("Search...", fontSize = 11.sp) },
                leadingIcon = { Icon(Icons.Default.Search, null, modifier = Modifier.size(14.dp)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = SoftGray, focusedContainerColor = Color.White),
                textStyle = LocalTextStyle.current.copy(fontSize = 11.sp)
            )

            HorizontalDivider(color = BorderGray.copy(alpha = 0.5f))

            val scrollState = rememberScrollState()
            Column(modifier = Modifier.heightIn(max = 200.dp).verticalScroll(scrollState)) {
                if (filteredOptions.isEmpty()) {
                    DropdownMenuItem(text = { Text("No results", fontSize = 11.sp, color = Color.Gray) }, onClick = {})
                } else {
                    filteredOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option, fontSize = 11.sp) },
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormDropdownSearchable(
    label: String,
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: ImageVector? = null,
    error: String? = null
) {
    var expanded by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    val filteredOptions = remember(searchText, options) {
        if (searchText.isBlank()) options
        else options.filter { it.contains(searchText, ignoreCase = true) }
    }

    val dropdownColors = OutlinedTextFieldDefaults.colors(
        unfocusedContainerColor = SoftGray,
        focusedContainerColor = Color.White,
        unfocusedBorderColor = Color.Transparent,
        focusedBorderColor = MutedBlue
    )

    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }, modifier = modifier) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            placeholder = { if (placeholder.isNotEmpty() && selected.isEmpty()) Text(placeholder) },
            leadingIcon = leadingIcon?.let { { Icon(it, null, tint = MutedBlue) } },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = dropdownColors,
            isError = error != null
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { 
                expanded = false 
                searchText = ""
            },
            modifier = Modifier.background(Color.White)
        ) {
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp).fillMaxWidth(),
                placeholder = { Text("Search...", fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Search, null, modifier = Modifier.size(16.dp)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = SoftGray,
                    focusedContainerColor = Color.White,
                    unfocusedBorderColor = BorderGray,
                    focusedBorderColor = MutedBlue
                ),
                textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
            )

            HorizontalDivider(color = BorderGray.copy(alpha = 0.5f))

            Column(modifier = Modifier.heightIn(max = 250.dp).verticalScroll(rememberScrollState())) {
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
fun DetailItem(label: String, value: String, icon: ImageVector, iconColor: Color = MutedBlue, modifier: Modifier = Modifier) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier.padding(vertical = 2.dp)) {
        Surface(color = iconColor.copy(alpha = 0.1f), shape = CircleShape, modifier = Modifier.size(28.dp)) {
            Icon(icon, null, modifier = Modifier.padding(6.dp), tint = iconColor)
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = Color.Gray, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp, fontSize = 9.sp)
            Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = DarkBlueGray)
        }
    }
}

@Composable
fun SectionHeading(title: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.labelSmall, color = MutedBlue, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.5.sp)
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

    var showProgressDialogForStaffId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Sticky Header
        Surface(
            color = Color.White,
            modifier = Modifier.fillMaxWidth().graphicsLayer(shadowElevation = 2f)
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
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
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
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Icon(Icons.Default.Edit, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Edit Record", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Scrollable Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(48.dp)
        ) {
            val statusName = activity.getStatusName(statusList)
            val statusColor = Utils.getStatusColor(statusName)

            // Summary Section: Priority & Status
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(48.dp)) {
                val priorityName = when(activity.priority) { 1 -> "High"; 3 -> "Low"; else -> "Medium" }
                
                Column {
                    Text("PRIORITY", style = MaterialTheme.typography.labelSmall, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    val isHigh = activity.priority == 1
                    val priorityColor = if (isHigh) Color(0xFFFF9800) else Color(0xFFBDC3C7)
                    
                    Surface(
                        color = if (isHigh) priorityColor else Color(0xFFF5F7F9), 
                        shape = RoundedCornerShape(6.dp),
                        border = if (isHigh) null else BorderStroke(1.dp, Color(0xFFD5DBDB))
                    ) {
                        Text(
                            priorityName.uppercase(), 
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp), 
                            style = MaterialTheme.typography.labelMedium, 
                            fontWeight = if (isHigh) FontWeight.Black else FontWeight.Bold, 
                            color = if (isHigh) Color.White else Color(0xFF7F8C8D)
                        )
                    }
                }
                Column {
                    Text("STATUS", style = MaterialTheme.typography.labelSmall, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = statusColor.copy(alpha = 0.1f), 
                        shape = RoundedCornerShape(6.dp), 
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.2f))
                    ) {
                        Text(
                            statusName.uppercase(), 
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp), 
                            style = MaterialTheme.typography.labelMedium, 
                            fontWeight = FontWeight.ExtraBold, 
                            color = statusColor
                        )
                    }
                }
            }

            // Progress Section
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                val targetOverall = (activity.completionRate.replace("%", "").toFloatOrNull() ?: 0f) / 100f
                val animatedOverall by animateFloatAsState(
                    targetValue = targetOverall,
                    animationSpec = tween(durationMillis = 800)
                )

                // Overall Progress Bar (Full Rectangle & Integrated)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .background(BorderGray.copy(alpha = 0.3f))
                ) {
                    // Progress Fill
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animatedOverall)
                            .background(statusColor)
                    )
                    
                    // Overlay Text
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Overall Completion", 
                            style = MaterialTheme.typography.bodyMedium.copy(
                                shadow = if (animatedOverall > 0.4f) androidx.compose.ui.graphics.Shadow(color = Color.Black.copy(alpha = 0.2f), blurRadius = 4f) else null
                            ), 
                            fontWeight = FontWeight.Bold, 
                            color = if (animatedOverall > 0.4f) Color.White else DarkBlueGray
                        )
                        
                        // Percentage Pill for Readability
                        Surface(
                            color = if (animatedOverall > 0.8f) Color.White.copy(alpha = 0.9f) else Color.Transparent,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                activity.completionRate, 
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.bodyMedium, 
                                fontWeight = FontWeight.ExtraBold, 
                                color = statusColor
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                Text("Personal Contribution :", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkBlueGray)
                
                val currentStaffId = currentUser?.staffId?.trim() ?: ""
                val isCreator = currentStaffId.isNotEmpty() && currentStaffId.equals(activity.assignedById.trim(), ignoreCase = true)
                val isAssignee = activity.assignedTo.any { it.equals(currentStaffId, ignoreCase = true) }
                
                val visibleAssignees = if (isAssignee && !isCreator) {
                    activity.assignedTo.filter { it.equals(currentStaffId, ignoreCase = true) }
                } else {
                    activity.assignedTo
                }
                
                visibleAssignees.forEach { staffId ->
                    val staffName = staffList.find { it.id.trim().equals(staffId, ignoreCase = true) }?.fullName ?: staffId
                    val progress = activity.staffProgress[staffId] ?: 0
                    
                    val animatedPersonal by animateFloatAsState(
                        targetValue = progress / 100f,
                        animationSpec = tween(durationMillis = 600)
                    )

                    val personalBarColor = when {
                        progress == 100 -> Utils.getStatusColor("finished")
                        progress > 0 -> Utils.getStatusColor("in progress")
                        else -> Utils.getStatusColor("assigned")
                    }

                    val isCurrentUser = currentStaffId.isNotEmpty() && staffId.equals(currentStaffId, ignoreCase = true)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(32.dp)
                            .background(SoftGray)
                    ) {
                        // Progress Fill
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedPersonal)
                                .background(personalBarColor.copy(alpha = 0.7f))
                        )
                        
                        // Overlay Text
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                staffName, 
                                style = MaterialTheme.typography.bodySmall.copy(
                                    shadow = if (animatedPersonal > 0.4f) androidx.compose.ui.graphics.Shadow(color = Color.Black.copy(alpha = 0.2f), blurRadius = 4f) else null
                                ), 
                                fontWeight = FontWeight.Bold, 
                                color = if (animatedPersonal > 0.4f) Color.White else DarkBlueGray
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Percentage Pill for Readability
                                Surface(
                                    color = if (animatedPersonal > 0.8f) Color.White.copy(alpha = 0.9f) else Color.Transparent,
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        "$progress%", 
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.bodySmall, 
                                        fontWeight = FontWeight.Bold, 
                                        color = personalBarColor
                                    )
                                }
                                if (isCurrentUser) {
                                    Spacer(Modifier.width(8.dp))
                                    Icon(
                                        Icons.Default.Edit, 
                                        null, 
                                        tint = if (animatedPersonal > 0.95f) Color.White else MutedBlue, 
                                        modifier = Modifier.size(12.dp).clickable { showProgressDialogForStaffId = staffId }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Details Section
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Action Details", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = DarkBlueGray)
                HorizontalDivider(color = BorderGray)
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        DetailField("Channel", channelList.find { it.id == activity.channel }?.name ?: "N/A")
                        DetailField("Sub-Channel", subChannelList.find { it.id == activity.subChannel }?.name ?: "N/A")
                        DetailField("Category", categoryList.find { it.id == activity.category }?.name ?: "N/A")
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        val assignedByName = activity.assignedByName.ifBlank { 
                            staffList.find { it.id.trim().equals(activity.assignedById.trim(), ignoreCase = true) }?.fullName ?: activity.assignedById.ifBlank { "N/A" }
                        }
                        DetailField("Assigned By", assignedByName)
                        DetailField("Target Date", activity.targetDate.ifBlank { "N/A" })
                        DetailField("Sub-Category", subCategoryList.find { it.id == activity.subCategory }?.name ?: "N/A")
                        DetailField("Sub-Category 2", subCategory2List.find { it.id == activity.subCategory2 }?.name ?: "N/A")
                    }
                }
            }

            // Content Section
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Description", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkBlueGray)
                Surface(
                    color = SoftGray,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderGray.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp)
                ) {
                    Text(
                        text = activity.description,
                        modifier = Modifier.padding(20.dp),
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                        color = DarkBlueGray
                    )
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
                        colors = ButtonDefaults.buttonColors(containerColor = MutedBlue),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(32.dp)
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
                        color = SoftGray,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp)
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

    if (showProgressDialogForStaffId != null) {
        val staffId = showProgressDialogForStaffId!!
        val currentProgress = activity.staffProgress[staffId] ?: 0
        ProgressEditDialog(
            staffName = staffList.find { it.id == staffId }?.fullName ?: staffId,
            currentProgress = currentProgress,
            onDismiss = { showProgressDialogForStaffId = null },
            onConfirm = { newProgress, response ->
                onUpdateStaffProgress(staffId, newProgress, response)
                showProgressDialogForStaffId = null
            }
        )
    }
}

@Composable
private fun DetailField(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label.uppercase(), 
            modifier = Modifier.width(130.dp), 
            style = MaterialTheme.typography.labelSmall, 
            color = Color.Gray, 
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.5.sp
        )
        Surface(
            color = SoftGray, 
            shape = RoundedCornerShape(8.dp), 
            modifier = Modifier.weight(1f),
            border = BorderStroke(1.dp, BorderGray.copy(alpha = 0.3f))
        ) {
            Text(
                text = value, 
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), 
                style = MaterialTheme.typography.bodySmall, 
                fontWeight = FontWeight.Bold,
                color = DarkBlueGray
            )
        }
    }
}

@Composable
fun ProgressEditDialog(
    staffName: String,
    currentProgress: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, String) -> Unit
) {
    var progressText by remember { mutableStateOf(currentProgress.toString()) }
    var responseText by remember { mutableStateOf("") }
    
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
                
                Column {
                    Text("Action Response / Change Note:", style = MaterialTheme.typography.labelMedium)
                    OutlinedTextField(
                        value = responseText,
                        onValueChange = { responseText = it },
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        placeholder = { Text("Describe what changed...", fontSize = 12.sp) },
                        minLines = 3,
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val p = progressText.toIntOrNull()?.coerceIn(0, 100) ?: 0
                onConfirm(p, responseText)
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
            Text("ID", modifier = Modifier.weight(0.08f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = MutedBlue)
            Text("DESCRIPTION", modifier = Modifier.weight(0.3f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = MutedBlue)
            Text("PRIORITY", modifier = Modifier.weight(0.1f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = MutedBlue)
            Text("STATUS", modifier = Modifier.weight(0.12f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = MutedBlue)
            Text("PROGRESS", modifier = Modifier.weight(0.1f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = MutedBlue)
            Text("TARGET DATE", modifier = Modifier.weight(0.15f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = MutedBlue)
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
                                val isCreator = currentUser?.staffId == activity.assignedById
                                val isAssignee = activity.assignedTo.contains(currentUser?.staffId)
                                val filteredAssignedTo = if (isAssignee && !isCreator) {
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
                                val assignedByName = activity.assignedByName.ifBlank { 
                                    staffList.find { it.id.trim().equals(activity.assignedById.trim(), ignoreCase = true) }?.fullName ?: activity.assignedById.ifBlank { "Anonymous" }
                                }
                                DetailItem("Assigned By", assignedByName, Icons.Default.AccountCircle)
                                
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
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(if (selectedActionId != null) "History for $selectedActionId" else "Audit Trail", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = DarkBlueGray)
                Text(if (selectedActionId != null) "Complete modification log for this record" else "Detailed modification history for all records", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        }

        Spacer(Modifier.height(16.dp))

        val allHistory = if (selectedActionId != null) {
            historyCache[selectedActionId] ?: emptyList()
        } else {
            historyCache.values.flatten()
        }.sortedWith(compareByDescending<ActionHistory> { Utils.getTimestamp(it.updatedAt) ?: 0L }.thenByDescending { it.id })

        if (allHistory.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Info, null, modifier = Modifier.size(48.dp), tint = Color.LightGray)
                    Spacer(Modifier.height(8.dp))
                    Text("No history records found.", textAlign = TextAlign.Center, color = Color.Gray)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(allHistory) { record ->
                    val activity = activities.find { it.actionNumber == record.actionId || it.actionNumber.replace("ACT-", "") == record.actionId }
                    
                    // Robust name resolution
                    val rawUpdatedBy = record.updatedBy.trim()
                    val normalizedId = Utils.normalizeId(rawUpdatedBy)
                    
                    // 1. Try Staff List (most accurate)
                    var updaterName = staffList.find { 
                        Utils.normalizeId(it.id) == normalizedId || Utils.normalizeId(it.fullName) == normalizedId 
                    }?.fullName

                    // 2. Try Activities - Match assignedById
                    if (updaterName == null) {
                        updaterName = activities.find { 
                            Utils.normalizeId(it.assignedById) == normalizedId && it.assignedByName.isNotBlank() 
                        }?.assignedByName
                    }

                    // 3. Try Activities - Match any assignee ID and get their resolved name
                    if (updaterName == null) {
                        activities.forEach { act ->
                            val ids = act.assignedTo
                            val names = act.getAssignedToNames(staffList)
                            val idx = ids.indexOfFirst { Utils.normalizeId(it) == normalizedId }
                            if (idx != -1 && idx < names.size) {
                                updaterName = names[idx]
                            }
                        }
                    }
                    
                    // 4. Final Fallback: If it's a known pattern like "EMP-XXX", keep it, otherwise use as is
                    if (updaterName == null) {
                        updaterName = rawUpdatedBy
                    }

                    // Visibility Restriction: Assignees only see themselves and the creator
                    val isCreatorOfAction = activity?.assignedById == currentUser?.staffId
                    val isAssigneeOfAction = activity?.assignedTo?.contains(currentUser?.staffId) == true
                    val isUpdaterTheUser = normalizedId == Utils.normalizeId(currentUser?.staffId ?: "")
                    val isUpdaterTheCreator = normalizedId == Utils.normalizeId(activity?.assignedById ?: "")
                    
                    val finalUpdaterName = if (isAssigneeOfAction && !isCreatorOfAction && !isUpdaterTheUser && !isUpdaterTheCreator) {
                        "Other Assignee"
                    } else {
                        updaterName
                    }
                    
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(record.actionId, fontWeight = FontWeight.Bold, color = MutedBlue, fontSize = 12.sp)
                                Text(record.updatedAt, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(activity?.description ?: "Activity Description Not Found", style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis, color = DarkBlueGray)
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(color = MutedBlue.copy(alpha = 0.1f), shape = RoundedCornerShape(4.dp)) {
                                    Text("Progress: ${record.completionRate}%", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MutedBlue)
                                }
                                Spacer(Modifier.width(8.dp))
                                Text("Updated by: $finalUpdaterName", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            }
                            
                            if (record.actionResponse.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = record.actionResponse,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.DarkGray
                                )
                            }
                        }
                    }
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(attachment.fileName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        when {
                            isLoading -> "Generating Preview..."
                            content != null -> "Internal View (Text)"
                            imageBytes != null -> "Internal View (Image/PDF)"
                            else -> "Binary File"
                        },
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                IconButton(onClick = onOpenExternal) {
                    Icon(Icons.Default.Share, "Open in System")
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
            if (isLoading) {
                CircularProgressIndicator(color = MutedBlue)
            } else {
                when {
                    content != null -> {
                        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                            Text(
                                text = content,
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                color = DarkBlueGray
                            )
                        }
                    }
                    imageBytes != null -> {
                        val bitmap = remember(imageBytes) { imageBytes.decodeToImageBitmap() }
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Image(
                                bitmap = bitmap,
                                contentDescription = attachment.fileName,
                                modifier = Modifier.fillMaxSize().padding(8.dp),
                                contentScale = androidx.compose.ui.layout.ContentScale.Fit
                            )
                        }
                    }
                    else -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.Info, null, modifier = Modifier.size(64.dp), tint = Color.LightGray)
                            Spacer(Modifier.height(16.dp))
                            Text("Preview not available for this file type", color = Color.Gray)
                            Spacer(Modifier.height(16.dp))
                            Button(onClick = onOpenExternal, colors = ButtonDefaults.buttonColors(containerColor = MutedBlue)) {
                                Text("Open Externally")
                            }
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
    var selectedTab by remember { mutableStateOf(if (initialEndDate != null && initialStartDate != initialEndDate) 1 else 0) }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialStartDate ?: System.currentTimeMillis()
    )
    val dateRangePickerState = rememberDateRangePickerState(
        initialSelectedStartDateMillis = initialStartDate,
        initialSelectedEndDateMillis = initialEndDate
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                if (selectedTab == 0) {
                    onConfirm(datePickerState.selectedDateMillis, datePickerState.selectedDateMillis)
                } else {
                    onConfirm(dateRangePickerState.selectedStartDateMillis, dateRangePickerState.selectedEndDateMillis)
                }
            }) { Text("Apply Filter") }
        },
        dismissButton = {
            TextButton(onClick = {
                onConfirm(null, null)
            }) { Text("Clear") }
        },
        title = {
            Column {
                Text("Select Date Filter", fontWeight = FontWeight.Bold, color = DarkBlueGray)
                TabRow(selectedTabIndex = selectedTab, containerColor = Color.Transparent, contentColor = MutedBlue) {
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Specific Date", fontWeight = FontWeight.Bold) })
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Date Interval", fontWeight = FontWeight.Bold) })
                }
            }
        },
        text = {
            Box(modifier = Modifier.height(450.dp).width(400.dp)) {
                if (selectedTab == 0) {
                    DatePicker(
                        state = datePickerState,
                        title = null,
                        headline = null,
                        showModeToggle = false,
                        colors = DatePickerDefaults.colors(
                            selectedDayContainerColor = MutedBlue,
                            todayContentColor = MutedBlue,
                            todayDateBorderColor = MutedBlue
                        )
                    )
                } else {
                    DateRangePicker(
                        state = dateRangePickerState,
                        title = null,
                        headline = null,
                        showModeToggle = false,
                        colors = DatePickerDefaults.colors(
                            selectedDayContainerColor = MutedBlue,
                            todayContentColor = MutedBlue,
                            todayDateBorderColor = MutedBlue,
                            dayInSelectionRangeContainerColor = MutedBlue.copy(alpha = 0.1f)
                        )
                    )
                }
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
    var descState by remember { mutableStateOf(activity?.description ?: "") }
    var assignedToState by remember { mutableStateOf(activity?.assignedTo ?: emptyList()) }
    var channelState by remember { mutableStateOf(if (activity != null) channelList.find { it.id == activity.channel }?.name ?: "" else "") }
    var subChannelState by remember { mutableStateOf(if (activity != null) subChannelList.find { it.id == activity.subChannel }?.name ?: "" else "") }
    var categoryState by remember { mutableStateOf(if (activity != null) categoryList.find { it.id == activity.category }?.name ?: "" else "") }
    var subCategoryState by remember { mutableStateOf(if (activity != null) subCategoryList.find { it.id == activity.subCategory }?.name ?: "" else "") }
    var subCategory2State by remember { mutableStateOf(if (activity != null) subCategory2List.find { it.id == activity.subCategory2 }?.name ?: "" else "") }
    var completionRateState by remember { mutableStateOf(activity?.completionRate ?: "0%") }
    var statusState by remember { mutableStateOf(activity?.getStatusName(statusList) ?: statusList.firstOrNull()?.name.orEmpty()) }
    var priorityState by remember { mutableStateOf(if (activity != null) Utils.getPriorityName(activity.priority) else "Medium") }

    val (day, month, year) = remember(activity) {
        val dateString = activity?.targetDate ?: ""
        when {
            dateString.contains("/") -> { val parts = dateString.split("/"); Triple(parts.getOrNull(0) ?: "", parts.getOrNull(1) ?: "", parts.getOrNull(2) ?: "") }
            dateString.contains("-") -> { val parts = dateString.split("-"); Triple(parts.getOrNull(2) ?: "", parts.getOrNull(1) ?: "", parts.getOrNull(0) ?: "") }
            else -> Triple("", "", "")
        }
    }
    var selectedDay by remember { mutableStateOf(day.padStart(2, '0').takeIf { it != "00" } ?: "") }
    var selectedMonth by remember { mutableStateOf(month.padStart(2, '0').takeIf { it != "00" } ?: "") }
    var selectedYear by remember { mutableStateOf(year) }

    var priorityExpanded by remember { mutableStateOf(false) }
    var staffExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }
    var selectedTabIndex by remember { mutableStateOf(0) }
    val dropdownColors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = SoftGray, focusedContainerColor = Color.White, unfocusedBorderColor = Color.Transparent, focusedBorderColor = MutedBlue)

    val currentChannel = remember(channelState, channelList) { channelList.find { it.name == channelState } }
    val filteredSubChannels = remember(currentChannel, subChannelList) { currentChannel?.let { ch -> subChannelList.filter { it.channelId == ch.id } } ?: emptyList() }

    val currentCategory = remember(categoryState, categoryList) { categoryList.find { it.name == categoryState } }
    val filteredSubCategories = remember(currentCategory, subCategoryList) { currentCategory?.let { cat -> subCategoryList.filter { it.categoryId == cat.id } } ?: emptyList() }

    val currentSubCategory = remember(subCategoryState, subCategoryList) { subCategoryList.find { it.name == subCategoryState } }
    val filteredSubCategories2 = remember(currentSubCategory, subCategory2List) { currentSubCategory?.let { sub -> subCategory2List.filter { it.subCategoryId == sub.id } } ?: emptyList() }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp).background(Color.White, RoundedCornerShape(12.dp)).graphicsLayer(shadowElevation = 2f).padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text(if (activity != null) "Action ID: ${activity.actionNumber}" else "New Action Profile", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = DarkBlueGray)
                if (activity == null) Text("ID will be auto-generated upon saving", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }
            if (activity != null) Surface(color = Utils.getStatusColor(statusState).copy(alpha = 0.1f), shape = RoundedCornerShape(6.dp)) { Text(statusState.uppercase(), modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), style = MaterialTheme.typography.labelMedium, color = Utils.getStatusColor(statusState), fontWeight = FontWeight.ExtraBold) }
        }
        HorizontalDivider(color = BorderGray, modifier = Modifier.padding(bottom = 16.dp))
        TabRow(selectedTabIndex = selectedTabIndex, modifier = Modifier.padding(bottom = 24.dp), containerColor = Color.White, contentColor = MutedBlue) {
            listOf("Action Information", "Action Details").forEachIndexed { index, title -> Tab(selected = selectedTabIndex == index, onClick = { selectedTabIndex = index }, text = { Text(title, fontWeight = FontWeight.Bold) }) }
        }
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            if (selectedTabIndex == 0) {
                Text("Information Overview", style = MaterialTheme.typography.titleLarge, color = DarkBlueGray, fontWeight = FontWeight.ExtraBold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    ExposedDropdownMenuBox(expanded = priorityExpanded, onExpandedChange = { priorityExpanded = it }, modifier = Modifier.weight(1f)) {
                        OutlinedTextField(value = priorityState, onValueChange = {}, readOnly = true, label = { Text("Priority Level") }, leadingIcon = { Icon(Icons.Default.Warning, null, tint = if (priorityState == "High") Color(0xFFE67E22) else MutedBlue) }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = priorityExpanded) }, modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(), shape = RoundedCornerShape(8.dp), colors = dropdownColors)
                        ExposedDropdownMenu(expanded = priorityExpanded, onDismissRequest = { priorityExpanded = false }, modifier = Modifier.background(Color.White)) { listOf("High", "Medium", "Low").forEach { p -> DropdownMenuItem(text = { Text(p, color = if (p == "High") Color(0xFFE67E22) else Color.Unspecified) }, onClick = { priorityState = p; priorityExpanded = false }) } }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                }
                Column {
                    Text("Target Date (Required)", style = MaterialTheme.typography.labelMedium, color = MutedBlue, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(modifier = Modifier.weight(1f)) {
                            var dayExpanded by remember { mutableStateOf(false) }
                            OutlinedTextField(value = selectedDay, onValueChange = {}, readOnly = true, label = { Text("Day") }, trailingIcon = { IconButton(onClick = { dayExpanded = true }) { Icon(Icons.Default.ArrowDropDown, null) } }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), colors = dropdownColors)
                            DropdownMenu(expanded = dayExpanded, onDismissRequest = { dayExpanded = false }, modifier = Modifier.background(Color.White)) { (1..31).forEach { d -> val dString = d.toString().padStart(2, '0'); DropdownMenuItem(text = { Text(dString) }, onClick = { selectedDay = dString; dayExpanded = false }) } }
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            var monthExpanded by remember { mutableStateOf(false) }
                            OutlinedTextField(value = selectedMonth, onValueChange = {}, readOnly = true, label = { Text("Month") }, trailingIcon = { IconButton(onClick = { monthExpanded = true }) { Icon(Icons.Default.ArrowDropDown, null) } }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), colors = dropdownColors)
                            DropdownMenu(expanded = monthExpanded, onDismissRequest = { monthExpanded = false }, modifier = Modifier.background(Color.White)) { (1..12).forEach { m -> val mString = m.toString().padStart(2, '0'); DropdownMenuItem(text = { Text(mString) }, onClick = { selectedMonth = mString; monthExpanded = false }) } }
                        }
                        Box(modifier = Modifier.weight(1.2f)) {
                            var yearExpanded by remember { mutableStateOf(false) }
                            OutlinedTextField(value = selectedYear, onValueChange = {}, readOnly = true, label = { Text("Year") }, trailingIcon = { IconButton(onClick = { yearExpanded = true }) { Icon(Icons.Default.ArrowDropDown, null) } }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), colors = dropdownColors)
                            DropdownMenu(expanded = yearExpanded, onDismissRequest = { yearExpanded = false }, modifier = Modifier.background(Color.White)) { (1995..2050).forEach { y -> DropdownMenuItem(text = { Text(y.toString()) }, onClick = { selectedYear = y.toString(); yearExpanded = false }) } }
                        }
                    }
                }
                OutlinedTextField(value = descState, onValueChange = { descState = it }, label = { Text("Task Description (Required)") }, modifier = Modifier.fillMaxWidth(), leadingIcon = { Icon(Icons.Default.Info, null, tint = MutedBlue) }, minLines = 5, shape = RoundedCornerShape(8.dp), colors = dropdownColors)
            } else {
                Text("Core Details", style = MaterialTheme.typography.titleLarge, color = DarkBlueGray, fontWeight = FontWeight.ExtraBold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    val isCreator = currentUser?.staffId == activity?.assignedById
                    val isAssignee = activity?.assignedTo?.contains(currentUser?.staffId) == true
                    val canEditAssignees = isCreator || activity == null

                    ExposedDropdownMenuBox(
                        expanded = if (canEditAssignees) staffExpanded else false,
                        onExpandedChange = { if (canEditAssignees) staffExpanded = it },
                        modifier = Modifier.weight(1f)
                    ) {
                        val filteredAssigneesForDisplay = if (isAssignee && !isCreator) {
                            assignedToState.filter { it == currentUser?.staffId }
                        } else {
                            assignedToState
                        }
                        val currentNames = filteredAssigneesForDisplay.resolveStaffNames(staffList).joinToString(", ")
                        OutlinedTextField(
                            value = currentNames,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Leads Responsible (Required)") },
                            leadingIcon = { Icon(Icons.Default.Person, null, tint = MutedBlue) },
                            trailingIcon = if (canEditAssignees) { { ExposedDropdownMenuDefaults.TrailingIcon(expanded = staffExpanded) } } else null,
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(), 
                            shape = RoundedCornerShape(8.dp), 
                            colors = dropdownColors,
                            enabled = canEditAssignees
                        )
                        if (canEditAssignees) {
                            ExposedDropdownMenu(expanded = staffExpanded, onDismissRequest = { staffExpanded = false }, modifier = Modifier.background(Color.White)) { staffList.forEach { staff -> val isSelected = assignedToState.contains(staff.id); DropdownMenuItem(text = { Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(checked = isSelected, onCheckedChange = null, colors = CheckboxDefaults.colors(checkedColor = MutedBlue)); Spacer(Modifier.width(8.dp)); Text(staff.name) } }, onClick = { assignedToState = if (isSelected) assignedToState - staff.id else assignedToState + staff.id }) } }
                        }
                    }
                    ExposedDropdownMenuBox(expanded = statusExpanded, onExpandedChange = { statusExpanded = it }, modifier = Modifier.weight(1f)) {
                        OutlinedTextField(value = statusState, onValueChange = {}, readOnly = true, label = { Text("Action Status") }, leadingIcon = { Icon(Icons.Default.Star, null, tint = MutedBlue) }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) }, modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(), shape = RoundedCornerShape(8.dp), colors = dropdownColors)
                        ExposedDropdownMenu(expanded = statusExpanded, onDismissRequest = { statusExpanded = false }, modifier = Modifier.background(Color.White)) { 
                            val statusNames = if (statusList.isEmpty()) listOf("assigned", "in progress", "finished", "cancelled") else statusList.map { it.name }
                            statusNames.forEach { status -> DropdownMenuItem(text = { Text(status) }, onClick = { statusState = status; statusExpanded = false; if (status.equals("finished", ignoreCase = true)) completionRateState = "100%" else if (status.equals("assigned", ignoreCase = true) && completionRateState == "100%") completionRateState = "0%" }) } 
                        }
                    }
                }
                Text("Channel & Categorization", style = MaterialTheme.typography.titleLarge, color = DarkBlueGray, fontWeight = FontWeight.ExtraBold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    FormDropdownSearchable(
                        label = "Channel (Required)",
                        selected = channelState,
                        options = channelList.map { it.name },
                        onSelect = { name -> 
                            channelState = name
                            subChannelState = "" 
                        },
                        modifier = Modifier.weight(1f)
                    )
                    FormDropdownSearchable(
                        label = "Sub-Channel (Required)",
                        selected = subChannelState,
                        options = filteredSubChannels.map { it.name },
                        onSelect = { subChannelState = it },
                        modifier = Modifier.weight(1f),
                        placeholder = if (channelState.isBlank()) "Select channel first" else ""
                    )
                }
                FormDropdownSearchable(
                    label = "Category (Required)",
                    selected = categoryState,
                    options = categoryList.map { it.name },
                    onSelect = { name -> 
                        categoryState = name
                        subCategoryState = ""
                        subCategory2State = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    FormDropdownSearchable(
                        label = "Sub-Category (Required)",
                        selected = subCategoryState,
                        options = filteredSubCategories.map { it.name },
                        onSelect = { name -> 
                            subCategoryState = name
                            subCategory2State = ""
                        },
                        modifier = Modifier.weight(1f),
                        placeholder = if (categoryState.isBlank()) "Select category first" else ""
                    )
                    FormDropdownSearchable(
                        label = "Sub-Category 2",
                        selected = subCategory2State,
                        options = filteredSubCategories2.map { it.name },
                        onSelect = { subCategory2State = it },
                        modifier = Modifier.weight(1f),
                        placeholder = if (subCategoryState.isBlank()) "Select sub-category first" else ""
                    )
                }
                Text("Progress & Feedback", style = MaterialTheme.typography.titleLarge, color = DarkBlueGray, fontWeight = FontWeight.ExtraBold)
                OutlinedTextField(
                    value = completionRateState, 
                    onValueChange = { 
                        // Allow only numbers and %
                        val filtered = it.filter { char -> char.isDigit() || char == '%' }
                        completionRateState = filtered 
                    }, 
                    label = { Text("Progress (%)") }, 
                    modifier = Modifier.fillMaxWidth(), 
                    shape = RoundedCornerShape(8.dp), 
                    colors = dropdownColors, 
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
            Spacer(Modifier.height(24.dp))
        }
        Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = MutedBlue), modifier = Modifier.padding(bottom = 12.dp)) { Text("Cancel") }
            Spacer(Modifier.width(16.dp))
            Button(
                enabled = assignedToState.isNotEmpty() && descState.isNotBlank() && channelState.isNotBlank() && subChannelState.isNotBlank() && categoryState.isNotBlank() && subCategoryState.isNotBlank() && selectedDay.isNotEmpty() && selectedMonth.isNotEmpty() && selectedYear.isNotEmpty(), 
                onClick = { 
                    val updatedActivity = (activity ?: Activity()).copy(
                        actionNumber = activity?.actionNumber ?: "",
                        assignedTo = assignedToState,
                        description = descState,
                        channel = channelList.find { it.name == channelState }?.id ?: 0,
                        subChannel = subChannelList.find { it.name == subChannelState }?.id ?: 0,
                        category = categoryList.find { it.name == categoryState }?.id ?: 0,
                        subCategory = subCategoryList.find { it.name == subCategoryState }?.id ?: 0,
                        subCategory2 = subCategory2List.find { it.name == subCategory2State }?.id ?: 0,
                        completionRate = if (completionRateState.endsWith("%")) completionRateState else "$completionRateState%",
                        actionStatus = statusList.find { it.name == statusState }?.id ?: 1,
                        targetDate = "$selectedYear-$selectedMonth-$selectedDay",
                        priority = Utils.getPriorityId(priorityState)
                    )
                    onConfirm(updatedActivity)
                }, 
                colors = ButtonDefaults.buttonColors(containerColor = MutedBlue), 
                shape = RoundedCornerShape(8.dp), 
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) { Text("Save Action Profile", fontWeight = FontWeight.Bold) }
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
            Column(modifier = Modifier.fillMaxSize()) {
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
                    modifier = Modifier.weight(1f).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeading("IDENTIFIERS & PRIORITY")
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        FilterTextFieldStyled("Action-ID", actionId, onActionIdChange, Icons.Default.Info, Modifier.weight(1f))
                        FilterTextFieldStyled("Rate (%)", completionRate, onCompletionRateChange, Icons.Default.Star, Modifier.weight(1f))
                        FilterDropdownStyled("Priority", selectedPriority, priorityOptions, onPriorityChange, Icons.Default.Warning, Modifier.weight(1f))
                    }

                    SectionHeading("STATUS & DATES")
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        FilterDropdownStyled("Status", selectedStatus, statusOptions, onStatusChange, Icons.Default.Star, Modifier.weight(1f))
                        FilterDateRangeFieldStyled("Target Period", startDate, endDate, onOpenDatePicker, Modifier.weight(2f))
                    }

                    SectionHeading("RESPONSIBILITY")
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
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
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        FilterDropdownStyled("Channel", selectedChannel, channelOptions, onChannelChange, Icons.Default.Info, Modifier.weight(1f))
                        FilterDropdownStyled("Category", selectedCategory, categoryOptions, onCategoryChange, Icons.AutoMirrored.Filled.List, Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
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

@Composable
fun FilterTextFieldStyled(label: String, value: String, onValueChange: (String) -> Unit, icon: ImageVector, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.heightIn(min = 44.dp),
        label = { Text(label, fontSize = 9.sp, color = MutedBlue, fontWeight = FontWeight.Bold) },
        leadingIcon = { Icon(icon, null, tint = MutedBlue, modifier = Modifier.size(16.dp)) },
        singleLine = true,
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = Color.White,
            focusedContainerColor = Color.White,
            unfocusedBorderColor = BorderGray,
            focusedBorderColor = MutedBlue,
            cursorColor = MutedBlue
        ),
        textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterDropdownStyled(label: String, selected: String, options: List<String>, onSelect: (String) -> Unit, icon: ImageVector, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    val filteredOptions = remember(searchText, options) {
        if (searchText.isBlank()) options
        else options.filter { it.contains(searchText, ignoreCase = true) }
    }

    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }, modifier = modifier) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label, fontSize = 9.sp, color = MutedBlue, fontWeight = FontWeight.Bold) },
            leadingIcon = { Icon(icon, null, tint = MutedBlue, modifier = Modifier.size(16.dp)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth().heightIn(min = 44.dp),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White,
                unfocusedBorderColor = BorderGray,
                focusedBorderColor = MutedBlue
            ),
            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { 
                expanded = false 
                searchText = ""
            },
            modifier = Modifier.background(Color.White)
        ) {
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp).fillMaxWidth(),
                placeholder = { Text("Search...", fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Search, null, modifier = Modifier.size(16.dp)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = SoftGray,
                    focusedContainerColor = Color.White,
                    unfocusedBorderColor = BorderGray,
                    focusedBorderColor = MutedBlue
                ),
                textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
            )

            HorizontalDivider(color = BorderGray.copy(alpha = 0.5f))

            Column(modifier = Modifier.heightIn(max = 250.dp).verticalScroll(rememberScrollState())) {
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterMultiSelectDropdownStyled(
    label: String,
    selectedItems: List<String>,
    options: List<String>,
    onToggleSelection: (String) -> Unit,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    val filteredOptions = remember(searchText, options) {
        if (searchText.isBlank()) options
        else options.filter { it.contains(searchText, ignoreCase = true) }
    }

    val displayValue = when {
        selectedItems.isEmpty() -> "All"
        selectedItems.size == 1 -> selectedItems.first()
        else -> "${selectedItems.size} selected"
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = displayValue,
            onValueChange = {},
            readOnly = true,
            label = { Text(label, fontSize = 9.sp, color = MutedBlue, fontWeight = FontWeight.Bold) },
            leadingIcon = { Icon(icon, null, tint = MutedBlue, modifier = Modifier.size(16.dp)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth().heightIn(min = 44.dp),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White,
                unfocusedBorderColor = BorderGray,
                focusedBorderColor = MutedBlue
            ),
            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { 
                expanded = false 
                searchText = ""
            },
            modifier = Modifier.background(Color.White)
        ) {
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp).fillMaxWidth(),
                placeholder = { Text("Search staff...", fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Search, null, modifier = Modifier.size(16.dp)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = SoftGray,
                    focusedContainerColor = Color.White,
                    unfocusedBorderColor = BorderGray,
                    focusedBorderColor = MutedBlue
                ),
                textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
            )

            HorizontalDivider(color = BorderGray.copy(alpha = 0.5f))

            Column(modifier = Modifier.heightIn(max = 250.dp).verticalScroll(rememberScrollState())) {
                if (filteredOptions.isEmpty()) {
                    DropdownMenuItem(text = { Text("No results", fontSize = 12.sp, color = Color.Gray) }, onClick = {})
                } else {
                    filteredOptions.forEach { option ->
                        val isSelected = selectedItems.contains(option)
                        DropdownMenuItem(
                            text = { 
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = isSelected,
                                        onCheckedChange = null,
                                        colors = CheckboxDefaults.colors(checkedColor = MutedBlue)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(option, fontSize = 12.sp, color = DarkBlueGray)
                                }
                            },
                            onClick = { onToggleSelection(option) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FilterDateRangeFieldStyled(
    label: String,
    startDate: Long?,
    endDate: Long?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateText = remember(startDate, endDate) {
        when {
            startDate == null && endDate == null -> "Select Period"
            startDate != null && endDate != null && startDate == endDate -> Utils.formatDate(startDate)
            startDate != null && endDate != null -> "${Utils.formatDate(startDate)} - ${Utils.formatDate(endDate)}"
            startDate != null -> "From: ${Utils.formatDate(startDate)}"
            else -> "To: ${Utils.formatDate(endDate!!)}"
        }
    }

    Box(modifier = modifier) {
        OutlinedTextField(
            value = dateText,
            onValueChange = {},
            readOnly = true,
            label = { Text(label, fontSize = 9.sp, color = MutedBlue, fontWeight = FontWeight.Bold) },
            leadingIcon = { Icon(Icons.Default.DateRange, null, tint = MutedBlue, modifier = Modifier.size(16.dp)) },
            trailingIcon = { Icon(Icons.Default.KeyboardArrowDown, null, tint = MutedBlue, modifier = Modifier.size(16.dp)) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White,
                unfocusedBorderColor = BorderGray,
                focusedBorderColor = MutedBlue
            ),
            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(8.dp))
                .clickable { onClick() }
        )
    }
}

@Composable
fun SimpleVerticalScrollbar(
    listState: LazyListState,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    
    BoxWithConstraints(
        modifier = modifier
            .fillMaxHeight()
            .width(10.dp)
            .background(Color.Black.copy(alpha = 0.05f), RoundedCornerShape(5.dp))
    ) {
        val totalItems = listState.layoutInfo.totalItemsCount
        if (totalItems == 0) return@BoxWithConstraints

        val visibleItems = listState.layoutInfo.visibleItemsInfo.size
        val firstVisible = listState.firstVisibleItemIndex

        val trackHeight = maxHeight
        val thumbHeight = (trackHeight * (visibleItems.toFloat() / totalItems)).coerceAtLeast(40.dp)
        val scrollableHeight = trackHeight - thumbHeight
        
        // Calculate thumb offset based on first visible item
        val thumbOffset = if (totalItems > visibleItems) {
            val progress = firstVisible.toFloat() / (totalItems - visibleItems)
            scrollableHeight * progress.coerceIn(0f, 1f)
        } else 0.dp

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(thumbHeight)
                .offset(y = thumbOffset)
                .background(Color.Gray.copy(alpha = 0.6f), RoundedCornerShape(5.dp))
        )
        
        // Invisible overlay for the full track to handle dragging
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(totalItems, trackHeight) {
                    val trackHeightPx = size.height.toFloat()
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        // Calculate target position in the list based on click/drag Y relative to track
                        val positionY = change.position.y
                        val ratio = (positionY / trackHeightPx).coerceIn(0f, 1f)
                        val targetIndex = (ratio * totalItems).toInt()
                        
                        coroutineScope.launch {
                            listState.scrollToItem(targetIndex.coerceIn(0, (totalItems - 1).coerceAtLeast(0)))
                        }
                    }
                }
        )
    }
}

