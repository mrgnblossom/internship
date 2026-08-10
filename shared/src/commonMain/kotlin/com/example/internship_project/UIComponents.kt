package com.example.internship_project

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val MutedBlue = Color(0xFF5F7D95)
private val DarkBlueGray = Color(0xFF2C3E50)
private val SoftGray = Color(0xFFF5F7F9)
private val BorderGray = Color(0xFFE0E6E9)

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
                Icon(Icons.Default.Lock, null, modifier = Modifier.size(64.dp), tint = MutedBlue)
                Text("Internal Action Dashboard", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center, color = DarkBlueGray)
                Text("Please sign in to continue", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = email, onValueChange = { email = it; error = null },
                    label = { Text("Email Address") }, modifier = Modifier.fillMaxWidth(),
                    singleLine = true, leadingIcon = { Icon(Icons.Default.Email, null, tint = MutedBlue) },
                    shape = RoundedCornerShape(8.dp)
                )
                OutlinedTextField(
                    value = password, onValueChange = { password = it; error = null },
                    label = { Text("Password") }, modifier = Modifier.fillMaxWidth(),
                    singleLine = true, visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    leadingIcon = { Icon(Icons.Default.Lock, null, tint = MutedBlue) },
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
                        val trimmedEmail = email.trim()
                        val trimmedPass = password.trim()
                        val user = users.find { 
                            it.email.trim().equals(trimmedEmail, ignoreCase = true) && 
                            it.password.trim() == trimmedPass 
                        }
                        if (user != null) onLoginSuccess(user) else error = "Invalid email or password"
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MutedBlue)
                ) { Text("SIGN IN", fontWeight = FontWeight.Bold) }
                Text(
                    "Proceed without credentials",
                    modifier = Modifier.clickable { onProceedAsGuest() }.padding(8.dp),
                    style = MaterialTheme.typography.bodyMedium.copy(color = MutedBlue, textDecoration = TextDecoration.Underline)
                )
                if (users.isEmpty()) {
                    Text("Fetching credentials...", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }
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
    categories: List<Category>,
    selectedCategory: String,
    onCategorySelect: (String) -> Unit,
    subCategories: List<SubCategory>,
    selectedSubCategory: String,
    onSubCategorySelect: (String) -> Unit,
    showMyActionsOnly: Boolean,
    onMyActionsToggle: (Boolean) -> Unit,
    selectedStatus: String,
    onStatusSelect: (String) -> Unit,
    onAddAction: () -> Unit,
    isGuest: Boolean = false
) {
    Surface(modifier = Modifier.width(260.dp).fillMaxHeight(), color = Color.White, tonalElevation = 1.dp) {
        Column(modifier = Modifier.padding(16.dp).fillMaxHeight()) {
            Text("PERSONAL", style = MaterialTheme.typography.labelLarge, color = Color.Gray, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth().clickable(enabled = !isGuest) { onMyActionsToggle(!showMyActionsOnly) },
                color = if (showMyActionsOnly) MutedBlue else Color.Transparent, shape = RoundedCornerShape(8.dp)
            ) {
                Row(modifier = Modifier.padding(12.dp).graphicsLayer(alpha = if (isGuest) 0.5f else 1f), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, null, tint = if (showMyActionsOnly) Color.White else MutedBlue, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("My Actions", style = MaterialTheme.typography.bodyMedium, color = if (showMyActionsOnly) Color.White else DarkBlueGray, fontWeight = if (showMyActionsOnly) FontWeight.Bold else FontWeight.Medium)
                }
            }
            if (isGuest) Text("Login to see your actions", style = MaterialTheme.typography.labelSmall, color = Color.Gray, modifier = Modifier.padding(start = 12.dp, top = 4.dp))
            Spacer(Modifier.height(24.dp))
            Text("QUICK FILTERS", style = MaterialTheme.typography.labelLarge, color = Color.Gray, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
            QuickFilterItem("Overdue", Icons.Default.Warning, selectedStatus == "Overdue", Color(0xFFE74C3C)) { onStatusSelect(if (selectedStatus == "Overdue") "All" else "Overdue") }
            QuickFilterItem("Due Today", Icons.Default.DateRange, selectedStatus == "Due Today", Color(0xFFF1C40F)) { onStatusSelect(if (selectedStatus == "Due Today") "All" else "Due Today") }
            QuickFilterItem("Urgent", Icons.Default.Star, selectedStatus == "Urgent", Color(0xFFE67E22)) { onStatusSelect(if (selectedStatus == "Urgent") "All" else "Urgent") }
            Spacer(Modifier.height(24.dp))
            Text("CHANNELS", style = MaterialTheme.typography.labelLarge, color = Color.Gray, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ChannelItem("All", selectedChannel == "All" && !showMyActionsOnly) { onChannelSelect("All"); onMyActionsToggle(false) }
                channels.forEach { channel ->
                    val isSelected = selectedChannel == channel.name && !showMyActionsOnly
                    Column {
                        ChannelItem(channel.name, isSelected) {
                            onChannelSelect(if (isSelected) "All" else channel.name)
                            onMyActionsToggle(false)
                        }
                        AnimatedVisibility(visible = isSelected) {
                            Column(modifier = Modifier.padding(start = 16.dp, top = 4.dp, bottom = 8.dp)) {
                                Text("SUB-CHANNELS", style = MaterialTheme.typography.labelSmall, color = MutedBlue, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 4.dp))
                                SubChannelFilterItem("All Sub-Channels", selectedSubChannel == "All") { onSubChannelSelect("All") }
                                subChannels.filter { it.channelId == channel.id }.forEach { sub ->
                                    SubChannelFilterItem(sub.name, selectedSubChannel == sub.name) { onSubChannelSelect(sub.name) }
                                }

                                Spacer(Modifier.height(12.dp))
                                Text("CATEGORIES", style = MaterialTheme.typography.labelSmall, color = MutedBlue, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 4.dp))
                                SubChannelFilterItem("All Categories", selectedCategory == "All") { onCategorySelect("All") }
                                categories.filter { it.channelId == channel.id }.forEach { cat ->
                                    Column {
                                        val isCatSelected = selectedCategory == cat.name
                                        SubChannelFilterItem(cat.name, isCatSelected) { onCategorySelect(if (isCatSelected) "All" else cat.name) }
                                        AnimatedVisibility(visible = isCatSelected) {
                                            Column(modifier = Modifier.padding(start = 16.dp, top = 2.dp, bottom = 4.dp)) {
                                                SubChannelFilterItem("All Sub-Categories", selectedSubCategory == "All") { onSubCategorySelect("All") }
                                                subCategories.filter { it.categoryId == cat.id }.forEach { subCat ->
                                                    SubChannelFilterItem(subCat.name, selectedSubCategory == subCat.name) { onSubCategorySelect(subCat.name) }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onAddAction, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = MutedBlue),
                contentPadding = PaddingValues(vertical = 14.dp), shape = RoundedCornerShape(10.dp), elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                Icon(Icons.Default.Add, null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("New Action", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun ChannelItem(name: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        color = if (isSelected) MutedBlue else Color.Transparent, shape = RoundedCornerShape(8.dp)
    ) {
        Text(name, modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), style = MaterialTheme.typography.bodyMedium, color = if (isSelected) Color.White else DarkBlueGray, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium)
    }
}

@Composable
fun SubChannelFilterItem(name: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        color = if (isSelected) MutedBlue.copy(alpha = 0.1f) else Color.Transparent, shape = RoundedCornerShape(6.dp)
    ) {
        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(if (isSelected) MutedBlue else Color.LightGray))
            Spacer(Modifier.width(10.dp))
            Text(name, style = MaterialTheme.typography.labelMedium, color = if (isSelected) MutedBlue else Color.Gray, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
        }
    }
}

@Composable
fun QuickFilterItem(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, isSelected: Boolean, color: Color, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        color = if (isSelected) color.copy(alpha = 0.1f) else Color.Transparent, shape = RoundedCornerShape(8.dp), border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, color) else null
    ) {
        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = if (isSelected) color else MutedBlue, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(12.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, color = if (isSelected) color else DarkBlueGray, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium)
        }
    }
}

@Composable
fun CircularHaloProgress(progress: Float, label: String, value: String, color: Color, onSelect: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    Box(contentAlignment = Alignment.Center, modifier = modifier.size(160.dp).then(if (onSelect != null) Modifier.clip(CircleShape).clickable { onSelect() } else Modifier)) {
        Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
            val strokeWidth = 10.dp.toPx()
            drawArc(color = Color.LightGray.copy(alpha = 0.2f), startAngle = 0f, sweepAngle = 360f, useCenter = false, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
            drawArc(color = color, startAngle = -90f, sweepAngle = 360f * progress, useCenter = false, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold, color = DarkBlueGray)
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.Gray, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 8.dp))
        }
    }
}

@Composable
fun ActivityDashboard(activities: List<Activity>, statusList: List<String>, onStatusSelect: (String) -> Unit) {
    val total = activities.size
    Surface(color = Color.White, modifier = Modifier.fillMaxWidth().graphicsLayer(shadowElevation = 2f)) {
        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.CenterVertically) {
            (statusList.ifEmpty { listOf("assigned", "in progress", "finished") }).forEach { status ->
                val count = activities.count { it.actionStatus.equals(status, ignoreCase = true) }
                CircularHaloProgress(if (total > 0) count.toFloat() / total else 0f, status.uppercase(), count.toString(), Utils.getStatusColor(status), { onStatusSelect(status) })
            }
            val overdueCount = activities.count { it.actionStatus.lowercase() != "finished" && Utils.isOverdue(it.targetDate) }
            val highPriorityCount = activities.count { it.priority == "High" && it.actionStatus.lowercase() != "finished" }
            if (overdueCount > 0) CircularHaloProgress(overdueCount.toFloat() / total.coerceAtLeast(1), "OVERDUE", overdueCount.toString(), Color(0xFFE74C3C), { onStatusSelect("Overdue") })
            if (highPriorityCount > 0) CircularHaloProgress(highPriorityCount.toFloat() / total.coerceAtLeast(1), "URGENT", highPriorityCount.toString(), Color(0xFFE67E22), { onStatusSelect("Urgent") })
            VerticalDivider(modifier = Modifier.height(80.dp).padding(horizontal = 8.dp), color = BorderGray)
            CircularHaloProgress(1f, "TOTAL", total.toString(), DarkBlueGray, { onStatusSelect("All") })
        }
    }
}

@Composable
fun FilterBar(searchQuery: String, onSearchChange: (String) -> Unit, selectedStatus: String, onStatusChange: (String) -> Unit, selectedStaff: String, onStaffChange: (String) -> Unit, selectedSortOrder: String, onSortOrderChange: (String) -> Unit, statusOptions: List<String>, staffOptions: List<String>, onReset: () -> Unit) {
    Surface(color = Color.White, modifier = Modifier.fillMaxWidth().graphicsLayer(shadowElevation = 1f)) {
        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = searchQuery, onValueChange = onSearchChange, modifier = Modifier.weight(1.5f), placeholder = { Text("Search actions...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, null, modifier = Modifier.size(18.dp), tint = MutedBlue) },
                singleLine = true, shape = RoundedCornerShape(10.dp), colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = SoftGray, focusedContainerColor = Color.White, unfocusedBorderColor = Color.Transparent, focusedBorderColor = MutedBlue)
            )
            FilterDropdown("Status / Filter", selectedStatus, statusOptions, onStatusChange, Modifier.weight(1f))
            FilterDropdown("Lead", selectedStaff, staffOptions, onStaffChange, Modifier.weight(1f))
            FilterDropdown("Sort By ID", selectedSortOrder, listOf("Lately Added", "Firstly Added"), onSortOrderChange, Modifier.weight(1f))
            IconButton(onClick = onReset, modifier = Modifier.size(40.dp)) { Icon(Icons.Default.Refresh, "Reset", tint = MutedBlue, modifier = Modifier.size(22.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PriorityFilterBar(selectedPriority: String, onPrioritySelect: (String) -> Unit) {
    Surface(color = Color.White, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Warning, null, tint = MutedBlue, modifier = Modifier.size(18.dp))
            Text("Priority Scope:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = DarkBlueGray)
            listOf("All", "High", "Medium", "Low").forEach { priority ->
                val isSelected = selectedPriority == priority
                val chipColor = when(priority) { "High" -> Color(0xFFE67E22); "Medium" -> MutedBlue; "Low" -> Color(0xFF95A5A6); else -> DarkBlueGray }
                FilterChip(
                    selected = isSelected, onClick = { onPrioritySelect(priority) }, label = { Text(priority) },
                    leadingIcon = if (isSelected) { { Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp)) } } else null,
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = chipColor, selectedLabelColor = Color.White, selectedLeadingIconColor = Color.White, labelColor = chipColor),
                    shape = RoundedCornerShape(8.dp)
                )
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
            value = selected, onValueChange = {}, readOnly = true, label = { Text(label, fontSize = 10.sp, color = MutedBlue) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }, modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(),
            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium), shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = SoftGray, unfocusedBorderColor = Color.Transparent, focusedBorderColor = MutedBlue)
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.background(Color.White)) {
            options.forEach { option -> DropdownMenuItem(text = { Text(option, fontSize = 13.sp) }, onClick = { onSelect(option); expanded = false }) }
        }
    }
}

@Composable
fun ActivityItem(activity: Activity, users: List<User>, isExpanded: Boolean, onToggleExpansion: () -> Unit, onEdit: (Activity) -> Unit, onDelete: (Activity) -> Unit, onAddSubTask: (String) -> Unit, onEditSubTask: (SubTask) -> Unit, onDeleteSubTask: (String) -> Unit, onAddAttachment: (String) -> Unit, onDeleteAttachment: (String) -> Unit) {
    val rotationState by animateFloatAsState(targetValue = if (isExpanded) 180f else 0f)
    val statusColor = Utils.getStatusColor(activity.actionStatus)
    val isOverdueAction = remember(activity.targetDate, activity.actionStatus) { activity.actionStatus.lowercase() != "finished" && Utils.isOverdue(activity.targetDate) }
    val isDueTodayAction = remember(activity.targetDate, activity.actionStatus) { activity.actionStatus.lowercase() != "finished" && Utils.isDueToday(activity.targetDate) }
    val priorityColor = when(activity.priority) { "High" -> Color(0xFFE67E22); "Low" -> Color(0xFF95A5A6); else -> MutedBlue }

    Card(
        modifier = Modifier.fillMaxWidth().then(if (activity.priority == "High" && activity.actionStatus.lowercase() != "finished") Modifier.background(Color(0xFFE67E22).copy(alpha = 0.05f), RoundedCornerShape(12.dp)) else Modifier).clickable { onToggleExpansion() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Max)) {
            Box(modifier = Modifier.fillMaxHeight().width(6.dp).background(statusColor))
            Column(modifier = Modifier.padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(activity.actionNumber, style = MaterialTheme.typography.labelMedium, color = MutedBlue, fontWeight = FontWeight.Bold)
                            if (activity.priority == "High") Surface(color = Color(0xFFE67E22), shape = RoundedCornerShape(4.dp)) { Text("URGENT", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.ExtraBold) }
                            if (isOverdueAction) Surface(color = Color(0xFFE74C3C).copy(alpha = 0.1f), shape = RoundedCornerShape(4.dp)) { Text("OVERDUE", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall, color = Color(0xFFE74C3C), fontWeight = FontWeight.Bold) }
                            else if (isDueTodayAction) Surface(color = Color(0xFFF1C40F).copy(alpha = 0.1f), shape = RoundedCornerShape(4.dp)) { Text("DUE TODAY", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall, color = Color(0xFFD4AC0D), fontWeight = FontWeight.Bold) }
                        }
                        Text(activity.description, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkBlueGray, maxLines = if (isExpanded) Int.MAX_VALUE else 1, overflow = TextOverflow.Ellipsis)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (activity.subTasks.isNotEmpty() || activity.attachments.isNotEmpty()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (activity.subTasks.isNotEmpty()) Surface(color = SoftGray, shape = CircleShape) { Text(activity.subTasks.size.toString(), style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), fontWeight = FontWeight.Bold, color = MutedBlue) }
                                if (activity.attachments.isNotEmpty()) Surface(color = MutedBlue.copy(alpha = 0.1f), shape = CircleShape) { Icon(Icons.Default.Info, null, modifier = Modifier.size(14.dp).padding(4.dp), tint = MutedBlue) }
                            }
                            Spacer(Modifier.width(8.dp))
                        }
                        IconButton(onClick = { onEdit(activity) }, modifier = Modifier.size(30.dp)) { Icon(Icons.Default.Edit, "Edit", tint = MutedBlue, modifier = Modifier.size(18.dp)) }
                        IconButton(onClick = { onDelete(activity) }, modifier = Modifier.size(30.dp)) { Icon(Icons.Default.Delete, "Delete", tint = Color(0xFFE74C3C), modifier = Modifier.size(18.dp)) }
                        Icon(Icons.Default.ArrowDropDown, null, modifier = Modifier.rotate(rotationState).size(24.dp), tint = Color.Gray)
                    }
                }
                AnimatedVisibility(visible = isExpanded) {
                    Column(modifier = Modifier.padding(top = 10.dp)) {
                        val rateInt = activity.completionRate.replace("%", "").toIntOrNull() ?: 0
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LinearProgressIndicator(progress = { (rateInt / 100f).coerceIn(0f, 1f) }, modifier = Modifier.weight(1f).height(6.dp).clip(CircleShape), color = if (rateInt >= 100) Color(0xFF27AE60) else MutedBlue, trackColor = SoftGray)
                            Spacer(Modifier.width(12.dp))
                            Text(activity.completionRate, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = DarkBlueGray)
                        }
                        Spacer(Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            InfoLabel(Icons.Default.Star, "Status: ${activity.actionStatus.uppercase()}", statusColor)
                            InfoLabel(Icons.Default.Warning, "Priority: ${activity.priority}", priorityColor)
                            InfoLabel(Icons.Default.Person, "Assigned to: ${activity.assignedTo.joinToString(", ")}")
                            InfoLabel(Icons.Default.Info, "Channel: ${activity.channel} (${activity.subChannel})")
                            InfoLabel(Icons.AutoMirrored.Filled.List, "Category: ${activity.category} > ${activity.subCategory}")
                            InfoLabel(Icons.Default.DateRange, "Target Date: ${activity.targetDate}", if (isOverdueAction) Color(0xFFE74C3C) else if (isDueTodayAction) Color(0xFFD4AC0D) else Color.Gray)
                            if (activity.lastUpdatedBy.isNotEmpty()) {
                                val updaterName = users.find { it.staffId.trim() == activity.lastUpdatedBy.trim() }?.name ?: activity.lastUpdatedBy
                                InfoLabel(Icons.Default.Edit, "Last Updated By: $updaterName", MutedBlue)
                            }
                        }
                        HorizontalDivider(Modifier.padding(vertical = 16.dp), color = BorderGray)

                        Row(modifier = Modifier.fillMaxWidth().padding(start = 12.dp)) {
                            Box(modifier = Modifier.width(3.dp).padding(top = 12.dp, bottom = 24.dp).height(IntrinsicSize.Min).clip(CircleShape).background(BorderGray))
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                // Sub-Tasks Section
                                Surface(color = SoftGray.copy(alpha = 0.6f), shape = RoundedCornerShape(16.dp), border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray.copy(alpha = 0.5f))) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            val currentTotalWeight = activity.subTasks.sumOf { it.weight }
                                            val canAddMore = currentTotalWeight < 4
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.AutoMirrored.Filled.List, null, modifier = Modifier.size(16.dp), tint = MutedBlue)
                                                Spacer(Modifier.width(8.dp))
                                                Text("SUB-TASKS", style = MaterialTheme.typography.labelLarge, color = MutedBlue, fontWeight = FontWeight.ExtraBold)
                                            }
                                            TextButton(onClick = { onAddSubTask(activity.actionNumber) }, colors = ButtonDefaults.textButtonColors(contentColor = MutedBlue), enabled = canAddMore) {
                                                Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                                                Text(if (canAddMore) "Add New" else "Full", fontSize = 12.sp)
                                            }
                                        }
                                        Spacer(Modifier.height(12.dp))
                                        activity.subTasks.forEach { subTask -> SubTaskItem(subTask, { onEditSubTask(subTask) }, { onDeleteSubTask(subTask.subtaskId) }); Spacer(Modifier.height(8.dp)) }
                                        if (activity.subTasks.isEmpty()) { Text("No sub-tasks defined.", style = MaterialTheme.typography.bodySmall, color = Color.Gray, modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp), textAlign = TextAlign.Center) }
                                    }
                                }

                                Spacer(Modifier.height(16.dp))

                                // Attachments Section
                                Surface(color = SoftGray.copy(alpha = 0.6f), shape = RoundedCornerShape(16.dp), border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray.copy(alpha = 0.5f))) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Info, null, modifier = Modifier.size(16.dp), tint = MutedBlue)
                                                Spacer(Modifier.width(8.dp))
                                                Text("ATTACHMENTS", style = MaterialTheme.typography.labelLarge, color = MutedBlue, fontWeight = FontWeight.ExtraBold)
                                            }
                                            TextButton(onClick = { onAddAttachment(activity.actionNumber) }, colors = ButtonDefaults.textButtonColors(contentColor = MutedBlue)) {
                                                Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                                                Text("Add File", fontSize = 12.sp)
                                            }
                                        }
                                        Spacer(Modifier.height(12.dp))
                                        activity.attachments.forEach { attachment -> AttachmentItem(attachment, { onDeleteAttachment(attachment.attachmentId) }); Spacer(Modifier.height(8.dp)) }
                                        if (activity.attachments.isEmpty()) { Text("No file attachments.", style = MaterialTheme.typography.bodySmall, color = Color.Gray, modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp), textAlign = TextAlign.Center) }
                                    }
                                }
                            }
                        }

                        if (activity.actionResponse.isNotEmpty()) {
                            HorizontalDivider(Modifier.padding(vertical = 16.dp), color = BorderGray)
                            Text("ACTION RESPONSE", style = MaterialTheme.typography.labelLarge, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Text(activity.actionResponse, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp), color = Color(0xFF34495E))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AttachmentItem(attachment: Attachment, onDelete: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Info, null, modifier = Modifier.size(24.dp), tint = MutedBlue)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(attachment.fileName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = DarkBlueGray)
                Text("${attachment.fileSize} • ${attachment.fileType.uppercase()} • By ${attachment.uploadedBy}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) { Icon(Icons.Default.Delete, null, tint = Color(0xFFE74C3C), modifier = Modifier.size(16.dp)) }
        }
    }
}

