package com.dayform.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dayform.app.data.local.AcademicClassSlotEntity
import com.dayform.app.data.local.AcademicExceptionEntity
import com.dayform.app.data.local.AcademicImportantDateEntity
import com.dayform.app.data.local.AcademicSemesterEntity
import com.dayform.app.data.local.CategoryEntity
import com.dayform.app.data.local.HabitEntity
import com.dayform.app.data.local.HabitLogEntity
import com.dayform.app.data.local.JournalEntryEntity
import com.dayform.app.data.local.RoutineEntity
import com.dayform.app.data.local.RoutineLogEntity
import com.dayform.app.data.local.RoutineStepEntity
import com.dayform.app.data.local.TaskEntity
import com.dayform.app.data.local.TaskLogEntity
import com.dayform.app.data.local.TimetableVersionEntity
import com.dayform.app.data.preferences.UserPreferences
import com.dayform.app.domain.AnalyticsEngine
import com.dayform.app.domain.DayFormClock
import com.dayform.app.ui.components.EditorialBackdrop
import com.dayform.app.ui.components.EditorialCard
import com.dayform.app.ui.components.EditorialCircularProgress
import com.dayform.app.ui.components.EditorialDeveloperFooter
import com.dayform.app.ui.components.EditorialEmptyState
import com.dayform.app.ui.components.EditorialIcons
import com.dayform.app.ui.components.EditorialSectionHeader
import com.dayform.app.ui.components.EditorialTag
import com.dayform.app.ui.theme.DayFormColors
import com.dayform.app.ui.theme.LocalDayFormTokens
import com.dayform.app.ui.theme.PlayfairDisplayFamily
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    selectedDate: LocalDate,
    today: LocalDate,
    prefs: UserPreferences,
    categories: List<CategoryEntity>,
    habits: List<HabitEntity>,
    habitLogs: List<HabitLogEntity>,
    tasks: List<TaskEntity>,
    taskLogs: List<TaskLogEntity>,
    routines: List<RoutineEntity>,
    routineSteps: List<RoutineStepEntity>,
    routineLogs: List<RoutineLogEntity>,
    journalEntries: List<JournalEntryEntity>,
    semesters: List<AcademicSemesterEntity>,
    timetableVersions: List<TimetableVersionEntity>,
    classSlots: List<AcademicClassSlotEntity>,
    academicExceptions: List<AcademicExceptionEntity>,
    importantDates: List<AcademicImportantDateEntity>,
    onSelectDate: (LocalDate) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenJourney: () -> Unit,
    onOpenAcademic: () -> Unit,
    onOpenHabitDetail: (Long) -> Unit,
    onToggleHabit: (HabitEntity, LocalDate) -> Unit,
    onIncrementHabit: (HabitEntity, Float, LocalDate) -> Unit,
    onToggleTask: (TaskEntity, LocalDate) -> Unit,
    onOpenTaskEdit: (Long?) -> Unit,
    onOpenAddHabit: () -> Unit,
    onOpenAddTask: (Boolean) -> Unit
) {
    val accent = LocalDayFormTokens.current.primaryAccent
    val categoryMap = remember(categories) { categories.associateBy { it.id } }
    val selectedIso = remember(selectedDate) { DayFormClock.formatIso(selectedDate) }
    val isFuture = selectedDate.isAfter(today)

    var showAddSheet by remember { mutableStateOf(false) }
    var showSearchDialog by remember { mutableStateOf(false) }

    val dayHabits = remember(habits, selectedDate) {
        habits.filter { !it.isArchived && AnalyticsEngine.isHabitScheduledOn(it, selectedDate) }
    }
    val habitLogMap = remember(habitLogs, selectedIso) {
        habitLogs.filter { it.date == selectedIso }.associateBy { it.habitId }
    }

    val dayOneTimeTasks = remember(tasks, selectedDate) {
        tasks.filter { !it.isRecurring && AnalyticsEngine.isTaskScheduledOn(it, selectedDate) }
    }
    val dayRecurringTasks = remember(tasks, selectedDate) {
        tasks.filter { it.isRecurring && AnalyticsEngine.isTaskScheduledOn(it, selectedDate) }
    }
    val taskLogMap = remember(taskLogs) {
        taskLogs.associateBy { it.taskId to it.date }
    }

    val activeSem = remember(semesters) { semesters.firstOrNull { it.isActive } }
    val activeVer = remember(timetableVersions, activeSem) {
        activeSem?.let { sem -> timetableVersions.firstOrNull { it.semesterId == sem.id && it.isActive } }
    }
    val activeImportantDate = remember(importantDates, selectedIso) {
        importantDates.firstOrNull { selectedIso in it.startDateIso..it.endDateIso }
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

    val daySummary = remember(selectedDate, today, habits, habitLogs, tasks, taskLogs) {
        AnalyticsEngine.summarizeDay(selectedDate, today, habits, habitLogs, tasks, emptyList(), emptyList(), taskLogs)
    }

    val weekDays = remember(selectedDate, prefs.weekStartDay) {
        val startDow = DayOfWeek.of(prefs.weekStartDay.coerceIn(1, 7))
        var start = selectedDate
        while (start.dayOfWeek != startDow) {
            start = start.minusDays(1)
        }
        (0..6).map { start.plusDays(it.toLong()) }
    }

    val greeting = remember {
        DayFormClock.greetingForHour(DayFormClock.nowKolkata().hour)
    }
    val journeyDay = remember(selectedDate) { DayFormClock.journeyDayNumber(selectedDate) }
    val daysLeftTo2027 = remember(selectedDate) { DayFormClock.daysUntil2027(selectedDate) }

    EditorialBackdrop(
        topAccent = accent,
        secondaryAccent = DayFormColors.MustardYellow,
        tertiaryAccent = DayFormColors.Lavender
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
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
                                    Icon(Icons.Rounded.Menu, contentDescription = "Menu", tint = DayFormColors.TextPrimary)
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = greeting.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent
                                )
                                Text(
                                    text = "Hello Nithesh",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = DayFormColors.TextPrimary
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconButton(onClick = { showSearchDialog = true }) {
                                Icon(Icons.Rounded.Search, contentDescription = "Search", tint = DayFormColors.TextPrimary)
                            }
                            IconButton(onClick = onOpenCalendar) {
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = "Calendar", tint = DayFormColors.TextPrimary)
                            }
                            Surface(
                                onClick = { showAddSheet = true },
                                shape = CircleShape,
                                color = accent,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.Add,
                                        contentDescription = "Quick Add",
                                        tint = DayFormColors.readableOn(accent),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Editorial Date Hero Card
                item {
                    EditorialCard(
                        containerColor = DayFormColors.PaperCream,
                        borderColor = accent.copy(alpha = 0.35f),
                        shadowTint = DayFormColors.MustardYellow,
                        contentPadding = PaddingValues(18.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            // Subtle architectural horizon art on right
                            Canvas(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(width = 140.dp, height = 74.dp)
                            ) {
                                val w = size.width
                                val h = size.height
                                drawCircle(
                                    color = DayFormColors.SoftPeach,
                                    radius = h * 0.6f,
                                    center = Offset(w * 0.72f, h * 0.48f)
                                )
                                val arch = Path().apply {
                                    moveTo(w * 0.25f, h)
                                    lineTo(w * 0.25f, h * 0.55f)
                                    lineTo(w * 0.42f, h * 0.38f)
                                    lineTo(w * 0.58f, h * 0.55f)
                                    lineTo(w * 0.58f, h)
                                    close()
                                }
                                drawPath(arch, color = DayFormColors.DustyRose.copy(alpha = 0.45f))
                                drawRect(
                                    color = DayFormColors.Teal.copy(alpha = 0.28f),
                                    topLeft = Offset(w * 0.62f, h * 0.42f),
                                    size = Size(w * 0.32f, h * 0.58f)
                                )
                            }

                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = selectedDate.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = DayFormColors.TextSecondary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text(
                                            text = String.format("%02d", selectedDate.dayOfMonth),
                                            style = MaterialTheme.typography.displayLarge.copy(
                                                fontFamily = PlayfairDisplayFamily,
                                                fontSize = 54.sp
                                            ),
                                            color = DayFormColors.TextPrimary
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.padding(bottom = 8.dp)) {
                                            Text(
                                                text = selectedDate.month.getDisplayName(TextStyle.SHORT, Locale.getDefault()).uppercase(),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = accent
                                            )
                                            Text(
                                                text = selectedDate.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault()),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = DayFormColors.TextSecondary
                                            )
                                        }
                                    }

                                    Surface(
                                        onClick = onOpenJourney,
                                        shape = RoundedCornerShape(12.dp),
                                        color = DayFormColors.SoftYellow,
                                        border = BorderStroke(1.2.dp, DayFormColors.MustardYellow)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalAlignment = Alignment.End
                                        ) {
                                            Text(
                                                text = when {
                                                    journeyDay != null -> "Day ${String.format("%02d", journeyDay)} ★"
                                                    daysLeftTo2027 > 0 -> "$daysLeftTo2027 Day${if (daysLeftTo2027 == 1L) "" else "s"} to 2027"
                                                    else -> "2027 Journey"
                                                },
                                                style = MaterialTheme.typography.labelLarge,
                                                color = DayFormColors.TextPrimary
                                            )
                                            Text(
                                                text = if (journeyDay != null) "Your 2027 Journey" else "Prepare for Jan 1",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = DayFormColors.TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 7-day horizontal calendar strip
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        weekDays.forEach { day ->
                            val isSelected = day == selectedDate
                            val isCurrentToday = day == today
                            val dayScheduledCount = remember(day, habits, tasks, routines) {
                                habits.count { !it.isArchived && AnalyticsEngine.isHabitScheduledOn(it, day) } +
                                    tasks.count { AnalyticsEngine.isTaskScheduledOn(it, day) } +
                                    routines.count { !it.isArchived && AnalyticsEngine.isRoutineScheduledOn(it, day) }
                            }
                            Surface(
                                onClick = { onSelectDate(day) },
                                shape = RoundedCornerShape(14.dp),
                                color = when {
                                    isSelected -> accent
                                    isCurrentToday -> DayFormColors.SoftYellow
                                    else -> DayFormColors.WarmIvory
                                },
                                border = BorderStroke(
                                    width = if (isSelected || isCurrentToday) 1.5.dp else 1.dp,
                                    color = if (isSelected) accent else DayFormColors.Hairline
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = day.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(3),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) DayFormColors.readableOn(accent).copy(alpha = 0.85f) else DayFormColors.TextSecondary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = day.dayOfMonth.toString(),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isSelected) DayFormColors.readableOn(accent) else DayFormColors.TextPrimary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    dayScheduledCount == 0 -> Color.Transparent
                                                    isSelected -> DayFormColors.MustardYellow
                                                    else -> DayFormColors.Teal
                                                }
                                            )
                                    )
                                }
                            }
                        }
                    }
                }

                // Daily Progress Card
                item {
                    val remaining = (daySummary.totalScheduled - daySummary.completedCount).coerceAtLeast(0)
                    EditorialCard(
                        containerColor = DayFormColors.PaleLavender.copy(alpha = 0.72f),
                        borderColor = DayFormColors.Lavender,
                        shadowTint = DayFormColors.Lavender,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isFuture) "PLANNED OVERVIEW" else "TODAY'S PROGRESS",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DayFormColors.DeepBurgundy
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (isFuture) "Upcoming Schedule" else "${daySummary.completionPercentage}% Completed",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = DayFormColors.TextPrimary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    EditorialTag(
                                        text = "${daySummary.completedCount} Done",
                                        accentColor = DayFormColors.ForestGreen
                                    )
                                    EditorialTag(
                                        text = "$remaining Left",
                                        accentColor = DayFormColors.BurntOrange
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { daySummary.completionPercentage / 100f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = DayFormColors.ForestGreen,
                                    trackColor = DayFormColors.WarmIvory
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            EditorialCircularProgress(
                                progress = daySummary.completionPercentage / 100f,
                                primaryColor = accent,
                                secondaryRingColor = DayFormColors.MustardYellow,
                                centerTitle = "${daySummary.completionPercentage}%",
                                centerSubtitle = "${daySummary.completedCount}/${daySummary.totalScheduled}",
                                modifier = Modifier.size(92.dp)
                            )
                        }
                    }
                }

                // VIT Academic Classes Section (always visible if semester exists or quick link)
                item {
                    EditorialSectionHeader(
                        eyebrow = "VIT ACADEMIC PLANNER",
                        title = "Classes Today",
                        accentColor = DayFormColors.CobaltBlue,
                        actionLabel = "Timetable",
                        onAction = onOpenAcademic
                    )
                }

                if (activeImportantDate != null) {
                    item {
                        EditorialCard(
                            containerColor = DayFormColors.SoftYellow,
                            borderColor = DayFormColors.MustardYellow,
                            onClick = onOpenAcademic
                        ) {
                            Text(
                                text = "${activeImportantDate.tag.uppercase()} • ${activeImportantDate.dateLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = DayFormColors.DeepBurgundy
                            )
                            Text(
                                text = activeImportantDate.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = DayFormColors.TextPrimary
                            )
                        }
                    }
                }

                if (isNoClassDay) {
                    item {
                        EditorialCard(
                            containerColor = DayFormColors.PaleMint,
                            borderColor = DayFormColors.ForestGreen
                        ) {
                            Text(
                                text = if (activeImportantDate?.tag == "Exam") "No Regular Classes (Exam Period)" else "No Regular Classes Today",
                                style = MaterialTheme.typography.titleMedium,
                                color = DayFormColors.TextPrimary
                            )
                            Text(
                                text = activeImportantDate?.title ?: "Scheduled break.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DayFormColors.TextSecondary
                            )
                        }
                    }
                }

                if (dayClasses.isEmpty() && !isNoClassDay) {
                    item {
                        EditorialEmptyState(
                            title = if (activeSem == null) "No timetable imported yet" else "No classes scheduled",
                            subtitle = if (activeSem == null) {
                                "Open VIT Academic Planner to view your timetable and important dates."
                            } else {
                                "Enjoy your free day or plan focused study sessions."
                            },
                            accentColor = DayFormColors.CobaltBlue,
                            actionLabel = "Open Planner",
                            onAction = onOpenAcademic
                        )
                    }
                } else if (dayClasses.isNotEmpty()) {
                    items(dayClasses, key = { "class_${it.id}_${it.startTime}" }) { slot ->
                        val pair = DayFormColors.accentByKey(slot.colorKey)
                        EditorialCard(
                            containerColor = pair.surface,
                            borderColor = pair.accent.copy(alpha = 0.4f),
                            onClick = onOpenAcademic
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(pair.accent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.School,
                                        contentDescription = null,
                                        tint = pair.onAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${slot.courseCode} • ${slot.courseTitle}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = DayFormColors.TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${DayFormClock.formatTime(slot.startTime, prefs.use24HourFormat)} – ${DayFormClock.formatTime(slot.endTime, prefs.use24HourFormat)}" +
                                            if (slot.roomNumber.isNotBlank()) " • ${slot.roomNumber}" else "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DayFormColors.TextSecondary
                                    )
                                }
                                if (slot.slotCode.isNotBlank()) {
                                    EditorialTag(text = slot.slotCode, accentColor = pair.accent)
                                }
                            }
                        }
                    }
                }

                // Habits Section
                item {
                    EditorialSectionHeader(
                        eyebrow = "DAILY RITUALS",
                        title = "Habits",
                        accentColor = DayFormColors.ForestGreen,
                        actionLabel = "+ Habit",
                        onAction = onOpenAddHabit
                    )
                }

                if (dayHabits.isEmpty()) {
                    item {
                        EditorialEmptyState(
                            title = "No habits scheduled",
                            subtitle = "Create positive or negative habits with daily, weekly, or custom schedules.",
                            accentColor = DayFormColors.ForestGreen,
                            actionLabel = "Add Habit",
                            onAction = onOpenAddHabit
                        )
                    }
                } else {
                    items(dayHabits, key = { "today_habit_${it.id}" }) { habit ->
                        val log = habitLogMap[habit.id]
                        val completed = log?.isCompleted == true
                        val pair = DayFormColors.accentByKey(habit.colorKey)
                        val categoryName = habit.categoryId?.let { categoryMap[it]?.name } ?: "Habit"
                        val reminders = AnalyticsEngine.parseStringList(habit.remindersJson)

                        EditorialCard(
                            containerColor = if (completed) pair.surface else DayFormColors.WarmIvory,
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
                                    color = pair.surface,
                                    border = BorderStroke(1.dp, pair.accent.copy(alpha = 0.4f)),
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = EditorialIcons.byKey(habit.iconKey),
                                            contentDescription = null,
                                            tint = pair.accent,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = habit.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = DayFormColors.TextPrimary
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = categoryName,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = pair.accent
                                        )
                                        if (habit.goalType != "YES_NO") {
                                            val curr = log?.value ?: 0f
                                            Text(
                                                text = "• ${formatNumber(curr)}/${formatNumber(habit.targetValue)} ${habit.unit}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = DayFormColors.TextSecondary
                                            )
                                        }
                                        if (reminders.isNotEmpty()) {
                                            Icon(
                                                Icons.Rounded.NotificationsActive,
                                                contentDescription = null,
                                                tint = DayFormColors.TextMuted,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = DayFormClock.formatTime(reminders.first(), prefs.use24HourFormat),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = DayFormColors.TextMuted
                                            )
                                        }
                                    }
                                }
                                if (!isFuture) {
                                    if (habit.goalType != "YES_NO") {
                                        Surface(
                                            onClick = { onIncrementHabit(habit, 1f, selectedDate) },
                                            shape = RoundedCornerShape(10.dp),
                                            color = pair.surface,
                                            border = BorderStroke(1.dp, pair.accent)
                                        ) {
                                            Text(
                                                text = "+1",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = pair.accent,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                    }
                                    CompletionCircleButton(
                                        completed = completed,
                                        accent = pair.accent,
                                        onClick = { onToggleHabit(habit, selectedDate) }
                                    )
                                } else {
                                    EditorialTag(text = "Upcoming", accentColor = DayFormColors.TextMuted)
                                }
                            }
                        }
                    }
                }

                // One-Time Tasks Section
                item {
                    EditorialSectionHeader(
                        eyebrow = "ACTION LIST",
                        title = "Tasks",
                        accentColor = DayFormColors.DeepBurgundy,
                        actionLabel = "+ Task",
                        onAction = { onOpenAddTask(false) }
                    )
                }

                if (dayOneTimeTasks.isEmpty()) {
                    item {
                        EditorialEmptyState(
                            title = "No tasks due on this date",
                            subtitle = "Add a task with priority, subtasks, and reminders.",
                            accentColor = DayFormColors.DeepBurgundy,
                            actionLabel = "Add Task",
                            onAction = { onOpenAddTask(false) }
                        )
                    }
                } else {
                    items(dayOneTimeTasks, key = { "today_task_${it.id}" }) { task ->
                        TodayTaskRow(
                            task = task,
                            completed = AnalyticsEngine.isTaskCompletedOnDate(task, selectedDate, taskLogMap),
                            isFuture = isFuture,
                            category = task.categoryId?.let { categoryMap[it] },
                            use24Hour = prefs.use24HourFormat,
                            onToggle = { onToggleTask(task, selectedDate) },
                            onClick = { onOpenTaskEdit(task.id) }
                        )
                    }
                }

                // Recurring Tasks Section
                item {
                    EditorialSectionHeader(
                        eyebrow = "REPEATING CADENCE",
                        title = "Recurring Tasks",
                        accentColor = DayFormColors.BurntOrange,
                        actionLabel = "+ Recurring",
                        onAction = { onOpenAddTask(true) }
                    )
                }

                if (dayRecurringTasks.isEmpty()) {
                    item {
                        EditorialEmptyState(
                            title = "No recurring tasks today",
                            subtitle = "Set up daily meals, chores, bills, or study reviews.",
                            accentColor = DayFormColors.BurntOrange,
                            actionLabel = "Add Recurring Task",
                            onAction = { onOpenAddTask(true) }
                        )
                    }
                } else {
                    items(dayRecurringTasks, key = { "today_rtask_${it.id}" }) { task ->
                        TodayTaskRow(
                            task = task,
                            completed = AnalyticsEngine.isTaskCompletedOnDate(task, selectedDate, taskLogMap),
                            isFuture = isFuture,
                            category = task.categoryId?.let { categoryMap[it] },
                            use24Hour = prefs.use24HourFormat,
                            onToggle = { onToggleTask(task, selectedDate) },
                            onClick = { onOpenTaskEdit(task.id) }
                        )
                    }
                }

                item(key = "today_dev_footer") {
                    EditorialDeveloperFooter()
                }
            }

            // Floating Add Button
            FloatingActionButton(
                onClick = { showAddSheet = true },
                containerColor = accent,
                contentColor = DayFormColors.readableOn(accent),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(18.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add activity")
            }
        }
    }

    if (showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            containerColor = DayFormColors.WarmIvory
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Shape Your Day",
                    style = MaterialTheme.typography.headlineMedium,
                    color = DayFormColors.TextPrimary
                )
                Text(
                    text = "Choose what to add to your planner",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DayFormColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))

                QuickAddSheetOption(
                    title = "Add Habit",
                    subtitle = "Daily, weekly, monthly, or custom goal",
                    icon = Icons.Rounded.AutoAwesome,
                    accent = DayFormColors.ForestGreen,
                    surface = DayFormColors.PaleMint
                ) {
                    showAddSheet = false
                    onOpenAddHabit()
                }
                QuickAddSheetOption(
                    title = "Add Task",
                    subtitle = "One-time action with priority & subtasks",
                    icon = Icons.Rounded.TaskAlt,
                    accent = DayFormColors.DeepBurgundy,
                    surface = DayFormColors.LightRose
                ) {
                    showAddSheet = false
                    onOpenAddTask(false)
                }
                QuickAddSheetOption(
                    title = "Add Recurring Task",
                    subtitle = "Repeating schedule with reminders",
                    icon = Icons.Rounded.Repeat,
                    accent = DayFormColors.BurntOrange,
                    surface = DayFormColors.SoftPeach
                ) {
                    showAddSheet = false
                    onOpenAddTask(true)
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }

    if (showSearchDialog) {
        TodaySearchDialog(
            habits = habits,
            tasks = tasks,
            journalEntries = journalEntries,
            onDismiss = { showSearchDialog = false },
            onSelectHabit = {
                showSearchDialog = false
                onOpenHabitDetail(it.id)
            },
            onSelectTask = {
                showSearchDialog = false
                onOpenTaskEdit(it.id)
            }
        )
    }
}

