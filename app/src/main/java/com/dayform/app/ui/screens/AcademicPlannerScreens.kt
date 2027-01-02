package com.dayform.app.ui.screens

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.dayform.app.academic.ExtractedClassDraft
import com.dayform.app.data.local.AcademicAttendanceEntity
import com.dayform.app.data.local.AcademicClassSlotEntity
import com.dayform.app.data.local.AcademicCourseEntity
import com.dayform.app.data.local.AcademicImportantDateEntity
import com.dayform.app.data.local.AcademicInternalItemEntity
import com.dayform.app.data.local.AcademicSemesterEntity
import com.dayform.app.data.local.AcademicSyllabusModuleEntity
import com.dayform.app.data.local.StudyPlanNoteEntity
import com.dayform.app.data.local.TimetableVersionEntity
import com.dayform.app.data.preferences.UserPreferences
import com.dayform.app.domain.AnalyticsEngine
import com.dayform.app.domain.DayFormClock
import com.dayform.app.ui.TimetableImportState
import com.dayform.app.ui.components.EditorialBackdrop
import com.dayform.app.ui.components.EditorialCard
import com.dayform.app.ui.components.EditorialDeveloperFooter
import com.dayform.app.ui.components.EditorialEmptyState
import com.dayform.app.ui.components.EditorialSectionHeader
import com.dayform.app.ui.components.EditorialTag
import com.dayform.app.ui.theme.DayFormColors
import com.dayform.app.ui.theme.LocalDayFormTokens
import java.time.LocalDate

