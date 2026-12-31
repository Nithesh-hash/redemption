package com.dayform.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.NotificationsActive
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dayform.app.data.local.CategoryEntity
import com.dayform.app.data.local.HabitEntity
import com.dayform.app.data.local.HabitLogEntity
import com.dayform.app.data.preferences.UserPreferences
import com.dayform.app.domain.ActivityDayStatus
import com.dayform.app.domain.AnalyticsEngine
import com.dayform.app.domain.DayFormClock
import com.dayform.app.ui.components.EditorialBackdrop
import com.dayform.app.ui.components.EditorialCard
import com.dayform.app.ui.components.EditorialColorSwatchRow
import com.dayform.app.ui.components.EditorialEmptyState
import com.dayform.app.ui.components.EditorialIcons
import com.dayform.app.ui.components.EditorialSectionHeader
import com.dayform.app.ui.components.EditorialTag
import com.dayform.app.ui.theme.DayFormColors
import com.dayform.app.ui.theme.LocalDayFormTokens
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun HabitsListScreen(
    today: LocalDate,
    prefs: UserPreferences,
    habits: List<HabitEntity>,
    habitLogs: List<HabitLogEntity>,
    categories: List<CategoryEntity>,
    onOpenDrawer: () -> Unit,
    onAddHabit: () -> Unit,
    onOpenHabitDetail: (Long) -> Unit,
    onToggleHabit: (HabitEntity, LocalDate) -> Unit,
    onIncrementHabit: (HabitEntity, Float, LocalDate) -> Unit
) {
    val accent = LocalDayFormTokens.current.primaryAccent
    var filterMode by remember { mutableStateOf("ALL") } // ALL, POSITIVE, NEGATIVE
    var searchQuery by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }

    val activeHabits = remember(habits) { habits.filter { !it.isArchived } }
    val filteredHabits = remember(activeHabits, filterMode, searchQuery) {
        activeHabits.filter { h ->
            val typeMatch = when (filterMode) {
                "POSITIVE" -> h.isPositive
                "NEGATIVE" -> !h.isPositive
                else -> true
            }
            val queryMatch = searchQuery.isBlank() || h.title.contains(searchQuery.trim(), ignoreCase = true)
            typeMatch && queryMatch
        }
    }

    val todayIso = remember(today) { DayFormClock.formatIso(today) }
    val todayLogs = remember(habitLogs, todayIso) { habitLogs.filter { it.date == todayIso }.associateBy { it.habitId } }
    val scheduledToday = remember(activeHabits, today) {
        activeHabits.filter { AnalyticsEngine.isHabitScheduledOn(it, today) }
    }
    val todayCompletionPct = remember(scheduledToday, todayLogs) {
        if (scheduledToday.isEmpty()) 0
        else ((scheduledToday.count { todayLogs[it.id]?.isCompleted == true }.toFloat() / scheduledToday.size) * 100f).roundToInt()
    }

    val weekDays = remember(today) { (6 downTo 0).map { today.minusDays(it.toLong()) } }
    val weeklyRates = remember(weekDays, activeHabits, habitLogs) {
        val logMap = habitLogs.associateBy { it.habitId to it.date }
        weekDays.map { day ->
            val scheduled = activeHabits.filter { AnalyticsEngine.isHabitScheduledOn(it, day) }
            if (scheduled.isEmpty()) 0f
            else scheduled.count {
                AnalyticsEngine.habitStatusOnDate(it, day, today, logMap) == ActivityDayStatus.COMPLETED
            }.toFloat() / scheduled.size.toFloat()
        }
    }

    val categoryMap = remember(categories) { categories.associateBy { it.id } }

    EditorialBackdrop(
        topAccent = DayFormColors.ForestGreen,
        secondaryAccent = DayFormColors.MustardYellow,
        tertiaryAccent = DayFormColors.Lavender
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 92.dp),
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
                            Text("DAILY CONSISTENCY", style = MaterialTheme.typography.labelSmall, color = DayFormColors.ForestGreen)
                            Text("Habits", style = MaterialTheme.typography.headlineLarge)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(onClick = { showSearch = !showSearch }) {
                            Icon(Icons.Rounded.Search, contentDescription = "Search")
                        }
                        Surface(
                            onClick = onAddHabit,
                            shape = CircleShape,
                            color = accent,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Add, contentDescription = "Add Habit", tint = DayFormColors.readableOn(accent))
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
                        placeholder = { Text("Search habits...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Summary KPI Row (genuine stats only)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    EditorialCard(
                        modifier = Modifier.weight(1f),
                        containerColor = DayFormColors.SoftYellow,
                        borderColor = DayFormColors.MustardYellow,
                        shadowTint = DayFormColors.MustardYellow
                    ) {
                        Text("${activeHabits.size}", style = MaterialTheme.typography.displaySmall, color = DayFormColors.TextPrimary)
                        Text("Active Habits", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                    }
                    EditorialCard(
                        modifier = Modifier.weight(1f),
                        containerColor = DayFormColors.PaleMint,
                        borderColor = DayFormColors.ForestGreen,
                        shadowTint = DayFormColors.ForestGreen
                    ) {
                        Text("$todayCompletionPct%", style = MaterialTheme.typography.displaySmall, color = DayFormColors.ForestGreen)
                        Text("Today's Completion", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                    }
                }
            }

            // 7-day colourful bar chart
            item {
                EditorialCard(
                    containerColor = DayFormColors.WarmIvory,
                    borderColor = DayFormColors.Hairline,
                    shadowTint = DayFormColors.Lavender
                ) {
                    Text("LAST 7 DAYS COMPLETION", style = MaterialTheme.typography.labelMedium, color = accent)
                    Spacer(modifier = Modifier.height(10.dp))
                    val barColors = listOf(
                        DayFormColors.Lavender,
                        DayFormColors.Teal,
                        DayFormColors.MustardYellow,
                        DayFormColors.BurntOrange,
                        DayFormColors.ForestGreen,
                        DayFormColors.CobaltBlue,
                        accent
                    )
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(86.dp)
                    ) {
                        val slotW = size.width / 7f
                        val barW = slotW * 0.46f
                        weeklyRates.forEachIndexed { idx, rate ->
                            val x = idx * slotW + (slotW - barW) / 2f
                            // track
                            drawRoundRect(
                                color = DayFormColors.Hairline.copy(alpha = 0.45f),
                                topLeft = Offset(x, 0f),
                                size = Size(barW, size.height),
                                cornerRadius = CornerRadius(6.dp.toPx())
                            )
                            val bh = (size.height * rate).coerceAtLeast(if (rate > 0f) 6.dp.toPx() else 0f)
                            if (bh > 0f) {
                                drawRoundRect(
                                    color = barColors[idx % barColors.size],
                                    topLeft = Offset(x, size.height - bh),
                                    size = Size(barW, bh),
                                    cornerRadius = CornerRadius(6.dp.toPx())
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        weekDays.forEach { d ->
                            Text(
                                text = d.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(3),
                                style = MaterialTheme.typography.labelSmall,
                                color = DayFormColors.TextSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Filter Chips
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ALL" to "All", "POSITIVE" to "Positive", "NEGATIVE" to "Avoid").forEach { (key, label) ->
                        val selected = filterMode == key
                        FilterChip(
                            selected = selected,
                            onClick = { filterMode = key },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accent,
                                selectedLabelColor = DayFormColors.readableOn(accent)
                            )
                        )
                    }
                }
            }

            if (filteredHabits.isEmpty()) {
                item {
                    EditorialEmptyState(
                        title = "No habits yet",
                        subtitle = "Create your first positive or negative habit to start tracking genuine streaks.",
                        accentColor = DayFormColors.ForestGreen,
                        actionLabel = "Create Habit",
                        onAction = onAddHabit
                    )
                }
            } else {
                items(filteredHabits, key = { it.id }) { habit ->
                    val stats = remember(habit, habitLogs, today) {
                        AnalyticsEngine.computeHabitStats(habit, habitLogs, today)
                    }
                    val pair = DayFormColors.accentByKey(habit.colorKey)
                    val todayLog = todayLogs[habit.id]
                    val completedToday = todayLog?.isCompleted == true
                    val isScheduledToday = AnalyticsEngine.isHabitScheduledOn(habit, today)
                    val categoryName = habit.categoryId?.let { categoryMap[it]?.name }

                    EditorialCard(
                        containerColor = pair.surface,
                        borderColor = pair.accent.copy(alpha = 0.45f),
                        shadowTint = pair.accent,
                        onClick = { onOpenHabitDetail(habit.id) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = pair.accent,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        EditorialIcons.byKey(habit.iconKey),
                                        contentDescription = null,
                                        tint = pair.onAccent
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = habit.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = DayFormColors.TextPrimary,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (!habit.isPositive) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        EditorialTag(text = "Avoid", accentColor = DayFormColors.CherryRed)
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = DayFormColors.BurntOrange,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Streak: ${stats.currentStreak}d • Best: ${stats.bestStreak}d",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DayFormColors.TextSecondary
                                    )
                                    if (categoryName != null) {
                                        Text("• $categoryName", style = MaterialTheme.typography.bodySmall, color = pair.accent)
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { stats.completionRate },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = pair.accent,
                                    trackColor = DayFormColors.WarmIvory
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            if (isScheduledToday) {
                                Column(horizontalAlignment = Alignment.End) {
                                    CompletionCircleButton(
                                        completed = completedToday,
                                        accent = pair.accent,
                                        onClick = { onToggleHabit(habit, today) }
                                    )
                                    if (habit.goalType != "YES_NO") {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "+1",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = pair.accent,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .clickable { onIncrementHabit(habit, 1f, today) }
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            } else {
                                EditorialTag(text = "Rest Day", accentColor = DayFormColors.TextMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HabitEditScreen(
    existingHabit: HabitEntity?,
    today: LocalDate,
    categories: List<CategoryEntity>,
    onBack: () -> Unit,
    onSave: (HabitEntity) -> Unit
) {
    var title by remember(existingHabit) { mutableStateOf(existingHabit?.title.orEmpty()) }
    var notes by remember(existingHabit) { mutableStateOf(existingHabit?.notes.orEmpty()) }
    var isPositive by remember(existingHabit) { mutableStateOf(existingHabit?.isPositive ?: true) }
    var scheduleType by remember(existingHabit) { mutableStateOf(existingHabit?.scheduleType ?: "DAILY") }
    val selectedWeekdays = remember(existingHabit) {
        mutableStateListOf<Int>().apply {
            val parsed = existingHabit?.let { AnalyticsEngine.parseIntList(it.scheduleDaysJson) }.orEmpty()
            if (parsed.isNotEmpty() && scheduleType == "WEEKLY") addAll(parsed)
            else addAll(listOf(1, 2, 3, 4, 5))
        }
    }
    val selectedMonthDays = remember(existingHabit) {
        mutableStateListOf<Int>().apply {
            val parsed = existingHabit?.let { AnalyticsEngine.parseIntList(it.scheduleDaysJson) }.orEmpty()
            if (parsed.isNotEmpty() && scheduleType == "MONTHLY") addAll(parsed)
            else add(1)
        }
    }
    var customIntervalText by remember(existingHabit) {
        mutableStateOf((existingHabit?.customIntervalDays ?: 2).toString())
    }
    var goalType by remember(existingHabit) { mutableStateOf(existingHabit?.goalType ?: "YES_NO") }
    var targetValueText by remember(existingHabit) {
        mutableStateOf(formatNumber(existingHabit?.targetValue ?: 1f))
    }
    var unitText by remember(existingHabit) { mutableStateOf(existingHabit?.unit.orEmpty()) }
    var colorKey by remember(existingHabit) { mutableStateOf(existingHabit?.colorKey ?: "lavender") }
    var iconKey by remember(existingHabit) { mutableStateOf(existingHabit?.iconKey ?: "sparkle") }
    var selectedCategoryId by remember(existingHabit) { mutableStateOf(existingHabit?.categoryId) }
    val reminders = remember(existingHabit) {
        mutableStateListOf<String>().apply {
            existingHabit?.let { addAll(AnalyticsEngine.parseStringList(it.remindersJson)) }
        }
    }
    var newReminderText by remember { mutableStateOf("08:00") }
    val accentPair = DayFormColors.accentByKey(colorKey)

    EditorialBackdrop(topAccent = accentPair.accent) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = if (existingHabit == null) "Create Habit" else "Edit Habit",
                    style = MaterialTheme.typography.headlineLarge
                )
            }

            EditorialCard(containerColor = accentPair.surface, borderColor = accentPair.accent.copy(alpha = 0.4f)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Habit Name") },
                    placeholder = { Text("e.g., Read 20 Pages, Drink Water, No Sugar") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isPositive) "Positive Habit (Build)" else "Negative Habit (Avoid / Limit)",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = if (isPositive) "Check off when completed" else "Track days you stayed clean",
                            style = MaterialTheme.typography.bodySmall,
                            color = DayFormColors.TextSecondary
                        )
                    }
                    Switch(checked = isPositive, onCheckedChange = { isPositive = it })
                }
            }

            // Schedule
            EditorialCard {
                Text("SCHEDULE CADENCE", style = MaterialTheme.typography.labelMedium, color = accentPair.accent)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("DAILY" to "Daily", "WEEKLY" to "Weekly", "MONTHLY" to "Monthly", "CUSTOM" to "Custom").forEach { (key, label) ->
                        FilterChip(
                            selected = scheduleType == key,
                            onClick = { scheduleType = key },
                            label = { Text(label) }
                        )
                    }
                }
                if (scheduleType == "WEEKLY") {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(1 to "M", 2 to "T", 3 to "W", 4 to "T", 5 to "F", 6 to "S", 7 to "S").forEach { (dow, lbl) ->
                            val picked = dow in selectedWeekdays
                            Surface(
                                onClick = {
                                    if (picked && selectedWeekdays.size > 1) selectedWeekdays.remove(dow)
                                    else if (!picked) selectedWeekdays.add(dow)
                                },
                                shape = CircleShape,
                                color = if (picked) accentPair.accent else DayFormColors.PaperCream,
                                border = BorderStroke(1.dp, accentPair.accent),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(lbl, color = if (picked) accentPair.onAccent else DayFormColors.TextPrimary)
                                }
                            }
                        }
                    }
                } else if (scheduleType == "MONTHLY") {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Days of month:", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..31).forEach { dom ->
                            val picked = dom in selectedMonthDays
                            Surface(
                                onClick = {
                                    if (picked && selectedMonthDays.size > 1) selectedMonthDays.remove(dom)
                                    else if (!picked) selectedMonthDays.add(dom)
                                },
                                shape = RoundedCornerShape(8.dp),
                                color = if (picked) accentPair.accent else DayFormColors.PaperCream,
                                border = BorderStroke(1.dp, DayFormColors.Hairline),
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("$dom", style = MaterialTheme.typography.labelSmall, color = if (picked) accentPair.onAccent else DayFormColors.TextPrimary)
                                }
                            }
                        }
                    }
                } else if (scheduleType == "CUSTOM") {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = customIntervalText,
                        onValueChange = { customIntervalText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Repeat every N days") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Goal Type & Target
            EditorialCard {
                Text("GOAL MEASUREMENT", style = MaterialTheme.typography.labelMedium, color = accentPair.accent)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "YES_NO" to "Yes / No",
                        "NUMERICAL" to "Numerical",
                        "DURATION" to "Duration",
                        "REPETITION" to "Repetition",
                        "QUANTITY" to "Quantity"
                    ).forEach { (key, label) ->
                        FilterChip(
                            selected = goalType == key,
                            onClick = { goalType = key },
                            label = { Text(label) }
                        )
                    }
                }
                if (goalType != "YES_NO") {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = targetValueText,
                            onValueChange = { targetValueText = it },
                            label = { Text("Target") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = unitText,
                            onValueChange = { unitText = it },
                            label = { Text("Custom Unit") },
                            placeholder = { Text("pages, min, L, reps") },
                            singleLine = true,
                            modifier = Modifier.weight(1.3f)
                        )
                    }
                }
            }

            // Category, Colour & Icon
            EditorialCard {
                Text("CATEGORY & EDITORIAL STYLE", style = MaterialTheme.typography.labelMedium, color = accentPair.accent)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategoryId == cat.id,
                            onClick = { selectedCategoryId = if (selectedCategoryId == cat.id) null else cat.id },
                            label = { Text(cat.name) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text("Card Accent", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                EditorialColorSwatchRow(
                    selectedKey = colorKey,
                    onSelect = { colorKey = it.key },
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text("Icon", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EditorialIcons.all.forEach { (key, vec) ->
                        val picked = iconKey == key
                        Surface(
                            onClick = { iconKey = key },
                            shape = RoundedCornerShape(10.dp),
                            color = if (picked) accentPair.accent else DayFormColors.PaperCream,
                            border = BorderStroke(1.dp, if (picked) accentPair.accent else DayFormColors.Hairline),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(vec, contentDescription = key, tint = if (picked) accentPair.onAccent else DayFormColors.TextPrimary)
                            }
                        }
                    }
                }
            }

            // Reminders & Notes
            EditorialCard {
                Text("REMINDERS & NOTES", style = MaterialTheme.typography.labelMedium, color = accentPair.accent)
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newReminderText,
                        onValueChange = { newReminderText = it },
                        label = { Text("Time (HH:mm)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            if (Regex("""^\d{2}:\d{2}$""").matches(newReminderText.trim()) && newReminderText.trim() !in reminders) {
                                reminders.add(newReminderText.trim())
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = accentPair.accent)
                    ) {
                        Text("Add")
                    }
                }
                if (reminders.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        reminders.forEach { r ->
                            FilterChip(
                                selected = true,
                                onClick = { reminders.remove(r) },
                                label = { Text("$r ×") },
                                leadingIcon = { Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes / Motivation") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Button(
                onClick = {
                    if (title.isBlank()) return@Button
                    val schedDays = when (scheduleType) {
                        "WEEKLY" -> selectedWeekdays.toList()
                        "MONTHLY" -> selectedMonthDays.toList()
                        else -> emptyList()
                    }
                    val habit = HabitEntity(
                        id = existingHabit?.id ?: 0L,
                        title = title.trim(),
                        notes = notes.trim(),
                        isPositive = isPositive,
                        scheduleType = scheduleType,
                        scheduleDaysJson = AnalyticsEngine.encodeIntList(schedDays),
                        customIntervalDays = customIntervalText.toIntOrNull()?.coerceAtLeast(1) ?: 2,
                        goalType = goalType,
                        targetValue = if (goalType == "YES_NO") 1f else (targetValueText.toFloatOrNull()?.coerceAtLeast(1f) ?: 1f),
                        unit = unitText.trim(),
                        colorKey = colorKey,
                        iconKey = iconKey,
                        categoryId = selectedCategoryId,
                        remindersJson = AnalyticsEngine.encodeStringList(reminders.toList()),
                        startDate = existingHabit?.startDate ?: DayFormClock.formatIso(today),
                        isArchived = existingHabit?.isArchived ?: false,
                        createdAt = existingHabit?.createdAt ?: System.currentTimeMillis()
                    )
                    onSave(habit)
                    onBack()
                },
                enabled = title.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentPair.accent,
                    contentColor = accentPair.onAccent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(if (existingHabit == null) "Save Habit" else "Update Habit", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun HabitDetailScreen(
    habit: HabitEntity?,
    logs: List<HabitLogEntity>,
    today: LocalDate,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onArchive: (HabitEntity) -> Unit,
    onDelete: (HabitEntity) -> Unit,
    onToggleDate: (HabitEntity, LocalDate) -> Unit
) {
    if (habit == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            TextButton(onClick = onBack) { Text("Habit not found — Go back") }
        }
        return
    }

    val pair = DayFormColors.accentByKey(habit.colorKey)
    val habitLogs = remember(logs, habit.id) { logs.filter { it.habitId == habit.id } }
    val stats = remember(habit, habitLogs, today) {
        AnalyticsEngine.computeHabitStats(habit, habitLogs, today)
    }
    val logMap = remember(habitLogs) { habitLogs.associateBy { it.date } }
    var currentMonth by remember(today) { mutableStateOf(YearMonth.from(today)) }
    var confirmDelete by remember { mutableStateOf(false) }

    val weeklyCount = remember(habit, habitLogs, today) {
        (0..6).count { offset ->
            val d = today.minusDays(offset.toLong())
            AnalyticsEngine.isHabitScheduledOn(habit, d) && logMap[DayFormClock.formatIso(d)]?.isCompleted == true
        }
    }
    val monthlyCount = remember(habit, habitLogs, currentMonth) {
        (1..currentMonth.lengthOfMonth()).count { dom ->
            val d = currentMonth.atDay(dom)
            !d.isAfter(today) && logMap[DayFormClock.formatIso(d)]?.isCompleted == true
        }
    }
    val yearlyCount = remember(habitLogs, today) {
        habitLogs.count { it.isCompleted && it.date.startsWith(today.year.toString()) }
    }

    EditorialBackdrop(topAccent = pair.accent) {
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
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Row {
                        IconButton(onClick = { onEdit(habit.id) }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit")
                        }
                        IconButton(onClick = {
                            onArchive(habit)
                            onBack()
                        }) {
                            Icon(Icons.Rounded.Archive, contentDescription = "Archive")
                        }
                        IconButton(onClick = { confirmDelete = true }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = DayFormColors.CherryRed)
                        }
                    }
                }
            }

            item {
                EditorialCard(
                    containerColor = pair.surface,
                    borderColor = pair.accent,
                    accentStripeColor = pair.accent,
                    shadowTint = pair.accent
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = RoundedCornerShape(14.dp), color = pair.accent, modifier = Modifier.size(48.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(EditorialIcons.byKey(habit.iconKey), contentDescription = null, tint = pair.onAccent)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(habit.title, style = MaterialTheme.typography.headlineMedium)
                            Text(
                                "${if (habit.isPositive) "Positive" else "Avoid"} • ${habit.scheduleType} • Since ${habit.startDate}",
                                style = MaterialTheme.typography.bodySmall,
                                color = DayFormColors.TextSecondary
                            )
                        }
                    }
                    if (habit.notes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(habit.notes, style = MaterialTheme.typography.bodyMedium, color = DayFormColors.TextSecondary)
                    }
                }
            }

            // Streaks & Statistics
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    EditorialCard(modifier = Modifier.weight(1f), containerColor = DayFormColors.SoftYellow, borderColor = DayFormColors.MustardYellow) {
                        Text("${stats.currentStreak}d", style = MaterialTheme.typography.headlineLarge)
                        Text("Current Streak", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                    }
                    EditorialCard(modifier = Modifier.weight(1f), containerColor = DayFormColors.PaleMint, borderColor = DayFormColors.ForestGreen) {
                        Text("${stats.bestStreak}d", style = MaterialTheme.typography.headlineLarge)
                        Text("Best Streak", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                    }
                    EditorialCard(modifier = Modifier.weight(1f), containerColor = DayFormColors.PaleLavender, borderColor = DayFormColors.Lavender) {
                        Text("${(stats.completionRate * 100).roundToInt()}%", style = MaterialTheme.typography.headlineLarge)
                        Text("Consistency", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                    }
                }
            }

            item {
                EditorialCard {
                    Text("WEEKLY • MONTHLY • YEARLY", style = MaterialTheme.typography.labelMedium, color = pair.accent)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text("$weeklyCount", style = MaterialTheme.typography.headlineMedium, color = DayFormColors.Teal)
                            Text("Last 7 Days", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text("$monthlyCount", style = MaterialTheme.typography.headlineMedium, color = DayFormColors.BurntOrange)
                            Text("This Month", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text("$yearlyCount", style = MaterialTheme.typography.headlineMedium, color = DayFormColors.DeepBurgundy)
                            Text("Year ${today.year}", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                        }
                    }
                }
            }

            // Interactive Calendar History
            item {
                EditorialCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { currentMonth = currentMonth.minusMonths(1) }) { Text("←") }
                        Text(
                            "${currentMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${currentMonth.year}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        TextButton(onClick = { currentMonth = currentMonth.plusMonths(1) }) { Text("→") }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    val firstDay = currentMonth.atDay(1)
                    val offset = (firstDay.dayOfWeek.value - 1)
                    val totalCells = offset + currentMonth.lengthOfMonth()
                    val rows = (totalCells + 6) / 7
                    val logsPairMap = remember(habitLogs) { habitLogs.associateBy { it.habitId to it.date } }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (r in 0 until rows) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                for (c in 0 until 7) {
                                    val idx = r * 7 + c - offset + 1
                                    if (idx !in 1..currentMonth.lengthOfMonth()) {
                                        Spacer(modifier = Modifier.weight(1f).height(34.dp))
                                    } else {
                                        val d = currentMonth.atDay(idx)
                                        val status = AnalyticsEngine.habitStatusOnDate(habit, d, today, logsPairMap)
                                        val bg = when (status) {
                                            ActivityDayStatus.COMPLETED -> pair.accent
                                            ActivityDayStatus.MISSED -> DayFormColors.LightRose
                                            ActivityDayStatus.PENDING -> DayFormColors.SoftYellow
                                            ActivityDayStatus.UNSCHEDULED -> DayFormColors.WarmIvory
                                        }
                                        val fg = when (status) {
                                            ActivityDayStatus.COMPLETED -> pair.onAccent
                                            ActivityDayStatus.UNSCHEDULED -> DayFormColors.TextMuted
                                            else -> DayFormColors.TextPrimary
                                        }
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(34.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(bg)
                                                .border(1.dp, DayFormColors.Hairline, RoundedCornerShape(8.dp))
                                                .clickable(enabled = !d.isAfter(today)) {
                                                    onToggleDate(habit, d)
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("$idx", style = MaterialTheme.typography.labelSmall, color = fg)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Tap any past or today scheduled date to update genuine log.",
                        style = MaterialTheme.typography.bodySmall,
                        color = DayFormColors.TextMuted
                    )
                }
            }

            // Completion History List
            item {
                EditorialSectionHeader(eyebrow = "GENUINE RECORDS", title = "Completion History", accentColor = pair.accent)
            }
            if (habitLogs.isEmpty()) {
                item {
                    EditorialEmptyState(
                        title = "No logs recorded yet",
                        subtitle = "Complete this habit today to begin your real history.",
                        accentColor = pair.accent
                    )
                }
            } else {
                items(habitLogs, key = { it.id }) { log ->
                    EditorialCard(containerColor = DayFormColors.PaperCream) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(log.date, style = MaterialTheme.typography.titleSmall)
                                if (log.note.isNotBlank()) {
                                    Text(log.note, style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                                }
                            }
                            EditorialTag(
                                text = if (log.isCompleted) "Completed (${formatNumber(log.value)})" else "Partial (${formatNumber(log.value)})",
                                accentColor = if (log.isCompleted) DayFormColors.ForestGreen else DayFormColors.BurntOrange
                            )
                        }
                    }
                }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = DayFormColors.WarmIvory,
            title = { Text("Delete Habit?") },
            text = { Text("This removes \"${habit.title}\" and all its completion logs permanently.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    onDelete(habit)
                    onBack()
                }) { Text("Delete", color = DayFormColors.CherryRed) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
            }
        )
    }
}