@Composable
private fun TodayTaskRow(
    task: TaskEntity,
    completed: Boolean,
    isFuture: Boolean,
    category: CategoryEntity?,
    use24Hour: Boolean,
    onToggle: () -> Unit,
    onClick: () -> Unit
) {
    val priorityColor = when (task.priority) {
        "URGENT" -> DayFormColors.CherryRed
        "HIGH" -> DayFormColors.BurntOrange
        "MEDIUM" -> DayFormColors.MustardYellow
        else -> DayFormColors.CobaltBlue
    }
    val reminders = AnalyticsEngine.parseStringList(task.remindersJson)

    EditorialCard(
        containerColor = if (completed && !isFuture) DayFormColors.PaleMint.copy(alpha = 0.55f) else DayFormColors.WarmIvory,
        borderColor = priorityColor.copy(alpha = 0.4f),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!isFuture || !task.isRecurring) {
                CompletionCircleButton(
                    completed = completed && !isFuture,
                    accent = priorityColor,
                    onClick = onToggle
                )
            } else {
                EditorialTag(text = "Upcoming", accentColor = DayFormColors.TextMuted)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        textDecoration = if (completed && !isFuture) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = if (completed && !isFuture) DayFormColors.TextSecondary else DayFormColors.TextPrimary
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (category != null) {
                        Text(
                            text = category.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = DayFormColors.accentByKey(category.colorKey).accent
                        )
                    }
                    if (!task.dueTime.isNullOrBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = DayFormColors.TextMuted, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = DayFormClock.formatTime(task.dueTime, use24Hour),
                                style = MaterialTheme.typography.bodySmall,
                                color = DayFormColors.TextSecondary
                            )
                        }
                    }
                    if (reminders.isNotEmpty()) {
                        Icon(Icons.Rounded.Alarm, contentDescription = null, tint = DayFormColors.TextMuted, modifier = Modifier.size(13.dp))
                    }
                }
            }
            EditorialTag(
                text = task.priority.lowercase().replaceFirstChar { it.uppercase() },
                accentColor = priorityColor
            )
        }
    }
}

