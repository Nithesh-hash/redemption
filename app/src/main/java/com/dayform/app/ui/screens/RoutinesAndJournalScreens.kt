package com.dayform.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.dayform.app.data.local.JournalEntryEntity
import com.dayform.app.data.local.RoutineEntity
import com.dayform.app.data.local.RoutineLogEntity
import com.dayform.app.data.local.RoutineStepEntity
import com.dayform.app.data.preferences.UserPreferences
import com.dayform.app.domain.AnalyticsEngine
import com.dayform.app.domain.DayFormClock
import com.dayform.app.ui.components.EditorialBackdrop
import com.dayform.app.ui.components.EditorialCard
import com.dayform.app.ui.components.EditorialColorSwatchRow
import com.dayform.app.ui.components.EditorialDeveloperFooter
import com.dayform.app.ui.components.EditorialEmptyState
import com.dayform.app.ui.components.EditorialSectionHeader
import com.dayform.app.ui.components.EditorialTag
import com.dayform.app.ui.theme.DayFormColors
import com.dayform.app.ui.theme.LocalDayFormTokens
import java.time.LocalDate

@Composable
fun RoutinesScreen(
    today: LocalDate,
    prefs: UserPreferences,
    routines: List<RoutineEntity>,
    routineSteps: List<RoutineStepEntity>,
    routineLogs: List<RoutineLogEntity>,
    onOpenDrawer: () -> Unit,
    onSaveRoutine: (RoutineEntity, List<Pair<String, Int>>) -> Unit,
    onToggleStep: (Long, Long, List<Long>, LocalDate) -> Unit,
    onDeleteRoutine: (RoutineEntity) -> Unit
) {
    val accent = LocalDayFormTokens.current.primaryAccent
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingRoutine by remember { mutableStateOf<RoutineEntity?>(null) }
    var selectedTypeFilter by remember { mutableStateOf("ALL") }

    val todayIso = remember(today) { DayFormClock.formatIso(today) }
    val stepsByRoutine = remember(routineSteps) { routineSteps.groupBy { it.routineId } }
    val logsByRoutine = remember(routineLogs, todayIso) {
        routineLogs.filter { it.date == todayIso }.associateBy { it.routineId }
    }

    val filteredRoutines = remember(routines, selectedTypeFilter) {
        routines.filter { !it.isArchived && (selectedTypeFilter == "ALL" || it.routineType == selectedTypeFilter) }
    }

    EditorialBackdrop(
        topAccent = DayFormColors.Teal,
        secondaryAccent = DayFormColors.MustardYellow,
        tertiaryAccent = DayFormColors.BurntOrange
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                            Text("DAILY RHYTHM", style = MaterialTheme.typography.labelSmall, color = DayFormColors.Teal)
                            Text("Routines", style = MaterialTheme.typography.headlineLarge)
                        }
                    }
                    Surface(
                        onClick = {
                            editingRoutine = null
                            showCreateDialog = true
                        },
                        shape = CircleShape,
                        color = accent,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Add, contentDescription = "Create Routine", tint = DayFormColors.readableOn(accent))
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("ALL" to "All", "MORNING" to "Morning", "NIGHT" to "Night", "STUDY" to "Study", "FITNESS" to "Fitness", "WEEKEND" to "Weekend", "CUSTOM" to "Custom")
                        .forEach { (key, label) ->
                            FilterChip(
                                selected = selectedTypeFilter == key,
                                onClick = { selectedTypeFilter = key },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DayFormColors.Teal,
                                    selectedLabelColor = DayFormColors.WarmIvory
                                )
                            )
                        }
                }
            }

            if (filteredRoutines.isEmpty()) {
                item {
                    EditorialEmptyState(
                        title = "No routines yet",
                        subtitle = "Create Morning, Night, Study, Fitness, Weekend, or Custom step-by-step routines.",
                        accentColor = DayFormColors.Teal,
                        actionLabel = "Create Routine",
                        onAction = {
                            editingRoutine = null
                            showCreateDialog = true
                        }
                    )
                }
            } else {
                items(filteredRoutines, key = { it.id }) { routine ->
                    val steps = stepsByRoutine[routine.id].orEmpty()
                    val log = logsByRoutine[routine.id]
                    val completedIds = log?.let { AnalyticsEngine.parseLongList(it.completedStepIdsJson) }?.toSet() ?: emptySet()
                    val pair = DayFormColors.accentByKey(routine.colorKey)
                    val totalDuration = steps.sumOf { it.estimatedMinutes }
                    val doneCount = steps.count { it.id in completedIds }
                    val progress = if (steps.isEmpty()) 0f else doneCount.toFloat() / steps.size.toFloat()

                    EditorialCard(
                        containerColor = pair.surface,
                        borderColor = pair.accent.copy(alpha = 0.45f),
                        accentStripeColor = pair.accent,
                        shadowTint = pair.accent
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(routine.title, style = MaterialTheme.typography.headlineSmall)
                                Text(
                                    "${routine.routineType} • ${steps.size} steps • ${totalDuration}m" +
                                        (routine.scheduledTime?.let { " • ${DayFormClock.formatTime(it, prefs.use24HourFormat)}" } ?: ""),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DayFormColors.TextSecondary
                                )
                            }
                            Row {
                                IconButton(onClick = {
                                    editingRoutine = routine
                                    showCreateDialog = true
                                }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit", modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onDeleteRoutine(routine) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = DayFormColors.CherryRed, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = pair.accent,
                            trackColor = DayFormColors.WarmIvory
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        val stepIds = steps.map { it.id }
                        val stepColors = listOf(
                            DayFormColors.WarmIvory,
                            DayFormColors.SoftYellow,
                            DayFormColors.PaleMint,
                            DayFormColors.PaleLavender,
                            DayFormColors.SoftPeach
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            steps.forEachIndexed { idx, step ->
                                val isDone = step.id in completedIds
                                Surface(
                                    onClick = { onToggleStep(routine.id, step.id, stepIds, today) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isDone) DayFormColors.PaleMint else stepColors[idx % stepColors.size],
                                    border = BorderStroke(1.dp, if (isDone) DayFormColors.ForestGreen else DayFormColors.Hairline)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isDone) DayFormColors.ForestGreen else pair.accent.copy(alpha = 0.2f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isDone) {
                                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = DayFormColors.WarmIvory, modifier = Modifier.size(14.dp))
                                                } else {
                                                    Text("${idx + 1}", style = MaterialTheme.typography.labelSmall, color = pair.accent)
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(step.title, style = MaterialTheme.typography.bodyLarge)
                                        }
                                        Text("${step.estimatedMinutes}m", style = MaterialTheme.typography.labelMedium, color = DayFormColors.TextSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                EditorialSectionHeader(eyebrow = "COMPLETED LOGS", title = "Routine History", accentColor = DayFormColors.ForestGreen)
            }
            val completedLogs = routineLogs.filter { it.isCompleted }
            if (completedLogs.isEmpty()) {
                item {
                    EditorialEmptyState(
                        title = "No completed routine logs yet",
                        subtitle = "Finish all steps in a routine to record genuine history.",
                        accentColor = DayFormColors.ForestGreen
                    )
                }
            } else {
                items(completedLogs.take(20), key = { it.id }) { log ->
                    val rName = routines.firstOrNull { it.id == log.routineId }?.title ?: "Routine"
                    EditorialCard(containerColor = DayFormColors.PaperCream) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(rName, style = MaterialTheme.typography.titleSmall)
                            EditorialTag(text = "Done • ${log.date}", accentColor = DayFormColors.ForestGreen)
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        RoutineEditorDialog(
            existing = editingRoutine,
            existingSteps = editingRoutine?.let { stepsByRoutine[it.id] }.orEmpty(),
            onDismiss = { showCreateDialog = false },
            onSave = { routine, steps ->
                onSaveRoutine(routine, steps)
                showCreateDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RoutineEditorDialog(
    existing: RoutineEntity?,
    existingSteps: List<RoutineStepEntity>,
    onDismiss: () -> Unit,
    onSave: (RoutineEntity, List<Pair<String, Int>>) -> Unit
) {
    var title by remember(existing) { mutableStateOf(existing?.title.orEmpty()) }
    var type by remember(existing) { mutableStateOf(existing?.routineType ?: "MORNING") }
    var scheduledTime by remember(existing) { mutableStateOf(existing?.scheduledTime ?: "07:00") }
    var reminderTime by remember(existing) {
        mutableStateOf(existing?.let { AnalyticsEngine.parseStringList(it.remindersJson).firstOrNull() }.orEmpty())
    }
    var colorKey by remember(existing) { mutableStateOf(existing?.colorKey ?: "mustard") }
    val steps = remember(existingSteps) {
        mutableStateListOf<Pair<String, Int>>().apply {
            addAll(existingSteps.map { it.title to it.estimatedMinutes })
        }
    }
    var newStepTitle by remember { mutableStateOf("") }
    var newStepMins by remember { mutableStateOf("10") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DayFormColors.WarmIvory,
        title = { Text(if (existing == null) "Create Routine" else "Edit Routine") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Routine Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("MORNING", "NIGHT", "STUDY", "FITNESS", "WEEKEND", "CUSTOM").forEach { t ->
                        FilterChip(
                            selected = type == t,
                            onClick = { type = t },
                            label = { Text(t.lowercase().replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = scheduledTime,
                        onValueChange = { scheduledTime = it },
                        label = { Text("Time (HH:mm)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = reminderTime,
                        onValueChange = { reminderTime = it },
                        label = { Text("Reminder") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                EditorialColorSwatchRow(
                    selectedKey = colorKey,
                    onSelect = { colorKey = it.key },
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newStepTitle,
                        onValueChange = { newStepTitle = it },
                        label = { Text("Step") },
                        singleLine = true,
                        modifier = Modifier.weight(1.4f)
                    )
                    OutlinedTextField(
                        value = newStepMins,
                        onValueChange = { newStepMins = it.filter(Char::isDigit) },
                        label = { Text("Min") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.6f)
                    )
                    Button(onClick = {
                        if (newStepTitle.isNotBlank()) {
                            steps.add(newStepTitle.trim() to (newStepMins.toIntOrNull() ?: 10))
                            newStepTitle = ""
                        }
                    }) { Text("+") }
                }
                steps.forEachIndexed { idx, (st, mins) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${idx + 1}. $st (${mins}m)", style = MaterialTheme.typography.bodySmall)
                        IconButton(onClick = { steps.removeAt(idx) }, modifier = Modifier.size(22.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val remList = if (Regex("""^\d{2}:\d{2}$""").matches(reminderTime.trim())) listOf(reminderTime.trim()) else emptyList()
                        onSave(
                            RoutineEntity(
                                id = existing?.id ?: 0L,
                                title = title.trim(),
                                routineType = type,
                                scheduledTime = scheduledTime.trim().ifBlank { null },
                                remindersJson = AnalyticsEngine.encodeStringList(remList),
                                colorKey = colorKey,
                                createdAt = existing?.createdAt ?: System.currentTimeMillis()
                            ),
                            steps.toList()
                        )
                    }
                },
                enabled = title.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JournalScreen(
    today: LocalDate,
    entries: List<JournalEntryEntity>,
    onOpenDrawer: () -> Unit,
    onSaveEntry: (JournalEntryEntity) -> Unit,
    onDeleteEntry: (JournalEntryEntity) -> Unit
) {
    val accent = LocalDayFormTokens.current.primaryAccent
    var searchQuery by remember { mutableStateOf("") }
    var editingEntry by remember { mutableStateOf<JournalEntryEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }

    val filtered = remember(entries, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) entries
        else entries.filter {
            it.title.contains(q, true) || it.notes.contains(q, true) || it.reflection.contains(q, true) || it.date.contains(q)
        }
    }

    EditorialBackdrop(
        topAccent = DayFormColors.DustyRose,
        secondaryAccent = DayFormColors.MustardYellow,
        tertiaryAccent = DayFormColors.Lavender
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                            Text("PERSONAL PAGES", style = MaterialTheme.typography.labelSmall, color = accent)
                            Text("Notes & Journal", style = MaterialTheme.typography.headlineLarge)
                        }
                    }
                    Surface(
                        onClick = {
                            editingEntry = null
                            showEditor = true
                        },
                        shape = CircleShape,
                        color = accent,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Add, contentDescription = "New Entry", tint = DayFormColors.readableOn(accent))
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    placeholder = { Text("Search reflections, highlights, dates...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (filtered.isEmpty()) {
                item {
                    EditorialEmptyState(
                        title = "Fresh Journal Pages",
                        subtitle = "Capture daily reflections, highlights, and optional moods on warm editorial paper.",
                        accentColor = DayFormColors.DustyRose,
                        actionLabel = "Write Today's Note",
                        onAction = {
                            editingEntry = null
                            showEditor = true
                        }
                    )
                }
            } else {
                items(filtered, key = { it.id }) { entry ->
                    val highlights = AnalyticsEngine.parseStringList(entry.highlightsJson)
                    val moodColor = when (entry.mood) {
                        "Energised" -> DayFormColors.BurntOrange
                        "Focused" -> DayFormColors.CobaltBlue
                        "Grateful" -> DayFormColors.ForestGreen
                        "Calm" -> DayFormColors.Teal
                        "Inspired" -> DayFormColors.Lavender
                        else -> DayFormColors.DustyRose
                    }
                    EditorialCard(
                        containerColor = DayFormColors.PaperCream,
                        borderColor = moodColor.copy(alpha = 0.5f),
                        accentStripeColor = moodColor,
                        shadowTint = moodColor,
                        onClick = {
                            editingEntry = entry
                            showEditor = true
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(entry.date, style = MaterialTheme.typography.labelMedium, color = accent)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (!entry.mood.isNullOrBlank()) {
                                    EditorialTag(text = entry.mood, accentColor = moodColor)
                                }
                                IconButton(onClick = { onDeleteEntry(entry) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = DayFormColors.TextMuted, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        if (entry.title.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(entry.title, style = MaterialTheme.typography.headlineSmall)
                        }
                        if (entry.notes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(entry.notes, style = MaterialTheme.typography.bodyLarge, color = DayFormColors.TextPrimary)
                        }
                        if (entry.reflection.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("REFLECTION", style = MaterialTheme.typography.labelSmall, color = moodColor)
                            Text(entry.reflection, style = MaterialTheme.typography.bodyMedium, color = DayFormColors.TextSecondary)
                        }
                        if (highlights.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            highlights.forEach { hl ->
                                Text("★ $hl", style = MaterialTheme.typography.bodySmall, color = DayFormColors.DeepBurgundy)
                            }
                        }
                    }
                }
            }

            item(key = "journal_dev_footer") {
                EditorialDeveloperFooter()
            }
        }
    }

    if (showEditor) {
        JournalEditorDialog(
            existing = editingEntry,
            today = today,
            onDismiss = { showEditor = false },
            onSave = {
                onSaveEntry(it)
                showEditor = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JournalEditorDialog(
    existing: JournalEntryEntity?,
    today: LocalDate,
    onDismiss: () -> Unit,
    onSave: (JournalEntryEntity) -> Unit
) {
    var date by remember(existing) { mutableStateOf(existing?.date ?: DayFormClock.formatIso(today)) }
    var title by remember(existing) { mutableStateOf(existing?.title.orEmpty()) }
    var notes by remember(existing) { mutableStateOf(existing?.notes.orEmpty()) }
    var reflection by remember(existing) { mutableStateOf(existing?.reflection.orEmpty()) }
    var highlightsRaw by remember(existing) {
        mutableStateOf(existing?.let { AnalyticsEngine.parseStringList(it.highlightsJson).joinToString("\n") }.orEmpty())
    }
    var mood by remember(existing) { mutableStateOf(existing?.mood) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DayFormColors.WarmIvory,
        title = { Text(if (existing == null) "New Journal Entry" else "Edit Entry") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Headline") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Daily Notes") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = reflection, onValueChange = { reflection = it }, label = { Text("Reflection") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = highlightsRaw, onValueChange = { highlightsRaw = it }, label = { Text("Highlights (one per line)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Text("Mood (Optional)", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Calm", "Focused", "Inspired", "Grateful", "Energised", "Tired").forEach { m ->
                        FilterChip(selected = mood == m, onClick = { mood = if (mood == m) null else m }, label = { Text(m) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val hl = highlightsRaw.lines().map { it.trim() }.filter { it.isNotEmpty() }
                    onSave(
                        JournalEntryEntity(
                            id = existing?.id ?: 0L,
                            date = date.trim().ifBlank { DayFormClock.formatIso(today) },
                            title = title.trim(),
                            notes = notes.trim(),
                            reflection = reflection.trim(),
                            highlightsJson = AnalyticsEngine.encodeStringList(hl),
                            mood = mood,
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                },
                enabled = title.isNotBlank() || notes.isNotBlank() || reflection.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