private val weekdayShort = mapOf(
    1 to "Mon", 2 to "Tue", 3 to "Wed", 4 to "Thu", 5 to "Fri", 6 to "Sat"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VitAcademicPlannerScreen(
    today: LocalDate,
    prefs: UserPreferences,
    semesters: List<AcademicSemesterEntity>,
    versions: List<TimetableVersionEntity>,
    classSlots: List<AcademicClassSlotEntity>,
    attendanceRecords: List<AcademicAttendanceEntity>,
    studyNotes: List<StudyPlanNoteEntity>,
    importantDates: List<AcademicImportantDateEntity>,
    courses: List<AcademicCourseEntity>,
    syllabusModules: List<AcademicSyllabusModuleEntity>,
    internalItems: List<AcademicInternalItemEntity>,
    onOpenDrawer: () -> Unit,
    onSaveClassSlot: (AcademicClassSlotEntity) -> Unit,
    onRecordAttendance: (Long, LocalDate, String) -> Unit,
    onSaveStudyNote: (StudyPlanNoteEntity) -> Unit,
    onToggleImportantDate: (AcademicImportantDateEntity) -> Unit,
    onSaveImportantDate: (AcademicImportantDateEntity) -> Unit,
    onToggleSyllabusModule: (AcademicSyllabusModuleEntity) -> Unit,
    onToggleInternalItem: (AcademicInternalItemEntity) -> Unit,
    onUpdateInternalScore: (AcademicInternalItemEntity, Float?) -> Unit
) {
    val accent = LocalDayFormTokens.current.primaryAccent
    var selectedTab by remember { mutableStateOf("TIMETABLE") } // TIMETABLE, DATES, SYLLABUS, INTERNALS

    val activeSem = remember(semesters) { semesters.firstOrNull { it.isActive } }
    val semVersions = remember(versions, activeSem) {
        activeSem?.let { s -> versions.filter { it.semesterId == s.id } }.orEmpty()
    }
    val activeVer = remember(semVersions) { semVersions.firstOrNull { it.isActive } ?: semVersions.firstOrNull() }
    var selectedWeekday by remember(today) { mutableIntStateOf(today.dayOfWeek.value.coerceIn(1, 5)) }
    var attendanceMode by remember { mutableStateOf(false) }

    var showAddClassDialog by remember { mutableStateOf(false) }
    var showAddDateDialog by remember { mutableStateOf(false) }
    var studyPlanGap by remember { mutableStateOf<Pair<String, String>?>(null) }
    var dateTagFilter by remember { mutableStateOf("ALL") }
    var scoreEditTarget by remember { mutableStateOf<AcademicInternalItemEntity?>(null) }

    val expandedCourses = remember { mutableStateMapOf<String, Boolean>() }

    val activeSlots = remember(classSlots, activeSem, activeVer) {
        if (activeSem == null) emptyList()
        else classSlots.filter {
            it.semesterId == activeSem.id && (activeVer == null || it.versionId == activeVer.id)
        }
    }
    val weekdaySlots = remember(activeSlots, selectedWeekday) {
        activeSlots.filter { it.dayOfWeek == selectedWeekday }.sortedBy { it.startTime }
    }
    val freePeriods = remember(activeSlots, selectedWeekday) {
        AnalyticsEngine.detectFreePeriods(selectedWeekday, activeSlots)
    }
    val overallAttendancePct = remember(attendanceRecords) {
        AnalyticsEngine.attendancePercentage(attendanceRecords)
    }
    val courseMap = remember(courses) { courses.associateBy { it.courseCode } }
    val modulesByCourse = remember(syllabusModules) { syllabusModules.groupBy { it.courseCode } }
    val internalsByCourse = remember(internalItems) { internalItems.groupBy { it.courseCode } }

    val todayIso = remember(today) { DayFormClock.formatIso(today) }
    val activeOrNextDate = remember(importantDates, todayIso) {
        importantDates.firstOrNull { todayIso in it.startDateIso..it.endDateIso }
            ?: importantDates.firstOrNull { it.startDateIso >= todayIso }
    }

    EditorialBackdrop(
        topAccent = DayFormColors.CobaltBlue,
        secondaryAccent = DayFormColors.MustardYellow,
        tertiaryAccent = DayFormColors.DeepBurgundy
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
                            Text("VELLORE INSTITUTE OF TECHNOLOGY", style = MaterialTheme.typography.labelSmall, color = DayFormColors.CobaltBlue)
                            Text("VIT Academic Planner", style = MaterialTheme.typography.headlineLarge)
                        }
                    }
                }
            }

            // Editorial Semester Hero Banner
            item {
                EditorialCard(
                    containerColor = DayFormColors.PaleLavender,
                    borderColor = DayFormColors.CobaltBlue.copy(alpha = 0.4f),
                    shadowTint = DayFormColors.CobaltBlue
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Canvas(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(width = 110.dp, height = 60.dp)
                        ) {
                            val dome = Path().apply {
                                moveTo(0f, size.height)
                                lineTo(size.width * 0.2f, size.height * 0.45f)
                                lineTo(size.width * 0.5f, size.height * 0.15f)
                                lineTo(size.width * 0.8f, size.height * 0.45f)
                                lineTo(size.width, size.height)
                                close()
                            }
                            drawPath(dome, color = DayFormColors.CobaltBlue.copy(alpha = 0.18f))
                            drawCircle(color = DayFormColors.MustardYellow.copy(alpha = 0.35f), radius = 18.dp.toPx(), center = Offset(size.width * 0.82f, 18.dp.toPx()))
                        }
                        Column {
                            Text("24MIS0319 • WINTER SEMESTER 2026-27", style = MaterialTheme.typography.labelMedium, color = DayFormColors.CobaltBlue)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = activeSem?.name ?: "Winter Semester 2026-27",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = "${courses.size} Courses • ${activeSlots.size} Weekly Slots" +
                                    (overallAttendancePct?.let { " • Attendance: $it%" } ?: ""),
                                style = MaterialTheme.typography.bodySmall,
                                color = DayFormColors.TextSecondary
                            )
                            if (activeOrNextDate != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    onClick = { selectedTab = "DATES" },
                                    shape = RoundedCornerShape(10.dp),
                                    color = DayFormColors.SoftYellow,
                                    border = BorderStroke(1.dp, DayFormColors.MustardYellow)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.CalendarToday, contentDescription = null, tint = DayFormColors.DeepBurgundy, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "${activeOrNextDate.dateLabel}: ${activeOrNextDate.title}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DayFormColors.TextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4-Tab Selector
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "TIMETABLE" to "Timetable",
                        "DATES" to "Important Dates",
                        "SYLLABUS" to "Courses & Syllabus",
                        "INTERNALS" to "Internals"
                    ).forEach { (key, label) ->
                        FilterChip(
                            selected = selectedTab == key,
                            onClick = { selectedTab = key },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DayFormColors.CobaltBlue,
                                selectedLabelColor = DayFormColors.WarmIvory
                            )
                        )
                    }
                }
            }

            when (selectedTab) {
                "TIMETABLE" -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                (1..5).forEach { dow ->
                                    val picked = selectedWeekday == dow
                                    Surface(
                                        onClick = { selectedWeekday = dow },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (picked) DayFormColors.CobaltBlue else DayFormColors.PaperCream,
                                        border = BorderStroke(1.dp, if (picked) DayFormColors.CobaltBlue else DayFormColors.Hairline)
                                    ) {
                                        Text(
                                            weekdayShort[dow].orEmpty(),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (picked) DayFormColors.WarmIvory else DayFormColors.TextPrimary,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                            if (activeSem != null && activeVer != null) {
                                IconButton(onClick = { showAddClassDialog = true }) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Add Class")
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Optional Attendance Tracking", style = MaterialTheme.typography.titleSmall)
                            Switch(checked = attendanceMode, onCheckedChange = { attendanceMode = it })
                        }
                    }

                    item {
                        EditorialSectionHeader(
                            eyebrow = "WEEKLY TIMETABLE",
                            title = "${weekdayShort[selectedWeekday]} Classes",
                            accentColor = DayFormColors.CobaltBlue
                        )
                    }

                    if (weekdaySlots.isEmpty()) {
                        item {
                            EditorialEmptyState(
                                title = "No classes on ${weekdayShort[selectedWeekday]}",
                                subtitle = "Use free windows below to plan study blocks.",
                                accentColor = DayFormColors.CobaltBlue
                            )
                        }
                    } else {
                        items(weekdaySlots, key = { it.id }) { slot ->
                            val pair = DayFormColors.accentByKey(slot.colorKey)
                            val slotPct = AnalyticsEngine.attendancePercentage(attendanceRecords, slot.id)
                            val course = courseMap[slot.courseCode]

                            EditorialCard(
                                containerColor = pair.surface,
                                borderColor = pair.accent.copy(alpha = 0.45f),
                                shadowTint = pair.accent
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${slot.courseCode} • ${slot.courseTitle}", style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            "${DayFormClock.formatTime(slot.startTime, prefs.use24HourFormat)} – ${DayFormClock.formatTime(slot.endTime, prefs.use24HourFormat)}" +
                                                (if (slot.roomNumber.isNotBlank()) " • ${slot.roomNumber}" else "") +
                                                (if (slot.slotCode.isNotBlank()) " • ${slot.slotCode}" else ""),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = DayFormColors.TextSecondary
                                        )
                                        if (course != null) {
                                            Text(
                                                "Faculty: ${course.faculty}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = pair.accent
                                            )
                                        }
                                        if (slotPct != null) {
                                            Text("Attendance: $slotPct%", style = MaterialTheme.typography.labelSmall, color = DayFormColors.ForestGreen)
                                        }
                                    }
                                }
                                if (attendanceMode) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("PRESENT" to DayFormColors.ForestGreen, "ABSENT" to DayFormColors.CherryRed, "CANCELLED" to DayFormColors.TextMuted)
                                            .forEach { (st, col) ->
                                                OutlinedButton(
                                                    onClick = { onRecordAttendance(slot.id, today, st) },
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                                ) {
                                                    Text(st.lowercase().replaceFirstChar { it.uppercase() }, color = col, style = MaterialTheme.typography.labelSmall)
                                                }
                                            }
                                    }
                                }
                            }
                        }
                    }

                    if (freePeriods.isNotEmpty() && activeSem != null) {
                        item {
                            EditorialSectionHeader(
                                eyebrow = "FREE-PERIOD DETECTION",
                                title = "Study Windows",
                                accentColor = DayFormColors.Teal
                            )
                        }
                        items(freePeriods, key = { "${it.dayOfWeek}_${it.startTime}" }) { gap ->
                            val matchingNote = studyNotes.firstOrNull {
                                it.semesterId == activeSem.id && it.dayOfWeek == gap.dayOfWeek && it.startTime == gap.startTime
                            }
                            EditorialCard(
                                containerColor = DayFormColors.PaleMint,
                                borderColor = DayFormColors.Teal.copy(alpha = 0.4f),
                                onClick = { studyPlanGap = gap.startTime to gap.endTime }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "${DayFormClock.formatTime(gap.startTime, prefs.use24HourFormat)} – ${DayFormClock.formatTime(gap.endTime, prefs.use24HourFormat)} (${gap.durationMinutes} min free)",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            matchingNote?.planTitle ?: "Tap to assign a study plan for this gap",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = DayFormColors.TextSecondary
                                        )
                                    }
                                    EditorialTag(
                                        text = if (matchingNote != null) "Planned" else "Plan Study",
                                        accentColor = DayFormColors.Teal
                                    )
                                }
                            }
                        }
                    }
                }

                "DATES" -> {
                    item {
                        EditorialSectionHeader(
                            eyebrow = "WINTER SEMESTER 2026-27",
                            title = "Important Days",
                            accentColor = accent,
                            actionLabel = "+ Add Date",
                            onAction = { showAddDateDialog = true }
                        )
                    }
                    item {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("ALL", "Holiday", "Exam", "Registration", "Event", "Academic").forEach { tag ->
                                FilterChip(
                                    selected = dateTagFilter == tag,
                                    onClick = { dateTagFilter = tag },
                                    label = { Text(if (tag == "ALL") "All" else tag) }
                                )
                            }
                        }
                    }

                    val filteredDates = importantDates.filter { dateTagFilter == "ALL" || it.tag == dateTagFilter }
                    items(filteredDates, key = { it.id }) { item ->
                        val tagColor = when (item.tag) {
                            "Holiday" -> DayFormColors.ForestGreen
                            "Exam" -> DayFormColors.CherryRed
                            "Event" -> DayFormColors.Lavender
                            "Registration" -> DayFormColors.CobaltBlue
                            else -> DayFormColors.Teal
                        }
                        val isActiveToday = todayIso in item.startDateIso..item.endDateIso
                        EditorialCard(
                            containerColor = when {
                                isActiveToday -> DayFormColors.SoftYellow
                                item.isChecked -> DayFormColors.PaperCream
                                else -> DayFormColors.pastelForAccent(tagColor).copy(alpha = 0.65f)
                            },
                            borderColor = if (isActiveToday) DayFormColors.MustardYellow else tagColor.copy(alpha = 0.4f),
                            onClick = { onToggleImportantDate(item) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = item.isChecked,
                                    onCheckedChange = { onToggleImportantDate(item) }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.dateLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = tagColor
                                    )
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None
                                        ),
                                        color = DayFormColors.TextPrimary
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    EditorialTag(text = if (isActiveToday) "Active" else item.tag, accentColor = tagColor)
                                }
                            }
                        }
                    }
                }

                "SYLLABUS" -> {
                    item {
                        EditorialSectionHeader(
                            eyebrow = "11 REGISTERED COURSES",
                            title = "Courses & Syllabus",
                            accentColor = DayFormColors.DeepBurgundy
                        )
                    }
                    items(courses, key = { it.id }) { course ->
                        val pair = DayFormColors.accentByKey(course.colorKey)
                        val mods = modulesByCourse[course.courseCode].orEmpty()
                        val doneMods = mods.count { it.isCompleted }
                        val expanded = expandedCourses[course.courseCode] ?: false

                        EditorialCard(
                            containerColor = pair.surface,
                            borderColor = pair.accent.copy(alpha = 0.45f),
                            accentStripeColor = pair.accent,
                            shadowTint = pair.accent,
                            onClick = { expandedCourses[course.courseCode] = !expanded }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        EditorialTag(text = course.courseCode, accentColor = pair.accent)
                                        EditorialTag(text = "${course.credits} Cr", accentColor = DayFormColors.MustardYellow)
                                        EditorialTag(text = course.courseType, accentColor = DayFormColors.Teal)
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(course.courseTitle, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${course.slotVenue} • ${course.category}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DayFormColors.TextSecondary
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Person, contentDescription = null, tint = pair.accent, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("${course.faculty} • ID: ${course.classId}", style = MaterialTheme.typography.bodySmall, color = pair.accent)
                                    }
                                }
                                if (mods.isNotEmpty()) {
                                    Icon(
                                        if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = "Expand syllabus"
                                    )
                                }
                            }

                            if (mods.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Syllabus Progress", style = MaterialTheme.typography.labelSmall, color = DayFormColors.TextSecondary)
                                    Text("$doneMods / ${mods.size} modules", style = MaterialTheme.typography.labelSmall, color = pair.accent)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { if (mods.isEmpty()) 0f else doneMods.toFloat() / mods.size.toFloat() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = pair.accent,
                                    trackColor = DayFormColors.WarmIvory
                                )
                            }

                            AnimatedVisibility(visible = expanded && mods.isNotEmpty()) {
                                Column(
                                    modifier = Modifier.padding(top = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    mods.forEach { mod ->
                                        Surface(
                                            onClick = { onToggleSyllabusModule(mod) },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (mod.isCompleted) DayFormColors.PaleMint else DayFormColors.WarmIvory,
                                            border = BorderStroke(1.dp, if (mod.isCompleted) DayFormColors.ForestGreen else DayFormColors.Hairline)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(10.dp),
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                Checkbox(
                                                    checked = mod.isCompleted,
                                                    onCheckedChange = { onToggleSyllabusModule(mod) },
                                                    modifier = Modifier.size(24.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column {
                                                    Text(
                                                        mod.moduleTitle,
                                                        style = MaterialTheme.typography.titleSmall.copy(
                                                            textDecoration = if (mod.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                                        )
                                                    )
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(mod.topicsText, style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "INTERNALS" -> {
                    item {
                        EditorialSectionHeader(
                            eyebrow = "ASSESSMENTS & MARKS",
                            title = "Internals",
                            accentColor = DayFormColors.BurntOrange
                        )
                    }
                    val courseCodesOrder = internalItems.map { it.courseCode }.distinct()
                    items(courseCodesOrder, key = { it }) { code ->
                        val itemsList = internalsByCourse[code].orEmpty().sortedBy { it.sortOrder }
                        val first = itemsList.firstOrNull() ?: return@items
                        val courseMeta = courseMap[code]
                        val pair = DayFormColors.accentByKey(courseMeta?.colorKey ?: "burgundy")
                        val scoredSum = itemsList.sumOf { (it.scoredMarks ?: 0f).toDouble() }.toFloat()
                        val doneCount = itemsList.count { it.isCompleted }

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
                                    Text("${first.courseTitle} ($code)", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "$doneCount/${itemsList.size} completed • Max Total: ${first.totalMax}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DayFormColors.TextSecondary
                                    )
                                }
                                EditorialTag(
                                    text = "${formatNumber(scoredSum)} / ${first.totalMax}",
                                    accentColor = pair.accent
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { (scoredSum / first.totalMax.toFloat()).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = pair.accent,
                                trackColor = DayFormColors.WarmIvory
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                itemsList.forEach { item ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (item.isCompleted) DayFormColors.PaleMint else DayFormColors.WarmIvory,
                                        border = BorderStroke(1.dp, if (item.isCompleted) DayFormColors.ForestGreen else DayFormColors.Hairline)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onToggleInternalItem(item) }
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                Checkbox(
                                                    checked = item.isCompleted,
                                                    onCheckedChange = { onToggleInternalItem(item) },
                                                    modifier = Modifier.size(22.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "${item.itemName} (${formatNumber(item.maxMarks)})",
                                                    style = MaterialTheme.typography.bodyMedium
                                                )
                                            }
                                            Surface(
                                                onClick = { scoreEditTarget = item },
                                                shape = RoundedCornerShape(8.dp),
                                                color = DayFormColors.SoftYellow,
                                                border = BorderStroke(1.dp, DayFormColors.MustardYellow)
                                            ) {
                                                Text(
                                                    text = item.scoredMarks?.let { "${formatNumber(it)}/${formatNumber(item.maxMarks)}" } ?: "Log Score",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = DayFormColors.TextPrimary,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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

            item(key = "academic_dev_footer") {
                EditorialDeveloperFooter()
            }
        }
    }

    if (showAddClassDialog && activeSem != null && activeVer != null) {
        var code by remember { mutableStateOf("") }
        var title by remember { mutableStateOf("") }
        var slot by remember { mutableStateOf("") }
        var room by remember { mutableStateOf("") }
        var start by remember { mutableStateOf("09:00") }
        var end by remember { mutableStateOf("09:50") }
        AlertDialog(
            onDismissRequest = { showAddClassDialog = false },
            containerColor = DayFormColors.WarmIvory,
            title = { Text("Add Class (${weekdayShort[selectedWeekday]})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Course Code") }, singleLine = true)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Course Title") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = slot, onValueChange = { slot = it }, label = { Text("Slot") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = room, onValueChange = { room = it }, label = { Text("Room") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = start, onValueChange = { start = it }, label = { Text("Start HH:mm") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = end, onValueChange = { end = it }, label = { Text("End HH:mm") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() || code.isNotBlank()) {
                        onSaveClassSlot(
                            AcademicClassSlotEntity(
                                semesterId = activeSem.id,
                                versionId = activeVer.id,
                                courseCode = code.trim().ifBlank { "COURSE" },
                                courseTitle = title.trim().ifBlank { code.trim() },
                                slotCode = slot.trim(),
                                roomNumber = room.trim(),
                                dayOfWeek = selectedWeekday,
                                startTime = start.trim(),
                                endTime = end.trim()
                            )
                        )
                        showAddClassDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddClassDialog = false }) { Text("Cancel") } }
        )
    }

    if (showAddDateDialog) {
        var dateLabel by remember { mutableStateOf(DayFormClock.formatIso(today)) }
        var isoStart by remember { mutableStateOf(DayFormClock.formatIso(today)) }
        var title by remember { mutableStateOf("") }
        var tag by remember { mutableStateOf("Academic") }
        AlertDialog(
            onDismissRequest = { showAddDateDialog = false },
            containerColor = DayFormColors.WarmIvory,
            title = { Text("Add Important Date") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = dateLabel, onValueChange = { dateLabel = it }, label = { Text("Date Label") }, singleLine = true)
                    OutlinedTextField(value = isoStart, onValueChange = { isoStart = it }, label = { Text("Date (YYYY-MM-DD)") }, singleLine = true)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Event / Milestone") }, singleLine = true)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Academic", "Exam", "Holiday", "Event", "Registration").forEach { t ->
                            FilterChip(selected = tag == t, onClick = { tag = t }, label = { Text(t) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        onSaveImportantDate(
                            AcademicImportantDateEntity(
                                dateLabel = dateLabel.trim(),
                                startDateIso = isoStart.trim(),
                                endDateIso = isoStart.trim(),
                                title = title.trim(),
                                tag = tag,
                                sortOrder = importantDates.size + 1
                            )
                        )
                        showAddDateDialog = false
                    }
                }) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showAddDateDialog = false }) { Text("Cancel") } }
        )
    }

    scoreEditTarget?.let { target ->
        var scoreText by remember(target) { mutableStateOf(target.scoredMarks?.let(::formatNumber).orEmpty()) }
        AlertDialog(
            onDismissRequest = { scoreEditTarget = null },
            containerColor = DayFormColors.WarmIvory,
            title = { Text("${target.itemName} Score") },
            text = {
                OutlinedTextField(
                    value = scoreText,
                    onValueChange = { scoreText = it },
                    label = { Text("Marks out of ${formatNumber(target.maxMarks)}") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val parsed = scoreText.toFloatOrNull()?.coerceIn(0f, target.maxMarks)
                    onUpdateInternalScore(target, parsed)
                    scoreEditTarget = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { scoreEditTarget = null }) { Text("Cancel") }
            }
        )
    }

    studyPlanGap?.let { (start, end) ->
        if (activeSem != null) {
            var planTitle by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { studyPlanGap = null },
                containerColor = DayFormColors.WarmIvory,
                title = { Text("Plan Free Period ($start – $end)") },
                text = {
                    OutlinedTextField(
                        value = planTitle,
                        onValueChange = { planTitle = it },
                        label = { Text("Study Goal / Subject") },
                        singleLine = true
                    )
                },
                confirmButton = {
                    Button(onClick = {
                        if (planTitle.isNotBlank()) {
                            onSaveStudyNote(
                                StudyPlanNoteEntity(
                                    semesterId = activeSem.id,
                                    dayOfWeek = selectedWeekday,
                                    startTime = start,
                                    endTime = end,
                                    planTitle = planTitle.trim()
                                )
                            )
                            studyPlanGap = null
                        }
                    }) { Text("Save") }
                },
                dismissButton = { TextButton(onClick = { studyPlanGap = null }) { Text("Cancel") } }
            )
        }
    }
}

@Composable
fun TimetableImportScreen(
    semesters: List<AcademicSemesterEntity>,
    versions: List<TimetableVersionEntity>,
    importState: TimetableImportState,
    onBack: () -> Unit,
    onPickImages: (List<Uri>) -> Unit,
    onUpdateDraft: (ExtractedClassDraft) -> Unit,
    onAddManualDraft: () -> Unit,
    onRemoveDraft: (String) -> Unit,
    onSaveApproved: (Long, Long) -> Unit
) {
    // Retained for backward route compatibility if invoked programmatically
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        TextButton(onClick = onBack) { Text("Back to Academic Planner") }
    }
}