@Composable
fun CompletionCircleButton(
    completed: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(if (completed) accent else Color.Transparent, label = "checkBg")
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = bg,
        border = BorderStroke(2.dp, accent),
        modifier = Modifier.size(28.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (completed) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Completed",
                    tint = DayFormColors.readableOn(accent),
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickAddSheetOption(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    surface: Color,
    onClick: () -> Unit
) {
    EditorialCard(
        containerColor = surface,
        borderColor = accent.copy(alpha = 0.45f),
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = DayFormColors.readableOn(accent))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = DayFormColors.TextPrimary)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
            }
        }
    }
}

@Composable
private fun TodaySearchDialog(
    habits: List<HabitEntity>,
    tasks: List<TaskEntity>,
    journalEntries: List<JournalEntryEntity>,
    onDismiss: () -> Unit,
    onSelectHabit: (HabitEntity) -> Unit,
    onSelectTask: (TaskEntity) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val q = query.trim().lowercase()
    val matchedHabits = remember(habits, q) {
        if (q.isEmpty()) emptyList() else habits.filter { it.title.lowercase().contains(q) }
    }
    val matchedTasks = remember(tasks, q) {
        if (q.isEmpty()) emptyList() else tasks.filter { it.title.lowercase().contains(q) }
    }
    val matchedJournal = remember(journalEntries, q) {
        if (q.isEmpty()) emptyList() else journalEntries.filter {
            it.title.lowercase().contains(q) || it.notes.lowercase().contains(q)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DayFormColors.WarmIvory,
        title = {
            Text("Search Redemption", style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Habits, tasks, journal...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (q.isNotEmpty()) {
                    LazyColumn(modifier = Modifier.height(240.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(matchedHabits) { h ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectHabit(h) }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                EditorialTag(text = "Habit", accentColor = DayFormColors.ForestGreen)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(h.title, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                        items(matchedTasks) { t ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectTask(t) }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                EditorialTag(text = "Task", accentColor = DayFormColors.DeepBurgundy)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(t.title, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                        items(matchedJournal) { j ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                EditorialTag(text = j.date, accentColor = DayFormColors.Lavender)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(j.title.ifBlank { j.notes }, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        if (matchedHabits.isEmpty() && matchedTasks.isEmpty() && matchedJournal.isEmpty()) {
                            item {
                                Text("No matches found.", style = MaterialTheme.typography.bodyMedium, color = DayFormColors.TextSecondary)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

fun formatNumber(value: Float): String {
    return if (value % 1f == 0f) value.toInt().toString() else String.format("%.1f", value)
}
