package com.example.internship_project

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
        ) {
            Text(
                "Dashboard Login",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
        }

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
fun ActivityDashboard(
    activities: List<Activity>,
    statusList: List<Status>,
    showPercentages: Boolean,
    onTogglePercentages: (Boolean) -> Unit,
    onStatusSelect: (String) -> Unit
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
            onClick = { onStatusSelect(status.name) }
        )
    }

    val overdueCount = activities.count {
        val statusName = it.getStatusName(statusList).lowercase()
        !listOf("finished", "cancelled").contains(statusName) && Utils.isOverdue(it.targetDate)
    }
    val highPriorityCount = activities.count {
        val statusName = it.getStatusName(statusList).lowercase()
        it.priority == 1 && !listOf("finished", "cancelled").contains(statusName)
    }

    Surface(color = Color.White, modifier = Modifier.fillMaxWidth().graphicsLayer(shadowElevation = 2f)) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Text("Show Percentages", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                Spacer(Modifier.width(8.dp))
                Switch(
                    checked = showPercentages,
                    onCheckedChange = onTogglePercentages,
                    scale = 0.7f
                )
            }

            Row(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 36.dp, top = 12.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MultiSegmentCircularProgress(
                    segments = segments,
                    totalValue = total.toString(),
                    totalLabel = "TOTAL",
                    onTotalClick = { onStatusSelect("All") },
                    modifier = Modifier.size(120.dp)
                )

                Spacer(Modifier.width(48.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    segments.forEach { segment ->
                        DashboardLegendItem(segment, showPercentages)
                    }

                    if (overdueCount > 0) {
                        val percentage = (overdueCount * 100) / total.coerceAtLeast(1)
                        DashboardLegendItem(
                            DashboardSegment("OVERDUE", overdueCount, percentage, Color(0xFFE74C3C)) { onStatusSelect("Overdue") },
                            showPercentages
                        )
                    }
                    if (highPriorityCount > 0) {
                        val percentage = (highPriorityCount * 100) / total.coerceAtLeast(1)
                        DashboardLegendItem(
                            DashboardSegment("URGENT", highPriorityCount, percentage, Color(0xFFE67E22)) { onStatusSelect("Urgent") },
                            showPercentages
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MultiSegmentCircularProgress(
    segments: List<DashboardSegment>,
    totalValue: String,
    totalLabel: String,
    onTotalClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(contentAlignment = Alignment.Center, modifier = modifier.clickable { onTotalClick() }) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 10.dp.toPx()
            var startAngle = -90f
            val totalCount = segments.sumOf { it.count }.coerceAtLeast(1)

            // Draw background circle
            drawArc(
                color = SoftGray,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            segments.forEach { segment ->
                val sweepAngle = if (segment.count > 0) 360f * (segment.count.toFloat() / totalCount) else 0f
                if (sweepAngle > 0) {
                    drawArc(
                        color = segment.color,
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    startAngle += sweepAngle
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = totalValue,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = DarkBlueGray
            )
            Text(
                text = totalLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MutedBlue,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 9.sp
            )
        }
    }
}

@Composable
fun DashboardLegendItem(segment: DashboardSegment, showPercentages: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clickable { segment.onClick() }.padding(vertical = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(segment.color)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = segment.label,
            style = MaterialTheme.typography.labelSmall,
            color = MutedBlue,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(90.dp)
        )
        Text(
            text = if (showPercentages) "${segment.percentage}%" else segment.count.toString(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold,
            color = DarkBlueGray,
            textAlign = TextAlign.End,
            modifier = Modifier.width(40.dp)
        )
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
    startDate: Long?,
    endDate: Long?,
    onOpenDatePicker: () -> Unit,
    selectedChannel: String,
    onChannelChange: (String) -> Unit,
    channelOptions: List<String>,
    selectedSubChannel: String,
    onSubChannelChange: (String) -> Unit,
    subChannelOptions: List<String>,
    selectedCategory: String,
    onCategoryChange: (String) -> Unit,
    categoryOptions: List<String>,
    selectedSubCategory: String,
    onSubCategoryChange: (String) -> Unit,
    subCategoryOptions: List<String>,
    selectedSubCategory2: String,
    onSubCategory2Change: (String) -> Unit,
    subCategory2Options: List<String>,
    statusOptions: List<String>,
    staffOptions: List<String>,
    onReset: () -> Unit,
    onExport: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Surface(color = Color.White, modifier = Modifier.fillMaxWidth().graphicsLayer(shadowElevation = 1f)) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = searchQuery, onValueChange = onSearchChange,
                    modifier = Modifier.weight(1f).heightIn(min = 40.dp),
                    placeholder = { Text("Search by description or ID...", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, null, modifier = Modifier.size(16.dp), tint = MutedBlue) },
                    singleLine = true, shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = SoftGray, focusedContainerColor = Color.White, unfocusedBorderColor = Color.Transparent, focusedBorderColor = MutedBlue),
                    textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                )
                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = { expanded = !expanded },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (expanded) MutedBlue else MutedBlue.copy(alpha = 0.1f),
                        contentColor = if (expanded) Color.White else MutedBlue
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.height(40.dp)
                ) {
                    Icon(if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.Settings, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Filters", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onReset,
                    colors = ButtonDefaults.buttonColors(containerColor = MutedBlue.copy(alpha = 0.1f), contentColor = MutedBlue),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.height(40.dp)
                ) {
                    Icon(Icons.Default.Refresh, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Reset", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onExport,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF27AE60).copy(alpha = 0.1f), contentColor = Color(0xFF27AE60)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.height(40.dp)
                ) {
                    Icon(Icons.Default.Share, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Export", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterDropdown("Status", selectedStatus, statusOptions, onStatusChange, Modifier.weight(1f))
                FilterDropdown("Lead", selectedStaff, staffOptions, onStaffChange, Modifier.weight(1f))

                val dateText = remember(startDate, endDate) {
                    if (startDate == null) "All Time"
                    else if (endDate == null) Utils.formatDate(startDate)
                    else "${Utils.formatDate(startDate)} - ${Utils.formatDate(endDate)}"
                }

                OutlinedTextField(
                    value = dateText,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Target Date", fontSize = 9.sp, color = MutedBlue) },
                    trailingIcon = { Icon(Icons.Default.DateRange, null, modifier = Modifier.clickable { onOpenDatePicker() }.size(16.dp), tint = MutedBlue) },
                    modifier = Modifier.weight(1f).clickable { onOpenDatePicker() }.heightIn(min = 40.dp),
                    textStyle = LocalTextStyle.current.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = SoftGray, focusedContainerColor = Color.White, unfocusedBorderColor = Color.Transparent, focusedBorderColor = MutedBlue)
                )

                FilterDropdown("Sort By", selectedSortOrder, listOf("Lately Added", "Firstly Added"), onSortOrderChange, Modifier.weight(1f))
            }

            AnimatedVisibility(visible = expanded) {
                Column {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterDropdownSearchable("Channel", selectedChannel, channelOptions, onChannelChange, Modifier.weight(1f))
                        FilterDropdownSearchable("Sub-Channel", selectedSubChannel, subChannelOptions, onSubChannelChange, Modifier.weight(1f))
                        FilterDropdownSearchable("Category", selectedCategory, categoryOptions, onCategoryChange, Modifier.weight(1f))
                        FilterDropdownSearchable("Sub-Category", selectedSubCategory, subCategoryOptions, onSubCategoryChange, Modifier.weight(1f))
                        FilterDropdownSearchable("Sub-Category 2", selectedSubCategory2, subCategory2Options, onSubCategory2Change, Modifier.weight(1f))
                    }
                }
            }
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
fun ActivityItem(
    activity: Activity,
    users: List<User>,
    staffList: List<Staff>,
    statusList: List<Status>,
    channelList: List<Channel>,
    subChannelList: List<SubChannel>,
    categoryList: List<Category>,
    subCategoryList: List<SubCategory>,
    subCategory2List: List<SubCategory2>,
    roleList: List<Role>,
    isExpanded: Boolean,
    currentUser: User?,
    history: List<ActionHistory>?,
    onToggleExpansion: () -> Unit,
    onEdit: (Activity) -> Unit,
    onDelete: (Activity) -> Unit,
    onViewHistory: (String) -> Unit,
    onAddAttachment: (String) -> Unit,
    onDeleteAttachment: (String) -> Unit,
    onOpenAttachment: (Attachment) -> Unit,
    onUpdateStaffProgress: (String, Int) -> Unit
) {
    val rotationState by animateFloatAsState(targetValue = if (isExpanded) 180f else 0f)
    val statusName = remember(activity.actionStatus, statusList) { activity.getStatusName(statusList) }
    val statusColor = Utils.getStatusColor(statusName)
    val isOverdueAction = remember(activity.targetDate, statusName) { !listOf("finished", "cancelled").contains(statusName.lowercase()) && Utils.isOverdue(activity.targetDate) }
    val isDueTodayAction = remember(activity.targetDate, statusName) { !listOf("finished", "cancelled").contains(statusName.lowercase()) && Utils.isDueToday(activity.targetDate) }
    val priorityColor = when(activity.priority) { 1 -> Color(0xFFE67E22); 3 -> Color(0xFF95A5A6); else -> MutedBlue }

    var editingStaff by remember { mutableStateOf<String?>(null) }
    var tempProgress by remember { mutableStateOf(0) }

    val assignedToNames = remember(activity.assignedTo, staffList) {
        activity.getAssignedToNames(staffList).joinToString(", ")
    }

    Card(
        modifier = Modifier.fillMaxWidth().clickable { onToggleExpansion() },
        elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 4.dp else 1.dp),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Max)) {
            Box(modifier = Modifier.fillMaxHeight().width(4.dp).background(statusColor))
            Column(modifier = Modifier.padding(14.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(activity.actionNumber, style = MaterialTheme.typography.labelMedium, color = MutedBlue, fontWeight = FontWeight.ExtraBold)
                            if (activity.priority == 1) Surface(color = Color(0xFFE67E22), shape = RoundedCornerShape(4.dp)) { Text("URGENT", modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp), style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 9.sp) }
                            if (isOverdueAction) Surface(color = Color(0xFFE74C3C).copy(alpha = 0.1f), shape = RoundedCornerShape(4.dp)) { Text("OVERDUE", modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp), style = MaterialTheme.typography.labelSmall, color = Color(0xFFE74C3C), fontWeight = FontWeight.Bold, fontSize = 9.sp) }
                            else if (isDueTodayAction) Surface(color = Color(0xFFF1C40F).copy(alpha = 0.1f), shape = RoundedCornerShape(4.dp)) { Text("DUE TODAY", modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp), style = MaterialTheme.typography.labelSmall, color = Color(0xFFD4AC0D), fontWeight = FontWeight.Bold, fontSize = 9.sp) }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(activity.description, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkBlueGray, maxLines = if (isExpanded) Int.MAX_VALUE else 1, overflow = TextOverflow.Ellipsis, lineHeight = 20.sp)

                        if (!isExpanded) {
                            Row(modifier = Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Person, null, modifier = Modifier.size(14.dp), tint = MutedBlue)
                                    Spacer(Modifier.width(4.dp))
                                    Text(assignedToNames.ifBlank { "Unassigned" }, style = MaterialTheme.typography.bodySmall, color = Color.Gray, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.DateRange, null, modifier = Modifier.size(14.dp), tint = MutedBlue)
                                    Spacer(Modifier.width(4.dp))
                                    Text(activity.targetDate, style = MaterialTheme.typography.bodySmall, color = if (isOverdueAction) Color(0xFFE74C3C) else Color.Gray, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = SoftGray, shape = CircleShape) {
                            IconButton(onClick = { onViewHistory(activity.actionNumber) }, modifier = Modifier.size(28.dp)) { Icon(Icons.AutoMirrored.Filled.List, "History", tint = MutedBlue, modifier = Modifier.size(16.dp)) }
                        }
                        Spacer(Modifier.width(6.6.dp))
                        Surface(color = SoftGray, shape = CircleShape) {
                            IconButton(onClick = { onEdit(activity) }, modifier = Modifier.size(28.dp)) { Icon(Icons.Default.Edit, "Edit", tint = MutedBlue, modifier = Modifier.size(16.dp)) }
                        }
                        Spacer(Modifier.width(6.6.dp))
                        Surface(color = Color(0xFFE74C3C).copy(alpha = 0.1f), shape = CircleShape) {
                            IconButton(onClick = { onDelete(activity) }, modifier = Modifier.size(28.dp)) { Icon(Icons.Default.Delete, "Delete", tint = Color(0xFFE74C3C), modifier = Modifier.size(16.dp)) }
                        }
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Default.ArrowDropDown, null, modifier = Modifier.rotate(rotationState).size(24.dp), tint = Color.Gray)
                    }
                }

                AnimatedVisibility(visible = isExpanded) {
                    Column(modifier = Modifier.padding(top = 16.dp)) {
                        val rateInt = activity.completionRate.replace("%", "").toIntOrNull() ?: 0
                        var editingAggregated by remember { mutableStateOf(false) }
                        var tempAggregatedProgress by remember { mutableStateOf(rateInt) }

                        Surface(color = SoftGray, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("AGGREGATED PROGRESS", style = MaterialTheme.typography.labelSmall, color = MutedBlue, fontWeight = FontWeight.ExtraBold, fontSize = 9.sp)
                                    
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (editingAggregated) {
                                            Text("$tempAggregatedProgress%", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.ExtraBold, color = DarkBlueGray)
                                            Spacer(Modifier.width(8.dp))
                                            IconButton(onClick = { 
                                                onUpdateStaffProgress("AGGREGATED", tempAggregatedProgress)
                                                editingAggregated = false 
                                            }, modifier = Modifier.size(20.dp)) {
                                                Icon(Icons.Default.Check, null, tint = Color(0xFF27AE60), modifier = Modifier.size(16.dp))
                                            }
                                            IconButton(onClick = { editingAggregated = false }, modifier = Modifier.size(20.dp)) {
                                                Icon(Icons.Default.Close, null, tint = Color(0xFFE74C3C), modifier = Modifier.size(16.dp))
                                            }
                                        } else {
                                            Text(activity.completionRate, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.ExtraBold, color = if (rateInt >= 100) Color(0xFF27AE60) else DarkBlueGray)
                                            Spacer(Modifier.width(8.dp))
                                            IconButton(onClick = { 
                                                tempAggregatedProgress = rateInt
                                                editingAggregated = true 
                                            }, modifier = Modifier.size(20.dp)) {
                                                Icon(Icons.Default.Edit, null, tint = MutedBlue, modifier = Modifier.size(14.dp))
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                if (editingAggregated) {
                                    Slider(
                                        value = tempAggregatedProgress.toFloat(),
                                        onValueChange = { tempAggregatedProgress = it.toInt() },
                                        valueRange = 0f..100f,
                                        modifier = Modifier.height(24.dp),
                                        colors = SliderDefaults.colors(thumbColor = MutedBlue, activeTrackColor = MutedBlue)
                                    )
                                } else {
                                    LinearProgressIndicator(
                                        progress = { (rateInt / 100f).coerceIn(0f, 1f) },
                                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                                        color = if (rateInt >= 100) Color(0xFF27AE60) else MutedBlue,
                                        trackColor = Color.White
                                    )
                                }
                            }
                        }

                        if (activity.assignedTo.isNotEmpty()) {
                            SectionHeading("CONTRIBUTION TRACKING")
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                activity.assignedTo.forEach { staffId ->
                                    val progress = activity.staffProgress[staffId] ?: 0
                                    val staffName = staffList.find { it.id.trim() == staffId.trim() }?.fullName ?: staffId
                                    
                                    val isMe = if (currentUser == null) {
                                        staffId.equals("Anonymous", ignoreCase = true) || staffName.equals("Anonymous", ignoreCase = true)
                                    } else {
                                        currentUser.fullName.equals(staffName, ignoreCase = true) || currentUser.staffId == staffId
                                    }
                                    
                                    val isAdmin = currentUser?.let { user ->
                                        roleList.find { it.id == user.roleId }?.name?.lowercase()?.contains("admin") == true
                                    } ?: false
                                    val canEdit = isMe || isAdmin
                                    val isEditing = editingStaff == staffId

                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(staffName, style = MaterialTheme.typography.labelMedium, fontWeight = if (isMe) FontWeight.Bold else FontWeight.Medium, color = if (isMe) MutedBlue else DarkBlueGray)
                                            if (isMe) Text(" (YOU)", style = MaterialTheme.typography.labelSmall, color = MutedBlue, fontWeight = FontWeight.Bold)
                                            Spacer(Modifier.weight(1f))
                                            Text(if (isEditing) "$tempProgress%" else "$progress%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)

                                            if (canEdit) {
                                                if (isEditing) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                        TextButton(
                                                            onClick = {
                                                                onUpdateStaffProgress(staffId, tempProgress)
                                                                editingStaff = null
                                                            },
                                                            contentPadding = PaddingValues(horizontal = 8.dp)
                                                        ) {
                                                            Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp))
                                                            Spacer(Modifier.width(4.dp))
                                                            Text("Apply", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                        }
                                                        IconButton(onClick = { editingStaff = null }, modifier = Modifier.size(24.dp)) {
                                                            Icon(Icons.Default.Close, "Cancel", tint = Color(0xFFE74C3C), modifier = Modifier.size(16.dp))
                                                        }
                                                    }
                                                } else {
                                                    Button(
                                                        onClick = {
                                                            editingStaff = staffId
                                                            tempProgress = progress
                                                        },
                                                        modifier = Modifier.height(28.dp),
                                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                                        shape = RoundedCornerShape(6.dp),
                                                        colors = ButtonDefaults.buttonColors(containerColor = MutedBlue.copy(alpha = 0.1f), contentColor = MutedBlue)
                                                    ) {
                                                        Icon(Icons.Default.Edit, null, modifier = Modifier.size(14.dp))
                                                        Spacer(Modifier.width(6.6.dp))
                                                        Text("Update Progress", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                        if (isEditing) {
                                            Slider(
                                                value = tempProgress.toFloat(),
                                                onValueChange = { tempProgress = it.toInt() },
                                                valueRange = 0f..100f,
                                                modifier = Modifier.height(24.dp),
                                                colors = SliderDefaults.colors(thumbColor = MutedBlue, activeTrackColor = MutedBlue)
                                            )
                                        } else {
                                            LinearProgressIndicator(
                                                progress = { progress / 100f },
                                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).height(4.dp).clip(CircleShape),
                                                color = if (canEdit) MutedBlue else MutedBlue.copy(alpha = 0.6f),
                                                trackColor = SoftGray
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        SectionHeading("CORE INFORMATION")
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                DetailItem("Status", statusName.uppercase(), Icons.Default.Star, statusColor)
                                DetailItem("Assigned To", assignedToNames, Icons.Default.Person)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                DetailItem("Priority", Utils.getPriorityName(activity.priority), Icons.Default.Warning, priorityColor)
                                DetailItem("Deadline", activity.targetDate, Icons.Default.DateRange, if (isOverdueAction) Color(0xFFE74C3C) else MutedBlue)
                            }
                        }

                        SectionHeading("ORIGIN & CATEGORY")
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                val assignedByText = if (activity.assignedByName.isNotEmpty() || activity.assignedById.isNotEmpty()) {
                                    activity.assignedByName.ifBlank { activity.assignedById }
                                } else "Administrative"
                                val channelName = channelList.find { it.id == activity.channel }?.name ?: activity.channel.toString()
                                val subChannelName = subChannelList.find { it.id == activity.subChannel }?.name ?: activity.subChannel.toString()
                                DetailItem("Assigned By", assignedByText, Icons.Default.AccountCircle)
                                DetailItem("Channel", "$channelName ($subChannelName)", Icons.Default.Info)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                val updaterName = if (activity.lastUpdatedBy.equals("Anonymous", ignoreCase = true)) "Anonymous (Guest)" 
                                                  else users.find { it.staffId.trim() == activity.lastUpdatedBy.trim() }?.fullName ?: activity.lastUpdatedBy
                                if (updaterName.isNotEmpty()) DetailItem("Last Update", updaterName, Icons.Default.Edit)
                                val categoryName = categoryList.find { it.id == activity.category }?.name ?: activity.category.toString()
                                val subCategoryName = subCategoryList.find { it.id == activity.subCategory }?.name ?: activity.subCategory.toString()
                                val subCategory2Name = subCategory2List.find { it.id == activity.subCategory2 }?.name ?: activity.subCategory2.toString()
                                DetailItem("Category", "$categoryName > $subCategoryName", Icons.AutoMirrored.Filled.List)
                                DetailItem("Sub-Category 2", subCategory2Name, Icons.AutoMirrored.Filled.List)
                            }
                        }

                        if (activity.actionResponse.isNotEmpty()) {
                            SectionHeading("RESPONSE")
                            Surface(color = Color(0xFFF1F4F7), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(activity.actionResponse, style = MaterialTheme.typography.bodySmall, color = DarkBlueGray, lineHeight = 18.sp)
                                }
                            }
                        }

                        if (!history.isNullOrEmpty()) {
                            SectionHeading("ACTION HISTORY")
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                                history.take(5).forEach { record ->
                                    val creatorName = staffList.find { it.id.trim() == record.createdBy.trim() }?.fullName ?: record.createdBy
                                    Surface(color = SoftGray, shape = RoundedCornerShape(6.dp), modifier = Modifier.fillMaxWidth()) {
                                        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("Progress: ${record.completionRate}%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MutedBlue)
                                                Text("Modified by $creatorName", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                            }
                                            Text(record.updatedAt, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                        }
                                    }
                                }
                                TextButton(onClick = { onViewHistory(activity.actionNumber) }, modifier = Modifier.align(Alignment.End)) {
                                    Text("View Full History", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MutedBlue)
                                }
                            }
                        }

                        SectionHeading("ATTACHMENTS")
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Files (${activity.attachments.size})", style = MaterialTheme.typography.bodySmall, color = Color.Gray, fontWeight = FontWeight.Bold)
                            TextButton(onClick = { onAddAttachment(activity.actionNumber) }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                                Icon(Icons.Default.Add, null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add File", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (activity.attachments.isNotEmpty()) {
                            Column(modifier = Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                activity.attachments.forEach { attachment ->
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
    selectedActionId: String?,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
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
        }.sortedByDescending { record -> Utils.getTimestamp(record.updatedAt) ?: 0L }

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
                    val updaterName = staffList.find { it.id.trim() == record.updatedBy.trim() }?.fullName ?: record.updatedBy
                    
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
                                Text("Updated by: $updaterName", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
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
fun ActivityFormScreen(activity: Activity?, staffList: List<Staff>, statusList: List<Status>, channelList: List<Channel>, subChannelList: List<SubChannel>, categoryList: List<Category>, subCategoryList: List<SubCategory>, subCategory2List: List<SubCategory2>, onBack: () -> Unit, onConfirm: (Activity) -> Unit) {
    var descState by remember { mutableStateOf(activity?.description ?: "") }
    var assignedToState by remember { mutableStateOf(activity?.assignedTo ?: emptyList()) }
    var channelState by remember { mutableStateOf(if (activity != null) channelList.find { it.id == activity.channel }?.name ?: "" else "") }
    var subChannelState by remember { mutableStateOf(if (activity != null) subChannelList.find { it.id == activity.subChannel }?.name ?: "" else "") }
    var categoryState by remember { mutableStateOf(if (activity != null) categoryList.find { it.id == activity.category }?.name ?: "" else "") }
    var subCategoryState by remember { mutableStateOf(if (activity != null) subCategoryList.find { it.id == activity.subCategory }?.name ?: "" else "") }
    var subCategory2State by remember { mutableStateOf(if (activity != null) subCategory2List.find { it.id == activity.subCategory2 }?.name ?: "" else "") }
    var completionRateState by remember { mutableStateOf(activity?.completionRate ?: "0%") }
    var statusState by remember { mutableStateOf(if (activity != null) activity.getStatusName(statusList) else statusList.firstOrNull()?.name.orEmpty()) }
    var actionResponseState by remember { mutableStateOf(activity?.actionResponse ?: "") }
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

    var staffExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }
    var channelExpanded by remember { mutableStateOf(false) }
    var subChannelExpanded by remember { mutableStateOf(false) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var subCategoryExpanded by remember { mutableStateOf(false) }
    var subCategory2Expanded by remember { mutableStateOf(false) }
    var priorityExpanded by remember { mutableStateOf(false) }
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
                    ExposedDropdownMenuBox(expanded = staffExpanded, onExpandedChange = { staffExpanded = it }, modifier = Modifier.weight(1f)) {
                        val currentNames = assignedToState.resolveStaffNames(staffList).joinToString(", ")
                        OutlinedTextField(value = currentNames, onValueChange = {}, readOnly = true, label = { Text("Leads Responsible (Required)") }, leadingIcon = { Icon(Icons.Default.Person, null, tint = MutedBlue) }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = staffExpanded) }, modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(), shape = RoundedCornerShape(8.dp), colors = dropdownColors)
                        ExposedDropdownMenu(expanded = staffExpanded, onDismissRequest = { staffExpanded = false }, modifier = Modifier.background(Color.White)) { staffList.forEach { staff -> val isSelected = assignedToState.contains(staff.id); DropdownMenuItem(text = { Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(checked = isSelected, onCheckedChange = null, colors = CheckboxDefaults.colors(checkedColor = MutedBlue)); Spacer(Modifier.width(8.dp)); Text(staff.name) } }, onClick = { assignedToState = if (isSelected) assignedToState - staff.id else assignedToState + staff.id }) } }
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
                    ExposedDropdownMenuBox(expanded = channelExpanded, onExpandedChange = { channelExpanded = it }, modifier = Modifier.weight(1f)) {
                        OutlinedTextField(value = channelState, onValueChange = {}, readOnly = true, label = { Text("Channel (Required)") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = channelExpanded) }, modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(), shape = RoundedCornerShape(8.dp), colors = dropdownColors)
                        ExposedDropdownMenu(expanded = channelExpanded, onDismissRequest = { channelExpanded = false }, modifier = Modifier.background(Color.White)) { channelList.forEach { channel -> DropdownMenuItem(text = { Text(channel.name) }, onClick = { channelState = channel.name; subChannelState = ""; channelExpanded = false }) } }
                    }
                    ExposedDropdownMenuBox(expanded = subChannelExpanded, onExpandedChange = { subChannelExpanded = it }, modifier = Modifier.weight(1f)) {
                        OutlinedTextField(value = subChannelState, onValueChange = {}, readOnly = true, label = { Text("Sub-Channel (Required)") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subChannelExpanded) }, modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(), shape = RoundedCornerShape(8.dp), colors = dropdownColors, placeholder = { if (channelState.isBlank()) Text("Select channel first") })
                        ExposedDropdownMenu(expanded = subChannelExpanded, onDismissRequest = { subChannelExpanded = false }, modifier = Modifier.background(Color.White)) { if (filteredSubChannels.isEmpty()) DropdownMenuItem(text = { Text(if (channelState.isBlank()) "Select channel first" else "No sub-channels available", color = Color.Gray, fontSize = 12.sp) }, onClick = { subChannelExpanded = false }) else filteredSubChannels.forEach { sub -> DropdownMenuItem(text = { Text(sub.name) }, onClick = { subChannelState = sub.name; subChannelExpanded = false }) } }
                    }
                }
                ExposedDropdownMenuBox(expanded = categoryExpanded, onExpandedChange = { categoryExpanded = it }, modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(value = categoryState, onValueChange = {}, readOnly = true, label = { Text("Category (Required)") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) }, modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(), shape = RoundedCornerShape(8.dp), colors = dropdownColors)
                    ExposedDropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }, modifier = Modifier.background(Color.White)) { categoryList.forEach { cat -> DropdownMenuItem(text = { Text(cat.name) }, onClick = { categoryState = cat.name; subCategoryState = ""; categoryExpanded = false }) } }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    ExposedDropdownMenuBox(expanded = subCategoryExpanded, onExpandedChange = { subCategoryExpanded = it }, modifier = Modifier.weight(1f)) {
                        OutlinedTextField(value = subCategoryState, onValueChange = {}, readOnly = true, label = { Text("Sub-Category (Required)") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subCategoryExpanded) }, modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(), shape = RoundedCornerShape(8.dp), colors = dropdownColors, placeholder = { if (categoryState.isBlank()) Text("Select category first") })
                        ExposedDropdownMenu(expanded = subCategoryExpanded, onDismissRequest = { subCategoryExpanded = false }, modifier = Modifier.background(Color.White)) { if (filteredSubCategories.isEmpty()) DropdownMenuItem(text = { Text(if (categoryState.isBlank()) "Select category first" else "No sub-categories available", color = Color.Gray, fontSize = 12.sp) }, onClick = { subCategoryExpanded = false }) else filteredSubCategories.forEach { sub -> DropdownMenuItem(text = { Text(sub.name) }, onClick = { subCategoryState = sub.name; subCategoryExpanded = false }) } }
                    }
                    ExposedDropdownMenuBox(expanded = subCategory2Expanded, onExpandedChange = { subCategory2Expanded = it }, modifier = Modifier.weight(1f)) {
                        OutlinedTextField(value = subCategory2State, onValueChange = {}, readOnly = true, label = { Text("Sub-Category 2") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subCategory2Expanded) }, modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(), shape = RoundedCornerShape(8.dp), colors = dropdownColors, placeholder = { if (subCategoryState.isBlank()) Text("Select sub-category first") })
                        ExposedDropdownMenu(expanded = subCategory2Expanded, onDismissRequest = { subCategory2Expanded = false }, modifier = Modifier.background(Color.White)) { if (filteredSubCategories2.isEmpty()) DropdownMenuItem(text = { Text(if (subCategoryState.isBlank()) "Select sub-category first" else "No sub-category 2 available", color = Color.Gray, fontSize = 12.sp) }, onClick = { subCategory2Expanded = false }) else filteredSubCategories2.forEach { sub2 -> DropdownMenuItem(text = { Text(sub2.name) }, onClick = { subCategory2State = sub2.name; subCategory2Expanded = false }) } }
                    }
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
                OutlinedTextField(value = actionResponseState, onValueChange = { actionResponseState = it }, label = { Text("Action Response Detail") }, modifier = Modifier.fillMaxWidth(), minLines = 4, shape = RoundedCornerShape(8.dp), colors = dropdownColors)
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
                        targetDate = "$selectedDay/$selectedMonth/$selectedYear",
                        actionResponse = actionResponseState,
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
    onOpenStartDatePicker: () -> Unit,
    endDate: Long?,
    onOpenEndDatePicker: () -> Unit,
    selectedAssignedBy: String,
    onAssignedByChange: (String) -> Unit,
    selectedAssignedTo: String,
    onAssignedToChange: (String) -> Unit,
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
    onCancel: () -> Unit,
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
                        FilterDateFieldStyled("Start Date", startDate, onOpenStartDatePicker, Modifier.weight(1f))
                        FilterDateFieldStyled("End Date", endDate, onOpenEndDatePicker, Modifier.weight(1f))
                    }

                    SectionHeading("RESPONSIBILITY")
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        FilterDropdownStyled("Assigned By", selectedAssignedBy, staffOptions, onAssignedByChange, Icons.Default.AccountCircle, Modifier.weight(1f))
                        FilterDropdownStyled("Assigned To", selectedAssignedTo, staffOptions, onAssignedToChange, Icons.Default.Person, Modifier.weight(1f))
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
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onCancel,
                colors = ButtonDefaults.textButtonColors(contentColor = DarkBlueGray),
                modifier = Modifier.height(40.dp).padding(horizontal = 8.dp)
            ) {
                Text("Proceed with No Filters", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Spacer(Modifier.width(12.dp))
            Button(
                onClick = onApply,
                colors = ButtonDefaults.buttonColors(containerColor = MutedBlue),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.height(40.dp).width(140.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Apply Filters", fontWeight = FontWeight.Bold, fontSize = 13.sp)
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
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Color.White)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, fontSize = 12.sp, color = DarkBlueGray) },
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
fun FilterDateFieldStyled(label: String, date: Long?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val dateText = date?.let { Utils.formatDate(it) } ?: "Select"
    OutlinedTextField(
        value = dateText,
        onValueChange = {},
        readOnly = true,
        label = { Text(label, fontSize = 9.sp, color = MutedBlue, fontWeight = FontWeight.Bold) },
        leadingIcon = { Icon(Icons.Default.DateRange, null, tint = MutedBlue, modifier = Modifier.size(16.dp)) },
        trailingIcon = { Icon(Icons.Default.KeyboardArrowDown, null, tint = MutedBlue, modifier = Modifier.size(16.dp)) },
        modifier = modifier.heightIn(min = 44.dp).clickable { onClick() },
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = Color.White,
            focusedContainerColor = Color.White,
            unfocusedBorderColor = BorderGray,
            focusedBorderColor = MutedBlue
        ),
        textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium)
    )
}

