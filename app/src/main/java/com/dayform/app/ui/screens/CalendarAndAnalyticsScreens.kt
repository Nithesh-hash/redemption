package com.dayform.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dayform.app.data.local.AcademicClassSlotEntity
import com.dayform.app.data.local.AcademicExceptionEntity
import com.dayform.app.data.local.AcademicImportantDateEntity
import com.dayform.app.data.local.AcademicSemesterEntity
import com.dayform.app.data.local.CategoryEntity
import com.dayform.app.data.local.HabitEntity
import com.dayform.app.data.local.HabitLogEntity
import com.dayform.app.data.local.RoutineEntity
import com.dayform.app.data.local.RoutineLogEntity
import com.dayform.app.data.local.TaskEntity
import com.dayform.app.data.local.TaskLogEntity
import com.dayform.app.data.local.TimerSessionEntity
import com.dayform.app.data.local.TimetableVersionEntity
import com.dayform.app.data.preferences.UserPreferences
import com.dayform.app.domain.ActivityDayStatus
import com.dayform.app.domain.AnalyticsEngine
import com.dayform.app.domain.DayFormClock
import com.dayform.app.ui.components.EditorialBackdrop
import com.dayform.app.ui.components.EditorialCard
import com.dayform.app.ui.components.EditorialDeveloperFooter
import com.dayform.app.ui.components.EditorialEmptyState
import com.dayform.app.ui.components.EditorialSectionHeader
import com.dayform.app.ui.components.EditorialTag
import com.dayform.app.ui.theme.DayFormColors
import com.dayform.app.ui.theme.LocalDayFormTokens
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun CalendarScreen(
    selectedDate: LocalDate,
    today: LocalDate,
    prefs: UserPreferences,
    habits: List<HabitEntity>,
    habitLogs: List<HabitLogEntity>,
    tasks: List<TaskEntity>,
    taskLogs: List<TaskLogEntity>,
    semesters: List<AcademicSemesterEntity>,
    timetableVersions: List<TimetableVersionEntity>,
    classSlots: List<AcademicClassSlotEntity>,
    academicExceptions: List<AcademicExceptionEntity>,
    importantDates: List<AcademicImportantDateEntity>,
    onOpenDrawer: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onJumpToTodayScreen: () -> Unit
) {
    val accent = LocalDayFormTokens.current.primaryAccent
    var viewMode by remember { mutableStateOf("MONTHLY") } // DAILY, WEEKLY, MONTHLY
    var visibleMonth by remember(selectedDate) { mutableStateOf(YearMonth.from(selectedDate)) }

    val logMap = remember(habitLogs) { habitLogs.associateBy { it.habitId to it.date } }
    val taskLogMap = remember(taskLogs) { taskLogs.associateBy { it.taskId to it.date } }
    val selectedIso = remember(selectedDate) { DayFormClock.formatIso(selectedDate) }
    val dayHabits = remember(habits, selectedDate) {
        habits.filter { !it.isArchived && AnalyticsEngine.isHabitScheduledOn(it, selectedDate) }
    }
    val dayTasks = remember(tasks, selectedDate) {
        tasks.filter { AnalyticsEngine.isTaskScheduledOn(it, selectedDate) }
    }
    val activeSem = remember(semesters) { semesters.firstOrNull { it.isActive } }
    val activeVer = remember(timetableVersions, activeSem) {
        activeSem?.let { sem -> timetableVersions.firstOrNull { it.semesterId == sem.id && it.isActive } }
    }
    val dayImportantDates = remember(importantDates, selectedIso) {
        importantDates.filter { selectedIso in it.startDateIso..it.endDateIso }
    }
    val (isNoClassDay, dayClasses) = remember(selectedDate, activeSem, activeVer, classSlots, academicExceptions, importantDates) {
        AnalyticsEngine.effectiveClassesForDate(
            date = selectedDate,
            activeSemesterId = activeSem?.id,
            activeVersionId = activeVer?.id,
            slots = classSlots,
            exceptions = academicExceptions,
            importantDates = importantDates,
            semesterStartDate = activeSem?.startDate,
            semesterEndDate = activeSem?.endDate
        )
    }

    val activeImportantDatesInMonth = remember(visibleMonth, habits, habitLogs, tasks, activeSem, activeVer, classSlots, academicExceptions, importantDates) {
        val monthDays = (1..visibleMonth.lengthOfMonth()).map { visibleMonth.atDay(it) }
        val activeHabitsList = habits.filter { !it.isArchived }
        monthDays.associateWith { d ->
            val dIso = DayFormClock.formatIso(d)
            val dImportant = importantDates.filter { dIso in it.startDateIso..it.endDateIso }
            val hasHabits = activeHabitsList.any { AnalyticsEngine.isHabitScheduledOn(it, d) }
            val hasTasks = tasks.any { AnalyticsEngine.isTaskScheduledOn(it, d) }
            val (_, effectiveDayClasses) = AnalyticsEngine.effectiveClassesForDate(
                date = d,
                activeSemesterId = activeSem?.id,
                activeVersionId = activeVer?.id,
                slots = classSlots,
                exceptions = academicExceptions,
                importantDates = importantDates,
                semesterStartDate = activeSem?.startDate,
                semesterEndDate = activeSem?.endDate
            )
            listOf(hasHabits, hasTasks, effectiveDayClasses.isNotEmpty(), dImportant.isNotEmpty())
        }
    }

    val weekDays = remember(selectedDate, prefs.weekStartDay) {
        val startDow = DayOfWeek.of(prefs.weekStartDay.coerceIn(1, 7))
        var start = selectedDate
        while (start.dayOfWeek != startDow) start = start.minusDays(1)
        (0..6).map { start.plusDays(it.toLong()) }
    }

    EditorialBackdrop(
        topAccent = DayFormColors.CobaltBlue,
        secondaryAccent = DayFormColors.MustardYellow,
        tertiaryAccent = DayFormColors.DustyRose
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
                            Text("EDITORIAL SCHEDULE", style = MaterialTheme.typography.labelSmall, color = DayFormColors.CobaltBlue)
                            Text("Calendar", style = MaterialTheme.typography.headlineLarge)
                        }
                    }
                    Surface(
                        onClick = onJumpToTodayScreen,
                        shape = RoundedCornerShape(10.dp),
                        color = accent
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Open Today", style = MaterialTheme.typography.labelMedium, color = DayFormColors.readableOn(accent))
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = DayFormColors.readableOn(accent), modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("DAILY" to "Daily", "WEEKLY" to "Weekly", "MONTHLY" to "Monthly").forEach { (key, label) ->
                        FilterChip(
                            selected = viewMode == key,
                            onClick = { viewMode = key },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accent,
                                selectedLabelColor = DayFormColors.readableOn(accent)
                            )
                        )
                    }
                }
            }

            if (viewMode == "MONTHLY") {
                item {
                    EditorialCard(containerColor = DayFormColors.PaperCream, shadowTint = DayFormColors.CobaltBlue) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = { visibleMonth = visibleMonth.minusMonths(1) }) { Text("←") }
                            Text(
                                "${visibleMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${visibleMonth.year}",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            TextButton(onClick = { visibleMonth = visibleMonth.plusMonths(1) }) { Text("→") }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            listOf("M", "T", "W", "T", "F", "S", "S").forEach { d ->
                                Text(
                                    d,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DayFormColors.TextSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))

                        val firstDow = visibleMonth.atDay(1).dayOfWeek.value - 1
                        val total = firstDow + visibleMonth.lengthOfMonth()
                        val rows = (total + 6) / 7
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (r in 0 until rows) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    for (c in 0 until 7) {
                                        val dom = r * 7 + c - firstDow + 1
                                        if (dom !in 1..visibleMonth.lengthOfMonth()) {
                                            Spacer(modifier = Modifier.weight(1f).height(44.dp))
                                        } else {
                                            val d = visibleMonth.atDay(dom)
                                            val isSelected = d == selectedDate
                                            val isToday = d == today
                                            val flags = activeImportantDatesInMonth[d] ?: listOf(false, false, false, false)
                                            val hasHabits = flags[0]
                                            val hasTasks = flags[1]
                                            val hasClasses = flags[2]
                                            val hasImp = flags[3]

                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(44.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(
                                                        when {
                                                            isSelected -> accent
                                                            isToday -> DayFormColors.SoftYellow
                                                            hasImp -> DayFormColors.SoftPeach.copy(alpha = 0.65f)
                                                            else -> DayFormColors.WarmIvory
                                                        }
                                                    )
                                                    .border(
                                                        1.dp,
                                                        if (isSelected) accent else DayFormColors.Hairline,
                                                        RoundedCornerShape(10.dp)
                                                    )
                                                    .clickable { onSelectDate(d) },
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    "$dom",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (isSelected) DayFormColors.readableOn(accent) else DayFormColors.TextPrimary
                                                )
                                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                                    if (hasHabits) Box(Modifier.size(4.dp).clip(CircleShape).background(DayFormColors.ForestGreen))
                                                    if (hasTasks) Box(Modifier.size(4.dp).clip(CircleShape).background(DayFormColors.BurntOrange))
                                                    if (hasClasses) Box(Modifier.size(4.dp).clip(CircleShape).background(DayFormColors.CobaltBlue))
                                                    if (hasImp) Box(Modifier.size(4.dp).clip(CircleShape).background(DayFormColors.CherryRed))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (viewMode == "WEEKLY") {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        weekDays.forEach { day ->
                            val summary = AnalyticsEngine.summarizeDay(day, today, habits, habitLogs, tasks, emptyList(), emptyList(), taskLogs)
                            val wIso = DayFormClock.formatIso(day)
                            val wImp = importantDates.filter { wIso in it.startDateIso..it.endDateIso }
                            val (_, wEffectiveClasses) = AnalyticsEngine.effectiveClassesForDate(
                                date = day,
                                activeSemesterId = activeSem?.id,
                                activeVersionId = activeVer?.id,
                                slots = classSlots,
                                exceptions = academicExceptions,
                                importantDates = importantDates,
                                semesterStartDate = activeSem?.startDate,
                                semesterEndDate = activeSem?.endDate
                            )
                            val wClassesCount = wEffectiveClasses.size
                            val isSel = day == selectedDate
                            EditorialCard(
                                containerColor = if (isSel) DayFormColors.SoftYellow else DayFormColors.WarmIvory,
                                borderColor = if (isSel) accent else DayFormColors.Hairline,
                                onClick = { onSelectDate(day) }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            day.format(DateTimeFormatter.ofPattern("EEEE, MMM d")),
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            "${summary.completedCount} done • ${summary.missedCount} missed • ${summary.pendingCount} pending • $wClassesCount classes" +
                                                (wImp.firstOrNull()?.let { " • ${it.title}" } ?: ""),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = DayFormColors.TextSecondary
                                        )
                                    }
                                    EditorialTag(text = "${summary.completionPercentage}%", accentColor = accent)
                                }
                            }
                        }
                    }
                }
            }

            // Selected Day Details (shown in all views!)
            item {
                val summary = AnalyticsEngine.summarizeDay(selectedDate, today, habits, habitLogs, tasks, emptyList(), emptyList(), taskLogs)
                EditorialCard(containerColor = DayFormColors.SoftPeach, borderColor = DayFormColors.BurntOrange) {
                    Text(
                        selectedDate.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")),
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        EditorialTag(text = "${summary.completedCount} Completed", accentColor = DayFormColors.ForestGreen)
                        EditorialTag(text = "${summary.missedCount} Missed", accentColor = DayFormColors.CherryRed)
                        EditorialTag(text = "${summary.pendingCount} Pending", accentColor = DayFormColors.MustardYellow)
                    }
                }
            }

            if (dayImportantDates.isNotEmpty()) {
                items(dayImportantDates, key = { "cal_imp_${it.id}" }) { imp ->
                    val tagColor = when (imp.tag) {
                        "Holiday" -> DayFormColors.ForestGreen
                        "Exam" -> DayFormColors.CherryRed
                        "Event" -> DayFormColors.Lavender
                        "Registration" -> DayFormColors.CobaltBlue
                        else -> DayFormColors.Teal
                    }
                    EditorialCard(
                        containerColor = DayFormColors.SoftYellow,
                        borderColor = DayFormColors.MustardYellow
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(imp.dateLabel, style = MaterialTheme.typography.labelSmall, color = tagColor)
                                Text(imp.title, style = MaterialTheme.typography.titleMedium)
                            }
                            EditorialTag(text = imp.tag, accentColor = tagColor)
                        }
                    }
                }
            }

            if (dayHabits.isEmpty() && dayTasks.isEmpty() && dayClasses.isEmpty() && dayImportantDates.isEmpty()) {
                item {
                    EditorialEmptyState(
                        title = "Quiet Day",
                        subtitle = "No habits, tasks, classes, or important dates on this date.",
                        accentColor = DayFormColors.CobaltBlue
                    )
                }
            } else {
                items(dayHabits, key = { "cal_h_${it.id}" }) { h ->
                    val status = AnalyticsEngine.habitStatusOnDate(h, selectedDate, today, logMap)
                    val tagColor = when (status) {
                        ActivityDayStatus.COMPLETED -> DayFormColors.ForestGreen
                        ActivityDayStatus.MISSED -> DayFormColors.CherryRed
                        ActivityDayStatus.PENDING -> DayFormColors.MustardYellow
                        ActivityDayStatus.UNSCHEDULED -> DayFormColors.TextMuted
                    }
                    EditorialCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(h.title, style = MaterialTheme.typography.titleMedium)
                                Text("Habit", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                            }
                            EditorialTag(text = status.name.lowercase().replaceFirstChar { it.uppercase() }, accentColor = tagColor)
                        }
                    }
                }
                items(dayTasks, key = { "cal_t_${it.id}" }) { t ->
                    val completedOnDate = AnalyticsEngine.isTaskCompletedOnDate(t, selectedDate, taskLogMap)
                    val statusColor = when {
                        completedOnDate && !selectedDate.isAfter(today) -> DayFormColors.ForestGreen
                        selectedDate.isBefore(today) -> DayFormColors.CherryRed
                        else -> DayFormColors.BurntOrange
                    }
                    EditorialCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(t.title, style = MaterialTheme.typography.titleMedium)
                                Text(if (t.isRecurring) "Recurring Task" else "Task", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                            }
                            EditorialTag(
                                text = when {
                                    completedOnDate && !selectedDate.isAfter(today) -> "Completed"
                                    selectedDate.isBefore(today) -> "Missed"
                                    else -> "Pending"
                                },
                                accentColor = statusColor
                            )
                        }
                    }
                }
                items(dayClasses, key = { "cal_c_${it.id}_${it.startTime}" }) { c ->
                    val pair = DayFormColors.accentByKey(c.colorKey)
                    EditorialCard(containerColor = pair.surface, borderColor = pair.accent.copy(alpha = 0.45f)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${c.courseCode} • ${c.courseTitle}", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${DayFormClock.formatTime(c.startTime, prefs.use24HourFormat)} – ${DayFormClock.formatTime(c.endTime, prefs.use24HourFormat)}" +
                                        (if (c.roomNumber.isNotBlank()) " • ${c.roomNumber}" else "") +
                                        (if (c.slotCode.isNotBlank()) " • ${c.slotCode}" else ""),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DayFormColors.TextSecondary
                                )
                            }
                            EditorialTag(text = "Class", accentColor = pair.accent)
                        }
                    }
                }
            }

            item(key = "calendar_dev_footer") {
                EditorialDeveloperFooter()
            }
        }
    }
}

