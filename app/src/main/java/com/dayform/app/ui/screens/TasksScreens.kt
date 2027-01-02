package com.dayform.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.dayform.app.data.local.CategoryEntity
import com.dayform.app.data.local.CustomTaskListEntity
import com.dayform.app.data.local.SubtaskEntity
import com.dayform.app.data.local.TaskEntity
import com.dayform.app.data.local.TaskLogEntity
import com.dayform.app.data.preferences.UserPreferences
import com.dayform.app.domain.AnalyticsEngine
import com.dayform.app.domain.DayFormClock
import com.dayform.app.ui.components.EditorialBackdrop
import com.dayform.app.ui.components.EditorialCard
import com.dayform.app.ui.components.EditorialDeveloperFooter
import com.dayform.app.ui.components.EditorialEmptyState
import com.dayform.app.ui.components.EditorialRemindersEditor
import com.dayform.app.ui.components.EditorialTag
import com.dayform.app.ui.components.EditorialTimePickerDialog
import com.dayform.app.ui.theme.DayFormColors
import com.dayform.app.ui.theme.LocalDayFormTokens
import java.time.LocalDate

@Composable
fun TasksScreen(
    today: LocalDate,
    prefs: UserPreferences,
    tasks: List<TaskEntity>,
    taskLogs: List<TaskLogEntity>,
    subtasks: List<SubtaskEntity>,
    categories: List<CategoryEntity>,
    customLists: List<CustomTaskListEntity>,
    onOpenDrawer: () -> Unit,
    onAddTask: (Boolean) -> Unit,
    onEditTask: (Long) -> Unit,
    onToggleTask: (TaskEntity, LocalDate) -> Unit,
    onToggleSubtask: (SubtaskEntity) -> Unit,
    onUpdateTask: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit
) {
    val accent = LocalDayFormTokens.current.primaryAccent
    var statusFilter by remember { mutableStateOf("ALL") } // ALL, PENDING, IN_PROGRESS, OVERDUE, COMPLETED, ARCHIVED
    var sortBy by remember { mutableStateOf("DUE") } // DUE, PRIORITY, CREATED, TITLE
    var searchQuery by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var rescheduleTarget by remember { mutableStateOf<TaskEntity?>(null) }

    val categoryMap = remember(categories) { categories.associateBy { it.id } }
    val customListMap = remember(customLists) { customLists.associateBy { it.id } }
    val subtasksByTask = remember(subtasks) { subtasks.groupBy { it.taskId } }
    val taskLogMap = remember(taskLogs) { taskLogs.associateBy { it.taskId to it.date } }

    val filteredTasks = remember(tasks, taskLogMap, statusFilter, sortBy, searchQuery, today) {
        val base = tasks.filter { t ->
            val isOverdue = AnalyticsEngine.isTaskOverdue(t, today)
            val isCompletedToday = AnalyticsEngine.isTaskCompletedOnDate(t, today, taskLogMap)
            val statusOk = when (statusFilter) {
                "PENDING" -> !isCompletedToday && t.status != "ARCHIVED" && !isOverdue
                "IN_PROGRESS" -> t.status == "IN_PROGRESS"
                "OVERDUE" -> isOverdue
                "COMPLETED" -> isCompletedToday && t.status != "ARCHIVED"
                "ARCHIVED" -> t.status == "ARCHIVED"
                else -> t.status != "ARCHIVED"
            }
            val qOk = searchQuery.isBlank() || t.title.contains(searchQuery.trim(), ignoreCase = true)
            statusOk && qOk
        }
        val priorityWeight = mapOf("URGENT" to 0, "HIGH" to 1, "MEDIUM" to 2, "LOW" to 3)
        when (sortBy) {
            "PRIORITY" -> base.sortedBy { priorityWeight[it.priority] ?: 4 }
            "TITLE" -> base.sortedBy { it.title.lowercase() }
            "CREATED" -> base.sortedByDescending { it.createdAt }
            else -> base.sortedBy { it.dueDate ?: "9999-12-31" }
        }
    }

    EditorialBackdrop(
        topAccent = DayFormColors.DeepBurgundy,
        secondaryAccent = DayFormColors.BurntOrange,
        tertiaryAccent = DayFormColors.CobaltBlue
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            onClick = onOpenDrawer,
                            shape = RoundedCornerShape(12.dp),
                            color = DayFormColors.PaperCream,
                            border = BorderStroke(1.dp, DayFormColors.Hairline),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Menu, contentDescription = "Menu")
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("ACTION MANAGER", style = MaterialTheme.typography.labelSmall, color = accent)
                            Text("Tasks", style = MaterialTheme.typography.headlineLarge)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { showSearch = !showSearch }) {
                            Icon(Icons.Rounded.Search, contentDescription = "Search")
                        }
                        Box {
                            IconButton(onClick = { showSortMenu = true }) {
                                Icon(Icons.Rounded.Sort, contentDescription = "Sort")
                            }
                            DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                                listOf("DUE" to "Due Date", "PRIORITY" to "Priority", "CREATED" to "Newest", "TITLE" to "A-Z").forEach { (k, lbl) ->
                                    DropdownMenuItem(
                                        text = { Text(lbl) },
                                        onClick = {
                                            sortBy = k
                                            showSortMenu = false
                                        }
                                    )
                                }
                            }
                        }
                        Surface(
                            onClick = { onAddTask(false) },
                            shape = CircleShape,
                            color = accent,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Add, contentDescription = "Add Task", tint = DayFormColors.readableOn(accent))
                            }
                        }
                    }
                }
            }

            if (showSearch) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search tasks...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Status filter tabs
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val statuses = listOf(
                        "ALL" to "All",
                        "PENDING" to "Pending",
                        "OVERDUE" to "Overdue",
                        "COMPLETED" to "Done",
                        "ARCHIVED" to "Archived"
                    )
                    statuses.forEach { (key, label) ->
                        val selected = statusFilter == key
                        FilterChip(
                            selected = selected,
                            onClick = { statusFilter = key },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accent,
                                selectedLabelColor = DayFormColors.readableOn(accent)
                            )
                        )
                    }
                }
            }

            if (filteredTasks.isEmpty()) {
                item {
                    EditorialEmptyState(
                        title = "No tasks in this view",
                        subtitle = "Create a one-time or recurring task with subtasks, priorities, and reminders.",
                        accentColor = DayFormColors.DeepBurgundy,
                        actionLabel = "Add Task",
                        onAction = { onAddTask(false) }
                    )
                }
            } else {
                items(filteredTasks, key = { it.id }) { task ->
                    val isOverdue = AnalyticsEngine.isTaskOverdue(task, today)
                    val isCompletedToday = AnalyticsEngine.isTaskCompletedOnDate(task, today, taskLogMap)
                    val priorityColor = when (task.priority) {
                        "URGENT" -> DayFormColors.CherryRed
                        "HIGH" -> DayFormColors.BurntOrange
                        "MEDIUM" -> DayFormColors.MustardYellow
                        else -> DayFormColors.CobaltBlue
                    }
                    val taskSubs = subtasksByTask[task.id].orEmpty()
                    val doneSubs = taskSubs.count { it.isCompleted }
                    val category = task.categoryId?.let { categoryMap[it] }
                    val customList = task.customListId?.let { customListMap[it] }

                    EditorialCard(
                        containerColor = when {
                            isCompletedToday -> DayFormColors.PaleMint.copy(alpha = 0.6f)
                            isOverdue -> DayFormColors.LightRose
                            else -> DayFormColors.WarmIvory
                        },
                        borderColor = priorityColor.copy(alpha = 0.45f),
                        shadowTint = priorityColor,
                        onClick = { onEditTask(task.id) }
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            CompletionCircleButton(
                                completed = isCompletedToday,
                                accent = priorityColor,
                                onClick = { onToggleTask(task, today) }
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            textDecoration = if (isCompletedToday) TextDecoration.LineThrough else TextDecoration.None
                                        ),
                                        color = DayFormColors.TextPrimary,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (task.isRecurring) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(Icons.Rounded.Repeat, contentDescription = "Recurring", tint = DayFormColors.BurntOrange, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (task.isRecurring) {
                                        Text(
                                            text = "${task.recurrenceType.lowercase().replaceFirstChar { it.uppercase() }} • Resets daily" +
                                                (task.dueTime?.let { " • ${DayFormClock.formatTime(it, prefs.use24HourFormat)}" } ?: ""),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = DayFormColors.BurntOrange
                                        )
                                    } else if (!task.dueDate.isNullOrBlank()) {
                                        Text(
                                            text = task.dueDate + (task.dueTime?.let { " • ${DayFormClock.formatTime(it, prefs.use24HourFormat)}" } ?: ""),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (isOverdue) DayFormColors.CherryRed else DayFormColors.TextSecondary
                                        )
                                    }
                                    if (category != null) {
                                        Text("• ${category.name}", style = MaterialTheme.typography.bodySmall, color = DayFormColors.accentByKey(category.colorKey).accent)
                                    }
                                    if (customList != null) {
                                        Text("• ${customList.name}", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextMuted)
                                    }
                                }
                                if (taskSubs.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Subtasks $doneSubs/${taskSubs.size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DayFormColors.Teal
                                    )
                                    taskSubs.take(3).forEach { sub ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.clickable { onToggleSubtask(sub) }
                                        ) {
                                            Checkbox(
                                                checked = sub.isCompleted,
                                                onCheckedChange = { onToggleSubtask(sub) },
                                                modifier = Modifier.size(24.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                sub.title,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    textDecoration = if (sub.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                EditorialTag(
                                    text = if (isOverdue) "Overdue" else task.priority.lowercase().replaceFirstChar { it.uppercase() },
                                    accentColor = priorityColor
                                )
                                Row {
                                    TextButton(
                                        onClick = { rescheduleTarget = task },
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                    ) {
                                        Text("Move", style = MaterialTheme.typography.labelSmall)
                                    }
                                    IconButton(
                                        onClick = {
                                            val nextStatus = if (task.status == "ARCHIVED") "PENDING" else "ARCHIVED"
                                            onUpdateTask(task.copy(status = nextStatus))
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Rounded.Archive, contentDescription = "Archive", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "tasks_dev_footer") {
                EditorialDeveloperFooter()
            }
        }
    }

    rescheduleTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { rescheduleTarget = null },
            containerColor = DayFormColors.WarmIvory,
            title = { Text("Reschedule Task") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(target.title, style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(onClick = {
                        onUpdateTask(target.copy(dueDate = DayFormClock.formatIso(today)))
                        rescheduleTarget = null
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text("Move to Today (${DayFormClock.formatIso(today)})")
                    }
                    OutlinedButton(onClick = {
                        val tom = today.plusDays(1)
                        onUpdateTask(target.copy(dueDate = DayFormClock.formatIso(tom)))
                        rescheduleTarget = null
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text("Move to Tomorrow (${DayFormClock.formatIso(today.plusDays(1))})")
                    }
                    OutlinedButton(onClick = {
                        val nextW = today.plusWeeks(1)
                        onUpdateTask(target.copy(dueDate = DayFormClock.formatIso(nextW)))
                        rescheduleTarget = null
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text("Next Week (${DayFormClock.formatIso(today.plusWeeks(1))})")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { rescheduleTarget = null }) { Text("Close") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaskEditScreen(
    existingTask: TaskEntity?,
    existingSubtasks: List<SubtaskEntity>,
    initialRecurring: Boolean,
    today: LocalDate,
    categories: List<CategoryEntity>,
    customLists: List<CustomTaskListEntity>,
    use24Hour: Boolean = false,
    onBack: () -> Unit,
    onSave: (TaskEntity, List<String>) -> Unit,
    onDelete: ((TaskEntity) -> Unit)? = null
) {
    val accent = LocalDayFormTokens.current.primaryAccent
    var title by remember(existingTask) { mutableStateOf(existingTask?.title.orEmpty()) }
    var notes by remember(existingTask) { mutableStateOf(existingTask?.notes.orEmpty()) }
    var isRecurring by remember(existingTask, initialRecurring) {
        mutableStateOf(existingTask?.isRecurring ?: initialRecurring)
    }
    var recurrenceType by remember(existingTask) {
        mutableStateOf(existingTask?.recurrenceType?.takeIf { it != "NONE" } ?: "DAILY")
    }
    var recurrenceIntervalText by remember(existingTask) {
        mutableStateOf((existingTask?.recurrenceIntervalDays ?: 2).toString())
    }
    var dueDate by remember(existingTask) {
        mutableStateOf(existingTask?.dueDate ?: DayFormClock.formatIso(today))
    }
    var dueTime by remember(existingTask) { mutableStateOf(existingTask?.dueTime.orEmpty()) }
    var priority by remember(existingTask) { mutableStateOf(existingTask?.priority ?: "MEDIUM") }
    var status by remember(existingTask) { mutableStateOf(existingTask?.status ?: "PENDING") }
    var categoryId by remember(existingTask) { mutableStateOf(existingTask?.categoryId) }
    var customListId by remember(existingTask) { mutableStateOf(existingTask?.customListId) }

    val reminders = remember(existingTask) {
        mutableStateListOf<String>().apply {
            existingTask?.let { addAll(AnalyticsEngine.parseStringList(it.remindersJson)) }
        }
    }
    var showDueTimePicker by remember { mutableStateOf(false) }
    val subtaskDrafts = remember(existingSubtasks) {
        mutableStateListOf<String>().apply { addAll(existingSubtasks.map { it.title }) }
    }
    var newSubtask by remember { mutableStateOf("") }

    EditorialBackdrop(topAccent = accent) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Text(
                        if (existingTask == null) "Create Task" else "Edit Task",
                        style = MaterialTheme.typography.headlineLarge
                    )
                }
                if (existingTask != null && onDelete != null) {
                    IconButton(onClick = {
                        onDelete(existingTask)
                        onBack()
                    }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = DayFormColors.CherryRed)
                    }
                }
            }

            EditorialCard(containerColor = DayFormColors.LightRose.copy(alpha = 0.6f), borderColor = accent.copy(alpha = 0.4f)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            EditorialCard {
                Text("PRIORITY & STATUS", style = MaterialTheme.typography.labelMedium, color = accent)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("LOW", "MEDIUM", "HIGH", "URGENT").forEach { p ->
                        FilterChip(
                            selected = priority == p,
                            onClick = { priority = p },
                            label = { Text(p.lowercase().replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val statusChoices = if (isRecurring) {
                        listOf("PENDING" to "Active (Resets Daily)", "IN_PROGRESS" to "In Progress", "ARCHIVED" to "Archived")
                    } else {
                        listOf("PENDING" to "Pending", "IN_PROGRESS" to "In Progress", "COMPLETED" to "Completed", "ARCHIVED" to "Archived")
                    }
                    statusChoices.forEach { (k, lbl) ->
                        FilterChip(
                            selected = status == k,
                            onClick = { status = k },
                            label = { Text(lbl) }
                        )
                    }
                }
            }

            EditorialCard {
                Text("SCHEDULE & RECURRENCE", style = MaterialTheme.typography.labelMedium, color = accent)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = dueDate,
                        onValueChange = { dueDate = it },
                        label = { Text(if (isRecurring) "Start Date (YYYY-MM-DD)" else "Due Date (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                    Surface(
                        onClick = { showDueTimePicker = true },
                        shape = RoundedCornerShape(12.dp),
                        color = DayFormColors.PaperCream,
                        border = BorderStroke(1.dp, DayFormColors.Hairline),
                        modifier = Modifier
                            .weight(0.85f)
                            .height(56.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Time", style = MaterialTheme.typography.labelSmall, color = DayFormColors.TextSecondary)
                                Text(
                                    text = if (dueTime.isBlank()) "Pick" else DayFormClock.formatTime(dueTime, use24Hour),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DayFormColors.TextPrimary
                                )
                            }
                            if (dueTime.isNotBlank()) {
                                IconButton(
                                    onClick = { dueTime = "" },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear time", modifier = Modifier.size(16.dp))
                                }
                            } else {
                                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Recurring Task", style = MaterialTheme.typography.titleSmall)
                    Switch(checked = isRecurring, onCheckedChange = { isRecurring = it })
                }
                if (isRecurring) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("DAILY" to "Daily", "WEEKLY" to "Weekly", "MONTHLY" to "Monthly", "CUSTOM" to "Custom").forEach { (k, lbl) ->
                            FilterChip(selected = recurrenceType == k, onClick = { recurrenceType = k }, label = { Text(lbl) })
                        }
                    }
                    if (recurrenceType == "CUSTOM") {
                        OutlinedTextField(
                            value = recurrenceIntervalText,
                            onValueChange = { recurrenceIntervalText = it.filter(Char::isDigit) },
                            label = { Text("Every N days") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            EditorialCard {
                Text("CATEGORY, LIST & SUBTASKS", style = MaterialTheme.typography.labelMedium, color = accent)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = categoryId == cat.id,
                            onClick = { categoryId = if (categoryId == cat.id) null else cat.id },
                            label = { Text(cat.name) }
                        )
                    }
                }
                if (customLists.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Custom Lists", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        customLists.forEach { lst ->
                            FilterChip(
                                selected = customListId == lst.id,
                                onClick = { customListId = if (customListId == lst.id) null else lst.id },
                                label = { Text(lst.name) }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newSubtask,
                        onValueChange = { newSubtask = it },
                        label = { Text("Add subtask") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            if (newSubtask.isNotBlank()) {
                                subtaskDrafts.add(newSubtask.trim())
                                newSubtask = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DayFormColors.Teal)
                    ) { Text("Add") }
                }
                subtaskDrafts.forEachIndexed { idx, sub ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("• $sub", style = MaterialTheme.typography.bodyMedium)
                        IconButton(onClick = { subtaskDrafts.removeAt(idx) }, modifier = Modifier.size(26.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Remove", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            EditorialCard {
                Text("REMINDERS", style = MaterialTheme.typography.labelMedium, color = accent)
                Spacer(modifier = Modifier.height(8.dp))
                EditorialRemindersEditor(
                    reminders = reminders,
                    use24Hour = use24Hour,
                    accentColor = accent,
                    defaultPickTime = dueTime.ifBlank { "09:00" }
                )
            }

            Button(
                onClick = {
                    if (title.isBlank()) return@Button
                    val task = TaskEntity(
                        id = existingTask?.id ?: 0L,
                        title = title.trim(),
                        notes = notes.trim(),
                        isRecurring = isRecurring,
                        recurrenceType = if (isRecurring) recurrenceType else "NONE",
                        recurrenceIntervalDays = recurrenceIntervalText.toIntOrNull()?.coerceAtLeast(1) ?: 1,
                        dueDate = dueDate.trim().ifBlank { null },
                        dueTime = dueTime.trim().ifBlank { null },
                        remindersJson = AnalyticsEngine.encodeStringList(reminders.toList()),
                        priority = priority,
                        status = status,
                        categoryId = categoryId,
                        customListId = customListId,
                        completedAt = if (status == "COMPLETED") existingTask?.completedAt ?: System.currentTimeMillis() else null,
                        createdAt = existingTask?.createdAt ?: System.currentTimeMillis()
                    )
                    onSave(task, subtaskDrafts.toList())
                    onBack()
                },
                enabled = title.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = DayFormColors.readableOn(accent)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(if (existingTask == null) "Save Task" else "Update Task", style = MaterialTheme.typography.titleMedium)
            }
            EditorialDeveloperFooter()
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showDueTimePicker) {
        EditorialTimePickerDialog(
            initialTime24 = dueTime.ifBlank { "09:00" },
            use24Hour = use24Hour,
            title = "Select Task Time",
            accentColor = accent,
            onDismiss = { showDueTimePicker = false },
            onConfirm = { picked ->
                dueTime = picked
                showDueTimePicker = false
            }
        )
    }
}
