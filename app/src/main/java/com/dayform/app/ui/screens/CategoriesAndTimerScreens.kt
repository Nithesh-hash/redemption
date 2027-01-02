package com.dayform.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dayform.app.data.local.CategoryEntity
import com.dayform.app.data.local.CustomTaskListEntity
import com.dayform.app.data.local.HabitEntity
import com.dayform.app.data.local.TaskEntity
import com.dayform.app.data.local.TimerSessionEntity
import com.dayform.app.ui.TimerMode
import com.dayform.app.ui.TimerUiState
import com.dayform.app.ui.components.EditorialBackdrop
import com.dayform.app.ui.components.EditorialCard
import com.dayform.app.ui.components.EditorialColorSwatchRow
import com.dayform.app.ui.components.EditorialDeveloperFooter
import com.dayform.app.ui.components.EditorialEmptyState
import com.dayform.app.ui.components.EditorialIcons
import com.dayform.app.ui.components.EditorialSectionHeader
import com.dayform.app.ui.components.EditorialTag
import com.dayform.app.ui.theme.DayFormColors
import com.dayform.app.ui.theme.LocalDayFormTokens
import com.dayform.app.ui.theme.PlayfairDisplayFamily
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CategoriesScreen(
    categories: List<CategoryEntity>,
    customLists: List<CustomTaskListEntity>,
    habits: List<HabitEntity>,
    tasks: List<TaskEntity>,
    onOpenDrawer: () -> Unit,
    onSaveCategory: (CategoryEntity) -> Unit,
    onDeleteCategory: (CategoryEntity) -> Unit,
    onSaveCustomList: (CustomTaskListEntity) -> Unit,
    onDeleteCustomList: (CustomTaskListEntity) -> Unit
) {
    val accent = LocalDayFormTokens.current.primaryAccent
    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showListDialog by remember { mutableStateOf(false) }

    EditorialBackdrop(
        topAccent = DayFormColors.Lavender,
        secondaryAccent = DayFormColors.MustardYellow,
        tertiaryAccent = DayFormColors.Teal
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 88.dp),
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
                            Text("LIFE PILLARS", style = MaterialTheme.typography.labelSmall, color = accent)
                            Text("Categories", style = MaterialTheme.typography.headlineLarge)
                        }
                    }
                    Surface(
                        onClick = {
                            editingCategory = null
                            showCategoryDialog = true
                        },
                        shape = CircleShape,
                        color = accent,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add Category", tint = DayFormColors.readableOn(accent))
                        }
                    }
                }
            }

            // Editorial Grid in chunked 2-column rows
            val rows = categories.chunked(2)
            items(rows) { pairRow ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pairRow.forEach { cat ->
                        val style = DayFormColors.accentByKey(cat.colorKey)
                        val habitCount = habits.count { !it.isArchived && it.categoryId == cat.id }
                        val taskCount = tasks.count { it.status != "ARCHIVED" && it.categoryId == cat.id }

                        EditorialCard(
                            modifier = Modifier.weight(1f),
                            containerColor = style.surface,
                            borderColor = style.accent.copy(alpha = 0.45f),
                            accentStripeColor = style.accent,
                            shadowTint = style.accent,
                            onClick = {
                                editingCategory = cat
                                showCategoryDialog = true
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = style.accent,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            EditorialIcons.byKey(cat.iconKey),
                                            contentDescription = null,
                                            tint = style.onAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Icon(
                                    Icons.Rounded.Edit,
                                    contentDescription = "Edit",
                                    tint = DayFormColors.TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(cat.name, style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                "$habitCount habits • $taskCount tasks",
                                style = MaterialTheme.typography.bodySmall,
                                color = DayFormColors.TextSecondary
                            )
                        }
                    }
                    if (pairRow.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            // Custom Task Lists
            item {
                Spacer(modifier = Modifier.height(4.dp))
                EditorialSectionHeader(
                    eyebrow = "CURATED COLLECTIONS",
                    title = "Custom Task Lists",
                    accentColor = DayFormColors.Teal,
                    actionLabel = "+ New List",
                    onAction = { showListDialog = true }
                )
            }

            if (customLists.isEmpty()) {
                item {
                    EditorialEmptyState(
                        title = "No custom lists yet",
                        subtitle = "Create dedicated task collections like Exam Prep, Reading List, or Weekend Errands.",
                        accentColor = DayFormColors.Teal,
                        actionLabel = "Create List",
                        onAction = { showListDialog = true }
                    )
                }
            } else {
                items(customLists, key = { it.id }) { list ->
                    val style = DayFormColors.accentByKey(list.colorKey)
                    val count = tasks.count { it.customListId == list.id && it.status != "ARCHIVED" }
                    EditorialCard(
                        containerColor = style.surface,
                        borderColor = style.accent.copy(alpha = 0.4f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(list.name, style = MaterialTheme.typography.titleMedium)
                                Text("$count active tasks", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                            }
                            IconButton(onClick = { onDeleteCustomList(list) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete List", tint = DayFormColors.CherryRed)
                            }
                        }
                    }
                }
            }

            item(key = "categories_dev_footer") {
                EditorialDeveloperFooter()
            }
        }
    }

    if (showCategoryDialog) {
        CategoryEditorDialog(
            existing = editingCategory,
            onDismiss = { showCategoryDialog = false },
            onSave = {
                onSaveCategory(it)
                showCategoryDialog = false
            },
            onDelete = editingCategory?.let { cat ->
                {
                    onDeleteCategory(cat)
                    showCategoryDialog = false
                }
            }
        )
    }

    if (showListDialog) {
        var listName by remember { mutableStateOf("") }
        var colorKey by remember { mutableStateOf("teal") }
        AlertDialog(
            onDismissRequest = { showListDialog = false },
            containerColor = DayFormColors.WarmIvory,
            title = { Text("Create Custom Task List") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = listName,
                        onValueChange = { listName = it },
                        label = { Text("List Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    EditorialColorSwatchRow(
                        selectedKey = colorKey,
                        onSelect = { colorKey = it.key },
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (listName.isNotBlank()) {
                            onSaveCustomList(CustomTaskListEntity(name = listName.trim(), colorKey = colorKey))
                            showListDialog = false
                        }
                    },
                    enabled = listName.isNotBlank()
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showListDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun CategoryEditorDialog(
    existing: CategoryEntity?,
    onDismiss: () -> Unit,
    onSave: (CategoryEntity) -> Unit,
    onDelete: (() -> Unit)?
) {
    var name by remember(existing) { mutableStateOf(existing?.name.orEmpty()) }
    var colorKey by remember(existing) { mutableStateOf(existing?.colorKey ?: "burgundy") }
    var iconKey by remember(existing) { mutableStateOf(existing?.iconKey ?: "sparkle") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DayFormColors.WarmIvory,
        title = { Text(if (existing == null) "New Category" else "Edit Category") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Category Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Colour", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                EditorialColorSwatchRow(
                    selectedKey = colorKey,
                    onSelect = { colorKey = it.key },
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                )
                Text("Icon", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EditorialIcons.all.forEach { (key, vec) ->
                        val picked = iconKey == key
                        Surface(
                            onClick = { iconKey = key },
                            shape = RoundedCornerShape(10.dp),
                            color = if (picked) DayFormColors.accentByKey(colorKey).accent else DayFormColors.PaperCream,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    vec,
                                    contentDescription = key,
                                    tint = if (picked) DayFormColors.WarmIvory else DayFormColors.TextPrimary
                                )
                            }
                        }
                    }
                }
                if (onDelete != null) {
                    TextButton(onClick = onDelete) {
                        Text("Delete Category", color = DayFormColors.CherryRed)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            CategoryEntity(
                                id = existing?.id ?: 0L,
                                name = name.trim(),
                                colorKey = colorKey,
                                iconKey = iconKey,
                                isDefault = existing?.isDefault ?: false,
                                sortOrder = existing?.sortOrder ?: 99
                            )
                        )
                    }
                },
                enabled = name.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TimerScreen(
    timerState: TimerUiState,
    timerSessions: List<TimerSessionEntity>,
    habits: List<HabitEntity>,
    tasks: List<TaskEntity>,
    onOpenDrawer: () -> Unit,
    onSetMode: (TimerMode) -> Unit,
    onToggleRun: () -> Unit,
    onReset: (Boolean) -> Unit,
    onUpdateConfig: (Int?, Int?, Int?, Int?, Int?, Int?) -> Unit,
    onLinkActivity: (HabitEntity?, TaskEntity?) -> Unit,
    onDeleteSession: (TimerSessionEntity) -> Unit
) {
    val accent = LocalDayFormTokens.current.primaryAccent
    var showLinkDialog by remember { mutableStateOf(false) }

    EditorialBackdrop(
        topAccent = DayFormColors.DeepBurgundy,
        secondaryAccent = DayFormColors.BurntOrange,
        tertiaryAccent = DayFormColors.Lavender
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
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
                        Text("DEEP FOCUS STUDIO", style = MaterialTheme.typography.labelSmall, color = DayFormColors.BurntOrange)
                        Text("Timer", style = MaterialTheme.typography.headlineLarge)
                    }
                }
            }

            // Mode selector
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    TimerMode.entries.forEach { mode ->
                        val selected = timerState.mode == mode
                        FilterChip(
                            selected = selected,
                            onClick = { onSetMode(mode) },
                            label = { Text(mode.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accent,
                                selectedLabelColor = DayFormColors.readableOn(accent)
                            )
                        )
                    }
                }
            }

            // Large Circular Editorial Timer
            item {
                EditorialCard(
                    containerColor = DayFormColors.PaperCream,
                    borderColor = accent.copy(alpha = 0.4f),
                    shadowTint = DayFormColors.Lavender,
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier.size(230.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = 16.dp.toPx()
                                val inset = stroke / 2f + 10.dp.toPx()
                                val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val outerR = size.width / 2f - 2.dp.toPx()

                                // Decorative editorial tick marks
                                for (i in 0 until 24) {
                                    val angle = Math.toRadians(i * 15.0)
                                    val r1 = outerR - 5.dp.toPx()
                                    val r2 = outerR
                                    drawLine(
                                        color = if (i % 6 == 0) DayFormColors.DeepBurgundy else DayFormColors.Lavender,
                                        start = Offset(
                                            center.x + (r1 * cos(angle)).toFloat(),
                                            center.y + (r1 * sin(angle)).toFloat()
                                        ),
                                        end = Offset(
                                            center.x + (r2 * cos(angle)).toFloat(),
                                            center.y + (r2 * sin(angle)).toFloat()
                                        ),
                                        strokeWidth = if (i % 6 == 0) 2.2.dp.toPx() else 1.2.dp.toPx()
                                    )
                                }

                                // Track
                                drawArc(
                                    color = DayFormColors.SoftPeach,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = stroke)
                                )

                                // Multi-tone progress arc (Burgundy -> Burnt Orange -> Lavender)
                                val sweep = 360f * timerState.progress
                                if (sweep > 0f) {
                                    drawArc(
                                        color = if (timerState.isBreakPhase) DayFormColors.Teal else DayFormColors.DeepBurgundy,
                                        startAngle = -90f,
                                        sweepAngle = sweep,
                                        useCenter = false,
                                        topLeft = Offset(inset, inset),
                                        size = arcSize,
                                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                                    )
                                    if (sweep > 40f) {
                                        drawArc(
                                            color = DayFormColors.BurntOrange,
                                            startAngle = -90f + sweep * 0.55f,
                                            sweepAngle = sweep * 0.45f,
                                            useCenter = false,
                                            topLeft = Offset(inset, inset),
                                            size = arcSize,
                                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                                        )
                                    }
                                }
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                val mins = timerState.displaySeconds / 60
                                val secs = timerState.displaySeconds % 60
                                Text(
                                    text = String.format("%02d:%02d", mins, secs),
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontFamily = PlayfairDisplayFamily,
                                        fontSize = 42.sp,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = DayFormColors.TextPrimary
                                )
                                Text(
                                    text = when {
                                        timerState.mode == TimerMode.INTERVAL ->
                                            "${if (timerState.isBreakPhase) "Rest" else "Work"} • Round ${timerState.currentRound}/${timerState.intervalTotalRounds}"
                                        timerState.isBreakPhase -> "Break Time"
                                        else -> timerState.mode.label
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DayFormColors.BurntOrange
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Link activity chip
                        Surface(
                            onClick = { showLinkDialog = true },
                            shape = RoundedCornerShape(10.dp),
                            color = DayFormColors.PaleLavender,
                            border = BorderStroke(1.dp, DayFormColors.Lavender)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Link, contentDescription = null, tint = DayFormColors.DeepBurgundy, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = timerState.linkedLabel ?: "Link to Habit or Task",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = DayFormColors.TextPrimary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Controls
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = onToggleRun,
                                shape = CircleShape,
                                color = accent,
                                modifier = Modifier.size(58.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        if (timerState.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = "Start/Pause",
                                        tint = DayFormColors.readableOn(accent),
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                            Surface(
                                onClick = { onReset(timerState.mode == TimerMode.STOPWATCH) },
                                shape = CircleShape,
                                color = DayFormColors.SoftPeach,
                                border = BorderStroke(1.2.dp, DayFormColors.BurntOrange),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = "Reset", tint = DayFormColors.BurntOrange)
                                }
                            }
                        }

                        // Preset adjustments when stopped
                        if (!timerState.isRunning && (timerState.mode == TimerMode.POMODORO || timerState.mode == TimerMode.COUNTDOWN)) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(15, 25, 45, 60).forEach { mins ->
                                    OutlinedButton(
                                        onClick = {
                                            if (timerState.mode == TimerMode.POMODORO) onUpdateConfig(mins, null, null, null, null, null)
                                            else onUpdateConfig(null, null, mins, null, null, null)
                                        },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text("${mins}m", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Timer History
            item {
                EditorialSectionHeader(
                    eyebrow = "RECORDED SESSIONS",
                    title = "Timer History",
                    accentColor = DayFormColors.DeepBurgundy
                )
            }

            if (timerSessions.isEmpty()) {
                item {
                    EditorialEmptyState(
                        title = "No focus sessions yet",
                        subtitle = "Complete a Pomodoro, Countdown, Interval, or Stopwatch session to log real focus time.",
                        accentColor = DayFormColors.Lavender
                    )
                }
            } else {
                items(timerSessions, key = { it.id }) { session ->
                    EditorialCard(
                        containerColor = DayFormColors.WarmIvory,
                        borderColor = DayFormColors.Lavender
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = session.linkedLabel ?: session.mode.lowercase().replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "${session.mode} • ${session.date}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DayFormColors.TextSecondary
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                EditorialTag(
                                    text = "${(session.durationSeconds / 60).coerceAtLeast(1)} min",
                                    accentColor = DayFormColors.DeepBurgundy
                                )
                                IconButton(onClick = { onDeleteSession(session) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = DayFormColors.TextMuted, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLinkDialog) {
        AlertDialog(
            onDismissRequest = { showLinkDialog = false },
            containerColor = DayFormColors.WarmIvory,
            title = { Text("Link Focus Session") },
            text = {
                LazyColumn(modifier = Modifier.height(260.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        OutlinedButton(onClick = {
                            onLinkActivity(null, null)
                            showLinkDialog = false
                        }, modifier = Modifier.fillMaxWidth()) { Text("Unlink / Free Focus") }
                    }
                    items(habits.filter { !it.isArchived }) { h ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onLinkActivity(h, null)
                                    showLinkDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EditorialTag(text = "Habit", accentColor = DayFormColors.ForestGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(h.title)
                        }
                    }
                    items(tasks.filter { it.status != "COMPLETED" && it.status != "ARCHIVED" }) { t ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onLinkActivity(null, t)
                                    showLinkDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EditorialTag(text = "Task", accentColor = DayFormColors.DeepBurgundy)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(t.title)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showLinkDialog = false }) { Text("Close") } }
        )
    }
}