@Composable
fun SubTaskItem(subTask: SubTask, onEdit: () -> Unit, onDelete: () -> Unit) {
    var showExplanation by remember { mutableStateOf(false) }
    val statusColor = Utils.getStatusColor(subTask.status)
    val subTaskShape = RoundedCornerShape(topStart = 4.dp, topEnd = 24.dp, bottomEnd = 24.dp, bottomStart = 24.dp)

    Surface(
        modifier = Modifier.fillMaxWidth().clickable { showExplanation = !showExplanation },
        color = Color.White,
        shape = subTaskShape,
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderGray)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.width(5.dp).height(30.dp).clip(RoundedCornerShape(3.dp)).background(statusColor))
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(subTask.taskName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.ExtraBold, color = DarkBlueGray)
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                        Icon(Icons.Default.Person, null, modifier = Modifier.size(12.dp), tint = Color.Gray)
                        Spacer(Modifier.width(4.dp))
                        Text(subTask.assignedTo, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        Spacer(Modifier.width(12.dp))
                        Surface(color = SoftGray, shape = RoundedCornerShape(4.dp)) {
                            Text("${subTask.weight * 25}%", modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp), style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = DarkBlueGray, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(28.dp)) { Icon(Icons.Default.Edit, null, tint = MutedBlue, modifier = Modifier.size(18.dp)) }
                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) { Icon(Icons.Default.Delete, null, tint = Color(0xFFE74C3C), modifier = Modifier.size(16.dp)) }
                }
            }
            if (showExplanation && subTask.explanation.isNotBlank()) {
                HorizontalDivider(Modifier.padding(vertical = 10.dp), color = BorderGray.copy(alpha = 0.5f))
                Text(subTask.explanation, style = MaterialTheme.typography.bodySmall, color = Color(0xFF34495E), lineHeight = 18.sp)
                Text("STATUS: ${subTask.status.uppercase()}", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 6.dp), color = statusColor, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityFormScreen(activity: Activity?, staffList: List<String>, statusList: List<String>, channelList: List<Channel>, subChannelList: List<SubChannel>, categoryList: List<Category>, subCategoryList: List<SubCategory>, onBack: () -> Unit, onConfirm: (Activity) -> Unit) {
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
    var priorityExpanded by remember { mutableStateOf(false) }
    var selectedTabIndex by remember { mutableStateOf(0) }
    val dropdownColors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = SoftGray, focusedContainerColor = Color.White, unfocusedBorderColor = Color.Transparent, focusedBorderColor = MutedBlue)

    val currentChannel = remember(channelState, channelList) { channelList.find { it.name == channelState } }
    val filteredSubChannels = remember(currentChannel, subChannelList) { currentChannel?.let { ch -> subChannelList.filter { it.channelId == ch.id } } ?: emptyList() }
    val filteredCategories = remember(currentChannel, categoryList) { currentChannel?.let { ch -> categoryList.filter { it.channelId == ch.id } } ?: emptyList() }

    val currentCategory = remember(categoryState, filteredCategories) { filteredCategories.find { it.name == categoryState } }
    val filteredSubCategories = remember(currentCategory, subCategoryList) { currentCategory?.let { cat -> subCategoryList.filter { it.categoryId == cat.id } } ?: emptyList() }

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
                        OutlinedTextField(value = assignedToState.joinToString(", "), onValueChange = {}, readOnly = true, label = { Text("Leads Responsible (Required)") }, leadingIcon = { Icon(Icons.Default.Person, null, tint = MutedBlue) }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = staffExpanded) }, modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(), shape = RoundedCornerShape(8.dp), colors = dropdownColors)
                        ExposedDropdownMenu(expanded = staffExpanded, onDismissRequest = { staffExpanded = false }, modifier = Modifier.background(Color.White)) { staffList.forEach { staff -> val isSelected = assignedToState.contains(staff); DropdownMenuItem(text = { Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(checked = isSelected, onCheckedChange = null, colors = CheckboxDefaults.colors(checkedColor = MutedBlue)); Spacer(Modifier.width(8.dp)); Text(staff) } }, onClick = { assignedToState = if (isSelected) assignedToState - staff else assignedToState + staff }) } }
                    }
                    ExposedDropdownMenuBox(expanded = statusExpanded, onExpandedChange = { statusExpanded = it }, modifier = Modifier.weight(1f)) {
                        OutlinedTextField(value = statusState, onValueChange = {}, readOnly = true, label = { Text("Action Status") }, leadingIcon = { Icon(Icons.Default.Star, null, tint = MutedBlue) }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) }, modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(), shape = RoundedCornerShape(8.dp), colors = dropdownColors)
                        ExposedDropdownMenu(expanded = statusExpanded, onDismissRequest = { statusExpanded = false }, modifier = Modifier.background(Color.White)) { (statusList.ifEmpty { listOf("assigned", "in progress", "finished") }).forEach { status -> DropdownMenuItem(text = { Text(status) }, onClick = { statusState = status; statusExpanded = false; if (status.equals("finished", ignoreCase = true)) completionRateState = "100%" else if (status.equals("assigned", ignoreCase = true) && completionRateState == "100%") completionRateState = "0%" }) } }
                    }
                }
                Text("Channel & Categorization", style = MaterialTheme.typography.titleLarge, color = DarkBlueGray, fontWeight = FontWeight.ExtraBold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    ExposedDropdownMenuBox(expanded = channelExpanded, onExpandedChange = { channelExpanded = it }, modifier = Modifier.weight(1f)) {
                        OutlinedTextField(value = channelState, onValueChange = {}, readOnly = true, label = { Text("Channel (Required)") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = channelExpanded) }, modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(), shape = RoundedCornerShape(8.dp), colors = dropdownColors)
                        ExposedDropdownMenu(expanded = channelExpanded, onDismissRequest = { channelExpanded = false }, modifier = Modifier.background(Color.White)) { channelList.forEach { channel -> DropdownMenuItem(text = { Text(channel.name) }, onClick = { channelState = channel.name; subChannelState = ""; categoryState = ""; subCategoryState = ""; channelExpanded = false }) } }
                    }
                    ExposedDropdownMenuBox(expanded = subChannelExpanded, onExpandedChange = { subChannelExpanded = it }, modifier = Modifier.weight(1f)) {
                        OutlinedTextField(value = subChannelState, onValueChange = {}, readOnly = true, label = { Text("Sub-Channel (Required)") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subChannelExpanded) }, modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(), shape = RoundedCornerShape(8.dp), colors = dropdownColors, placeholder = { if (channelState.isBlank()) Text("Select channel first") })
                        ExposedDropdownMenu(expanded = subChannelExpanded, onDismissRequest = { subChannelExpanded = false }, modifier = Modifier.background(Color.White)) { if (filteredSubChannels.isEmpty()) DropdownMenuItem(text = { Text(if (channelState.isBlank()) "Select channel first" else "No sub-channels available", color = Color.Gray, fontSize = 12.sp) }, onClick = { subChannelExpanded = false }) else filteredSubChannels.forEach { sub -> DropdownMenuItem(text = { Text(sub.name) }, onClick = { subChannelState = sub.name; subChannelExpanded = false }) } }
                    }
                }
                ExposedDropdownMenuBox(expanded = categoryExpanded, onExpandedChange = { categoryExpanded = it }, modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(value = categoryState, onValueChange = {}, readOnly = true, label = { Text("Category (Required)") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) }, modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(), shape = RoundedCornerShape(8.dp), colors = dropdownColors, placeholder = { if (channelState.isBlank()) Text("Select channel first") })
                    ExposedDropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }, modifier = Modifier.background(Color.White)) { if (filteredCategories.isEmpty()) DropdownMenuItem(text = { Text(if (channelState.isBlank()) "Select channel first" else "No categories available", color = Color.Gray, fontSize = 12.sp) }, onClick = { categoryExpanded = false }) else filteredCategories.forEach { cat -> DropdownMenuItem(text = { Text(cat.name) }, onClick = { categoryState = cat.name; subCategoryState = ""; categoryExpanded = false }) } }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    ExposedDropdownMenuBox(expanded = subCategoryExpanded, onExpandedChange = { subCategoryExpanded = it }, modifier = Modifier.weight(1f)) {
                        OutlinedTextField(value = subCategoryState, onValueChange = {}, readOnly = true, label = { Text("Sub-Category (Required)") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subCategoryExpanded) }, modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(), shape = RoundedCornerShape(8.dp), colors = dropdownColors, placeholder = { if (categoryState.isBlank()) Text("Select category first") })
                        ExposedDropdownMenu(expanded = subCategoryExpanded, onDismissRequest = { subCategoryExpanded = false }, modifier = Modifier.background(Color.White)) { if (filteredSubCategories.isEmpty()) DropdownMenuItem(text = { Text(if (categoryState.isBlank()) "Select category first" else "No sub-categories available", color = Color.Gray, fontSize = 12.sp) }, onClick = { subCategoryExpanded = false }) else filteredSubCategories.forEach { sub -> DropdownMenuItem(text = { Text(sub.name) }, onClick = { subCategoryState = sub.name; subCategoryExpanded = false }) } }
                    }
                    OutlinedTextField(value = subCategory2State, onValueChange = { subCategory2State = it }, label = { Text("Sub-Category 2") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp), colors = dropdownColors)
                }
                Text("Progress & Feedback", style = MaterialTheme.typography.titleLarge, color = DarkBlueGray, fontWeight = FontWeight.ExtraBold)
                OutlinedTextField(value = completionRateState, onValueChange = { completionRateState = it }, label = { Text("Progress (%)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), colors = dropdownColors)
                OutlinedTextField(value = actionResponseState, onValueChange = { actionResponseState = it }, label = { Text("Action Response Detail") }, modifier = Modifier.fillMaxWidth(), minLines = 4, shape = RoundedCornerShape(8.dp), colors = dropdownColors)
            }
            Spacer(Modifier.height(24.dp))
        }
        Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onBack, colors = ButtonDefaults.textButtonColors(contentColor = Color.Gray)) { Text("Cancel") }
            Spacer(Modifier.width(16.dp))
            Button(enabled = assignedToState.isNotEmpty() && descState.isNotBlank() && channelState.isNotBlank() && subChannelState.isNotBlank() && categoryState.isNotBlank() && subCategoryState.isNotBlank() && selectedDay.isNotEmpty() && selectedMonth.isNotEmpty() && selectedYear.isNotEmpty(), onClick = { onConfirm(Activity(actionNumber = activity?.actionNumber ?: "", assignedTo = assignedToState, description = descState, channel = channelState, subChannel = subChannelState, category = categoryState, subCategory = subCategoryState, subCategory2 = subCategory2State, completionRate = if (completionRateState.endsWith("%")) completionRateState else "$completionRateState%", actionStatus = statusState, targetDate = "$selectedDay/$selectedMonth/$selectedYear", actionResponse = actionResponseState, priority = priorityState, lastUpdatedBy = activity?.lastUpdatedBy ?: "", subTasks = activity?.subTasks ?: emptyList(), attachments = activity?.attachments ?: emptyList())) }, colors = ButtonDefaults.buttonColors(containerColor = MutedBlue), shape = RoundedCornerShape(8.dp), elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)) { Text("Save Action Profile", fontWeight = FontWeight.Bold) }
        }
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
fun SubTaskDialog(subTask: SubTask?, actionId: String, staffList: List<String>, statusList: List<String>, availableWeight: Int, onDismiss: () -> Unit, onConfirm: (SubTask) -> Unit) {
    var taskName by remember { mutableStateOf(subTask?.taskName ?: "") }
    var assignedTo by remember { mutableStateOf(subTask?.assignedTo ?: "") }
    var explanation by remember { mutableStateOf(subTask?.explanation ?: "") }
    var status by remember { mutableStateOf(subTask?.status ?: statusList.firstOrNull().orEmpty()) }
    var weight by remember { mutableStateOf(subTask?.weight ?: if (availableWeight >= 1) 1 else 0) }

    var staffExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }
    var weightExpanded by remember { mutableStateOf(false) }
    val dropdownColors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = SoftGray, focusedContainerColor = Color.White, unfocusedBorderColor = Color.Transparent, focusedBorderColor = MutedBlue)

    AlertDialog(
        onDismissRequest = onDismiss, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false), modifier = Modifier.widthIn(max = 500.dp).padding(16.dp),
        title = { Text(if (subTask == null) "Create New Sub-Task" else "Edit Sub-Task", fontWeight = FontWeight.Bold, color = DarkBlueGray) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Parent Action: $actionId", style = MaterialTheme.typography.labelMedium, color = MutedBlue, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = taskName, onValueChange = { taskName = it }, label = { Text("Sub-Task Name (Required)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), colors = dropdownColors)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ExposedDropdownMenuBox(expanded = staffExpanded, onExpandedChange = { staffExpanded = it }, modifier = Modifier.weight(1f)) {
                        OutlinedTextField(value = assignedTo, onValueChange = {}, readOnly = true, label = { Text("Assign To") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = staffExpanded) }, modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(), shape = RoundedCornerShape(8.dp), colors = dropdownColors)
                        ExposedDropdownMenu(expanded = staffExpanded, onDismissRequest = { staffExpanded = false }, modifier = Modifier.background(Color.White)) { staffList.forEach { staff -> DropdownMenuItem(text = { Text(staff) }, onClick = { assignedTo = staff; staffExpanded = false }) } }
                    }
                    ExposedDropdownMenuBox(expanded = statusExpanded, onExpandedChange = { statusExpanded = it }, modifier = Modifier.weight(1f)) {
                        OutlinedTextField(value = status, onValueChange = {}, readOnly = true, label = { Text("Status") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) }, modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(), shape = RoundedCornerShape(8.dp), colors = dropdownColors)
                        ExposedDropdownMenu(expanded = statusExpanded, onDismissRequest = { statusExpanded = false }, modifier = Modifier.background(Color.White)) { (statusList.ifEmpty { listOf("assigned", "in progress", "finished") }).forEach { s -> DropdownMenuItem(text = { Text(s) }, onClick = { status = s; statusExpanded = false }) } }
                    }
                }
                ExposedDropdownMenuBox(expanded = weightExpanded, onExpandedChange = { weightExpanded = it }, modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(value = "Weight: $weight (${weight * 25}%)", onValueChange = {}, readOnly = true, label = { Text("Task Importance (Weight)") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = weightExpanded) }, modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(), shape = RoundedCornerShape(8.dp), colors = dropdownColors)
                    ExposedDropdownMenu(expanded = weightExpanded, onDismissRequest = { weightExpanded = false }, modifier = Modifier.background(Color.White)) {
                        (1..availableWeight).forEach { w ->
                            DropdownMenuItem(text = { Text("Weight: $w (${w * 25}%)") }, onClick = { weight = w; weightExpanded = false })
                        }
                    }
                }
                OutlinedTextField(value = explanation, onValueChange = { explanation = it }, label = { Text("Explanation") }, modifier = Modifier.fillMaxWidth(), minLines = 4, shape = RoundedCornerShape(8.dp), colors = dropdownColors)
            }
        },
        confirmButton = { Button(enabled = assignedTo.isNotBlank() && taskName.isNotBlank() && weight > 0, onClick = { onConfirm(SubTask(subtaskId = subTask?.subtaskId ?: "SUB-${actionId.substringAfter("ACT-")}-${(10..99).random()}", actionId = actionId, assignedTo = assignedTo, taskName = taskName, explanation = explanation, status = status, weight = weight)) }, colors = ButtonDefaults.buttonColors(containerColor = MutedBlue), shape = RoundedCornerShape(8.dp)) { Text(if (subTask == null) "Create Sub-Task" else "Save Changes") } },
        dismissButton = { TextButton(onClick = onDismiss, colors = ButtonDefaults.textButtonColors(contentColor = Color.Gray)) { Text("Cancel") } }, containerColor = Color.White, shape = RoundedCornerShape(12.dp)
    )
}