@Composable
fun AnalyticsScreen(
    today: LocalDate,
    habits: List<HabitEntity>,
    habitLogs: List<HabitLogEntity>,
    tasks: List<TaskEntity>,
    taskLogs: List<TaskLogEntity>,
    routines: List<RoutineEntity>,
    routineLogs: List<RoutineLogEntity>,
    timerSessions: List<TimerSessionEntity>,
    categories: List<CategoryEntity>,
    onOpenDrawer: () -> Unit
) {
    val accent = LocalDayFormTokens.current.primaryAccent
    var selectedTab by remember { mutableStateOf("OVERVIEW") } // OVERVIEW, WEEKLY, MONTHLY, YEARLY

    val activeHabits = remember(habits) { habits.filter { !it.isArchived } }
    val allHabitStats = remember(activeHabits, habitLogs, today) {
        activeHabits.map { it to AnalyticsEngine.computeHabitStats(it, habitLogs, today) }
    }
    val activeRecurringTasks = remember(tasks) { tasks.filter { it.isRecurring && it.status != "ARCHIVED" } }
    val oneTimeTasks = remember(tasks) { tasks.filter { !it.isRecurring && it.status != "ARCHIVED" } }
    val taskLogMap = remember(taskLogs) { taskLogs.associateBy { it.taskId to it.date } }
    val allRecurringTaskStats = remember(activeRecurringTasks, taskLogs, today) {
        activeRecurringTasks.map { it to AnalyticsEngine.computeRecurringTaskStats(it, taskLogs, today) }
    }

    val bestStreakOverall = remember(allHabitStats, allRecurringTaskStats) {
        maxOf(
            allHabitStats.maxOfOrNull { it.second.bestStreak } ?: 0,
            allRecurringTaskStats.maxOfOrNull { it.second.bestStreak } ?: 0
        )
    }
    val totalScheduledHabits = remember(allHabitStats) { allHabitStats.sumOf { it.second.scheduledCount } }
    val totalCompletedHabits = remember(allHabitStats) { allHabitStats.sumOf { it.second.completedCount } }
    val totalMissedHabits = remember(allHabitStats) { allHabitStats.sumOf { it.second.missedCount } }

    val oneTimeCompletedCount = remember(oneTimeTasks, today) {
        oneTimeTasks.count { t ->
            t.status == "COMPLETED" && (t.dueDate == null || !DayFormClock.parseIso(t.dueDate).isAfter(today))
        }
    }
    val oneTimeScheduledCount = remember(oneTimeTasks, today) {
        oneTimeTasks.count { t ->
            t.dueDate == null || !DayFormClock.parseIso(t.dueDate).isAfter(today)
        }
    }
    val recurringCompletedTotal = remember(allRecurringTaskStats) { allRecurringTaskStats.sumOf { it.second.completedCount } }
    val recurringScheduledTotal = remember(allRecurringTaskStats) { allRecurringTaskStats.sumOf { it.second.scheduledCount } }
    val recurringMissedTotal = remember(allRecurringTaskStats) { allRecurringTaskStats.sumOf { it.second.missedCount } }

    val completedTasksCount = oneTimeCompletedCount + recurringCompletedTotal
    val pendingTasksCount = remember(oneTimeTasks, activeRecurringTasks, taskLogMap, today) {
        oneTimeTasks.count { t -> t.status != "COMPLETED" && !AnalyticsEngine.isTaskOverdue(t, today) } +
            activeRecurringTasks.count { t ->
                AnalyticsEngine.isTaskScheduledOn(t, today) && !AnalyticsEngine.isTaskCompletedOnDate(t, today, taskLogMap)
            }
    }
    val overdueTasksCount = remember(oneTimeTasks, today) {
        oneTimeTasks.count { AnalyticsEngine.isTaskOverdue(it, today) }
    }

    val totalScheduledCombined = totalScheduledHabits + recurringScheduledTotal + oneTimeScheduledCount
    val totalCompletedCombined = totalCompletedHabits + completedTasksCount
    val totalMissedCombined = totalMissedHabits + recurringMissedTotal
    val overallConsistency = if (totalScheduledCombined == 0) 0 else {
        ((totalCompletedCombined.toFloat() / totalScheduledCombined.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
    }

    val trendDays = remember(selectedTab, today) {
        val count = when (selectedTab) {
            "WEEKLY" -> 7
            "MONTHLY" -> 30
            "YEARLY" -> 12 // 12 months
            else -> 7
        }
        if (selectedTab == "YEARLY") emptyList()
        else ((count - 1) downTo 0).map { today.minusDays(it.toLong()) }
    }

    val dailySummaries = remember(trendDays, today, habits, habitLogs, tasks, taskLogs, routines, routineLogs) {
        trendDays.map { d ->
            AnalyticsEngine.summarizeDay(d, today, habits, habitLogs, tasks, routines, routineLogs, taskLogs)
        }
    }

    val totalFocusMinutes = remember(timerSessions) { timerSessions.sumOf { it.durationSeconds } / 60 }
    val heatmapColors = remember(today, habits, habitLogs, tasks, taskLogs) {
        val startHeat = today.minusDays(69)
        (0 until 70).map { idx ->
            val d = startHeat.plusDays(idx.toLong())
            if (d.isAfter(today)) DayFormColors.WarmIvory
            else {
                val sum = AnalyticsEngine.summarizeDay(d, today, habits, habitLogs, tasks, emptyList(), emptyList(), taskLogs)
                when {
                    sum.totalScheduled == 0 -> DayFormColors.PaperCream
                    sum.completionPercentage >= 80 -> DayFormColors.ForestGreen
                    sum.completionPercentage >= 50 -> DayFormColors.Teal
                    sum.completionPercentage > 0 -> DayFormColors.MustardYellow
                    sum.missedCount > 0 -> DayFormColors.LightRose
                    else -> DayFormColors.PaperCream
                }
            }
        }
    }

    EditorialBackdrop(
        topAccent = DayFormColors.DeepBurgundy,
        secondaryAccent = DayFormColors.Teal,
        tertiaryAccent = DayFormColors.MustardYellow
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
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
                        Text("GENUINE INSIGHTS", style = MaterialTheme.typography.labelSmall, color = accent)
                        Text("Analytics", style = MaterialTheme.typography.headlineLarge)
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("OVERVIEW" to "Overview", "WEEKLY" to "Weekly", "MONTHLY" to "Monthly", "YEARLY" to "Yearly").forEach { (k, lbl) ->
                        FilterChip(
                            selected = selectedTab == k,
                            onClick = { selectedTab = k },
                            label = { Text(lbl) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accent,
                                selectedLabelColor = DayFormColors.readableOn(accent)
                            )
                        )
                    }
                }
            }

            // Top KPI Cards (strictly genuine, 0 when empty)
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    EditorialCard(modifier = Modifier.weight(1f), containerColor = DayFormColors.SoftYellow, borderColor = DayFormColors.MustardYellow) {
                        Text("$overallConsistency%", style = MaterialTheme.typography.headlineLarge)
                        Text("Consistency", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                    }
                    EditorialCard(modifier = Modifier.weight(1f), containerColor = DayFormColors.PaleMint, borderColor = DayFormColors.ForestGreen) {
                        Text("$completedTasksCount", style = MaterialTheme.typography.headlineLarge, color = DayFormColors.ForestGreen)
                        Text("Tasks Done", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                    }
                    EditorialCard(modifier = Modifier.weight(1f), containerColor = DayFormColors.PaleLavender, borderColor = DayFormColors.Lavender) {
                        Text("${bestStreakOverall}d", style = MaterialTheme.typography.headlineLarge, color = DayFormColors.DeepBurgundy)
                        Text("Best Streak", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                    }
                }
            }

            // Trend Line Chart
            item {
                EditorialCard(containerColor = DayFormColors.WarmIvory, shadowTint = DayFormColors.Teal) {
                    Text(
                        if (selectedTab == "YEARLY") "MONTHLY COMPLETION TREND (${today.year})" else "PRODUCTIVITY TREND",
                        style = MaterialTheme.typography.labelMedium,
                        color = DayFormColors.Teal
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    val points: List<Float> = if (selectedTab == "YEARLY") {
                        (1..12).map { monthIdx ->
                            val ym = YearMonth.of(today.year, monthIdx)
                            if (ym.atDay(1).isAfter(today)) 0f
                            else {
                                val daysInMonth = (1..ym.lengthOfMonth()).map { ym.atDay(it) }.filter { !it.isAfter(today) }
                                if (daysInMonth.isEmpty()) 0f
                                else daysInMonth.map {
                                    AnalyticsEngine.summarizeDay(it, today, habits, habitLogs, tasks, routines, routineLogs, taskLogs).completionPercentage / 100f
                                }.average().toFloat()
                            }
                        }
                    } else {
                        dailySummaries.map { it.completionPercentage / 100f }
                    }

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                    ) {
                        val w = size.width
                        val h = size.height
                        // horizontal reference lines
                        listOf(0.25f, 0.5f, 0.75f, 1f).forEach { frac ->
                            val y = h - h * frac
                            drawLine(
                                color = DayFormColors.Hairline,
                                start = Offset(0f, y),
                                end = Offset(w, y),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                        if (points.isNotEmpty()) {
                            val stepX = if (points.size <= 1) w else w / (points.size - 1)
                            val linePath = Path()
                            points.forEachIndexed { idx, value ->
                                val x = idx * stepX
                                val y = h - (h * value.coerceIn(0f, 1f))
                                if (idx == 0) linePath.moveTo(x, y) else linePath.lineTo(x, y)
                            }
                            drawPath(linePath, color = accent, style = Stroke(width = 3.dp.toPx()))
                            points.forEachIndexed { idx, value ->
                                val x = idx * stepX
                                val y = h - (h * value.coerceIn(0f, 1f))
                                drawCircle(color = DayFormColors.MustardYellow, radius = 4.5.dp.toPx(), center = Offset(x, y))
                                drawCircle(color = accent, radius = 2.5.dp.toPx(), center = Offset(x, y))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (totalScheduledCombined == 0 && totalCompletedCombined == 0 && totalFocusMinutes == 0) {
                            "No recorded activity yet. Complete habits, tasks, or timer sessions to populate your genuine trend."
                        } else {
                            "Done: $totalCompletedCombined/$totalScheduledCombined • Missed: $totalMissedCombined • Focus: ${totalFocusMinutes}m"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = DayFormColors.TextSecondary
                    )
                }
            }

            // Task Breakdown Bar
            item {
                EditorialCard(containerColor = DayFormColors.SoftPeach, borderColor = DayFormColors.BurntOrange) {
                    Text("TASK BREAKDOWN", style = MaterialTheme.typography.labelMedium, color = DayFormColors.DeepBurgundy)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        EditorialTag(text = "$completedTasksCount Completed", accentColor = DayFormColors.ForestGreen)
                        EditorialTag(text = "$pendingTasksCount Pending", accentColor = DayFormColors.MustardYellow)
                        EditorialTag(text = "$overdueTasksCount Overdue", accentColor = DayFormColors.CherryRed)
                    }
                }
            }

            // Recurring Tasks Statistics
            item {
                EditorialSectionHeader(
                    eyebrow = "DAILY RECURRING TASKS",
                    title = "Recurring Task Breakdown",
                    accentColor = DayFormColors.BurntOrange
                )
            }

            if (allRecurringTaskStats.isEmpty()) {
                item {
                    EditorialEmptyState(
                        title = "No recurring tasks yet",
                        subtitle = "Create daily or weekly recurring tasks (like meals or reviews) to track daily completion.",
                        accentColor = DayFormColors.BurntOrange
                    )
                }
            } else {
                items(allRecurringTaskStats, key = { "rec_${it.first.id}" }) { (task, stats) ->
                    EditorialCard(containerColor = DayFormColors.SoftPeach.copy(alpha = 0.65f), borderColor = DayFormColors.BurntOrange.copy(alpha = 0.45f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(task.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Done ${stats.completedCount}/${stats.scheduledCount} scheduled • Missed ${stats.missedCount}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DayFormColors.TextSecondary
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                EditorialTag(text = "${(stats.completionRate * 100).roundToInt()}%", accentColor = DayFormColors.BurntOrange)
                                Text(
                                    "Streak ${stats.currentStreak}d (Best ${stats.bestStreak}d)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DayFormColors.TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // 12-week Calendar Heatmap
            item {
                EditorialCard(containerColor = DayFormColors.WarmIvory, shadowTint = DayFormColors.ForestGreen) {
                    Text("ACTIVITY HEATMAP (LAST 10 WEEKS)", style = MaterialTheme.typography.labelMedium, color = DayFormColors.ForestGreen)
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (row in 0 until 7) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                for (col in 0 until 10) {
                                    val color = heatmapColors[col * 7 + row]
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(18.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(color)
                                            .border(0.8.dp, DayFormColors.Hairline, RoundedCornerShape(4.dp))
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Habit-specific Statistics
            item {
                EditorialSectionHeader(
                    eyebrow = "PER-HABIT CONSISTENCY",
                    title = "Habit Breakdown",
                    accentColor = DayFormColors.Lavender
                )
            }

            if (allHabitStats.isEmpty()) {
                item {
                    EditorialEmptyState(
                        title = "No habit records yet",
                        subtitle = "Analytics never fabricate streaks or completions. Add and track habits to see genuine numbers.",
                        accentColor = DayFormColors.Lavender
                    )
                }
            } else {
                items(allHabitStats, key = { it.first.id }) { (habit, stats) ->
                    val pair = DayFormColors.accentByKey(habit.colorKey)
                    EditorialCard(containerColor = pair.surface, borderColor = pair.accent.copy(alpha = 0.45f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(habit.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Done ${stats.completedCount}/${stats.scheduledCount} scheduled • Missed ${stats.missedCount}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DayFormColors.TextSecondary
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                EditorialTag(text = "${(stats.completionRate * 100).roundToInt()}%", accentColor = pair.accent)
                                Text(
                                    "Streak ${stats.currentStreak}d (Best ${stats.bestStreak}d)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DayFormColors.TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            item(key = "analytics_dev_footer") {
                EditorialDeveloperFooter()
            }
        }
    }
}