@Composable
fun AttachmentDialog(
    actionId: String,
    currentUser: User?,
    viewModel: AppViewModel, // 1. Added the viewModel parameter
    onDismiss: () -> Unit,
    onConfirm: (Attachment) -> Unit
) {
    // Note: Since you are using pickAndAddAttachment, these variables
    // are technically not needed anymore because the file picker gets this info!
    var fileName by remember { mutableStateOf("") }
    var fileType by remember { mutableStateOf("pdf") }
    var fileSize by remember { mutableStateOf("1.2 MB") }

    val dropdownColors = OutlinedTextFieldDefaults.colors(
        unfocusedContainerColor = SoftGray,
        focusedContainerColor = Color.White,
        unfocusedBorderColor = Color.Transparent,
        focusedBorderColor = MutedBlue
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Attachment", fontWeight = FontWeight.Bold, color = DarkBlueGray) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Action ID: $actionId", style = MaterialTheme.typography.labelMedium, color = MutedBlue)
                Text("Click the button below to select a file from your device.")
            }
        },
        confirmButton = {
            Button(
                enabled = true,
                onClick = {
                    // 1. ADD THIS PRINT STATEMENT
                    println("UI_DEBUG: Button Clicked! Calling ViewModel for Action: $actionId")

                    viewModel.pickAndAddAttachment(actionId)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MutedBlue),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Pick & Add File")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, colors = ButtonDefaults.textButtonColors(contentColor = Color.Gray)) {
                Text("Cancel")
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(12.dp)
    )
}
