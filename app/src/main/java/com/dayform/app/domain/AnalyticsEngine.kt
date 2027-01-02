package com.dayform.app.domain

import com.dayform.app.data.local.AcademicAttendanceEntity
import com.dayform.app.data.local.AcademicClassSlotEntity
import com.dayform.app.data.local.AcademicExceptionEntity
import com.dayform.app.data.local.AcademicImportantDateEntity
import com.dayform.app.data.local.CategoryEntity
import com.dayform.app.data.local.HabitEntity
import com.dayform.app.data.local.HabitLogEntity
import com.dayform.app.data.local.RoutineEntity
import com.dayform.app.data.local.RoutineLogEntity
import com.dayform.app.data.local.TaskEntity
import com.dayform.app.data.local.TaskLogEntity
import com.dayform.app.data.local.TimerSessionEntity
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.time.LocalTime
import java.time.Month
import java.time.temporal.ChronoUnit
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.roundToInt

enum class ActivityDayStatus {
    COMPLETED,
    MISSED,
    PENDING,
    UNSCHEDULED
}

data class HabitStats(
    val habitId: Long,
    val currentStreak: Int,
    val bestStreak: Int,
    val scheduledCount: Int,
    val completedCount: Int,
    val missedCount: Int,
    val completionRate: Float // 0f..1f, 0f when scheduledCount == 0
)

data class RecurringTaskStats(
    val taskId: Long,
    val currentStreak: Int,
    val bestStreak: Int,
    val scheduledCount: Int,
    val completedCount: Int,
    val missedCount: Int,
    val completionRate: Float
)

data class DayActivitySummary(
    val date: LocalDate,
    val totalScheduled: Int,
    val completedCount: Int,
    val missedCount: Int,
    val pendingCount: Int,
    val completionPercentage: Int
)

data class YearInReviewSummary(
    val habitsCompleted: Int,
    val tasksCompleted: Int,
    val routinesCompleted: Int,
    val focusMinutes: Int,
    val bestStreak: Int,
    val consistencyPercent: Int,
    val activeDaysCount: Int,
    val topCategoryName: String?,
    val bestMonthName: String?,
    val bestMonthCompletions: Int,
    val milestones: List<String>
)

data class FreePeriodSlot(
    val dayOfWeek: Int,
    val startTime: String,
    val endTime: String,
    val durationMinutes: Int
)

object AnalyticsEngine {

    private val json = Json { ignoreUnknownKeys = true }
    private val intListCache = ConcurrentHashMap<String, List<Int>>()
    private val longListCache = ConcurrentHashMap<String, List<Long>>()
    private val stringListCache = ConcurrentHashMap<String, List<String>>()

    fun parseIntList(raw: String): List<Int> {
        if (raw == "[]" || raw.isBlank()) return emptyList()
        return intListCache.getOrPut(raw) {
            runCatching { json.decodeFromString<List<Int>>(raw) }.getOrDefault(emptyList())
        }
    }

    fun parseLongList(raw: String): List<Long> {
        if (raw == "[]" || raw.isBlank()) return emptyList()
        return longListCache.getOrPut(raw) {
            runCatching { json.decodeFromString<List<Long>>(raw) }.getOrDefault(emptyList())
        }
    }

    fun parseStringList(raw: String): List<String> {
        if (raw == "[]" || raw.isBlank()) return emptyList()
        return stringListCache.getOrPut(raw) {
            runCatching { json.decodeFromString<List<String>>(raw) }.getOrDefault(emptyList())
        }
    }

    fun encodeIntList(items: List<Int>): String = json.encodeToString(kotlinx.serialization.builtins.ListSerializer(kotlinx.serialization.serializer<Int>()), items)

    fun encodeLongList(items: List<Long>): String = json.encodeToString(kotlinx.serialization.builtins.ListSerializer(kotlinx.serialization.serializer<Long>()), items)

    fun encodeStringList(items: List<String>): String = json.encodeToString(kotlinx.serialization.builtins.ListSerializer(kotlinx.serialization.serializer<String>()), items)

    fun isHabitScheduledOn(habit: HabitEntity, date: LocalDate): Boolean {
        if (habit.isArchived) return false
        val start = runCatching { DayFormClock.parseIso(habit.startDate) }.getOrNull() ?: date
        if (date.isBefore(start)) return false
        val days = parseIntList(habit.scheduleDaysJson)
        return when (habit.scheduleType) {
            "DAILY" -> true
            "WEEKLY" -> days.isEmpty() || date.dayOfWeek.value in days
            "MONTHLY" -> days.isEmpty() || date.dayOfMonth in days
            "CUSTOM" -> {
                val interval = habit.customIntervalDays.coerceAtLeast(1)
                val diff = ChronoUnit.DAYS.between(start, date)
                diff >= 0 && diff % interval == 0L
            }
            else -> true
        }
    }

    fun isTaskScheduledOn(task: TaskEntity, date: LocalDate): Boolean {
        if (task.status == "ARCHIVED") return false
        val due = task.dueDate?.let { runCatching { DayFormClock.parseIso(it) }.getOrNull() }
        if (!task.isRecurring) {
            return due == date
        }
        val anchor = due ?: return false
        if (date.isBefore(anchor)) return false
        val recDays = parseIntList(task.recurrenceDaysJson)
        return when (task.recurrenceType) {
            "DAILY" -> true
            "WEEKLY" -> recDays.isEmpty() && date.dayOfWeek == anchor.dayOfWeek || date.dayOfWeek.value in recDays
            "MONTHLY" -> date.dayOfMonth == anchor.dayOfMonth
            "CUSTOM" -> {
                val interval = task.recurrenceIntervalDays.coerceAtLeast(1)
                ChronoUnit.DAYS.between(anchor, date) % interval == 0L
            }
            else -> due == date
        }
    }

    fun isRoutineScheduledOn(routine: RoutineEntity, date: LocalDate): Boolean {
        if (routine.isArchived) return false
        val days = parseIntList(routine.daysOfWeekJson)
        return days.isEmpty() || date.dayOfWeek.value in days
    }

    fun habitStatusOnDate(
        habit: HabitEntity,
        date: LocalDate,
        today: LocalDate,
        logsByHabitAndDate: Map<Pair<Long, String>, HabitLogEntity>
    ): ActivityDayStatus {
        if (!isHabitScheduledOn(habit, date)) return ActivityDayStatus.UNSCHEDULED
        if (date.isAfter(today)) return ActivityDayStatus.PENDING
        val log = logsByHabitAndDate[habit.id to DayFormClock.formatIso(date)]
        return when {
            log?.isCompleted == true -> ActivityDayStatus.COMPLETED
            date.isBefore(today) -> ActivityDayStatus.MISSED
            else -> ActivityDayStatus.PENDING
        }
    }

    fun computeHabitStats(
        habit: HabitEntity,
        logs: List<HabitLogEntity>,
        today: LocalDate,
        journeyStartOnly: Boolean = false
    ): HabitStats {
        val logMap = logs.filter { it.habitId == habit.id }
            .associateBy { it.date }
        val start = runCatching { DayFormClock.parseIso(habit.startDate) }.getOrNull() ?: today
        val effectiveStart = if (journeyStartOnly && start.isBefore(DayFormClock.JOURNEY_START_2027)) {
            DayFormClock.JOURNEY_START_2027
        } else {
            start
        }

        if (today.isBefore(effectiveStart)) {
            return HabitStats(habit.id, 0, 0, 0, 0, 0, 0f)
        }

        var scheduledCount = 0
        var completedCount = 0
        var missedCount = 0
        var runningStreak = 0
        var bestStreak = 0

        var cursor = effectiveStart
        while (!cursor.isAfter(today)) {
            if (isHabitScheduledOn(habit, cursor)) {
                val log = logMap[DayFormClock.formatIso(cursor)]
                val done = log?.isCompleted == true
                if (cursor.isBefore(today) || done) {
                    scheduledCount++
                }
                if (done) {
                    completedCount++
                    runningStreak++
                    if (runningStreak > bestStreak) bestStreak = runningStreak
                } else if (cursor.isBefore(today)) {
                    missedCount++
                    runningStreak = 0
                }
            }
            cursor = cursor.plusDays(1)
        }

        // Current streak: count backwards from today (if today is pending, check yesterday backwards)
        var currentStreak = 0
        var backCursor = today
        var checkedToday = false
        while (!backCursor.isBefore(effectiveStart)) {
            if (isHabitScheduledOn(habit, backCursor)) {
                val done = logMap[DayFormClock.formatIso(backCursor)]?.isCompleted == true
                if (done) {
                    currentStreak++
                } else {
                    if (!checkedToday && backCursor == today) {
                        // Today is still pending; do not break streak yet if yesterday was completed
                    } else {
                        break
                    }
                }
            }
            checkedToday = true
            backCursor = backCursor.minusDays(1)
        }

        val rate = if (scheduledCount == 0) 0f else completedCount.toFloat() / scheduledCount.toFloat()
        return HabitStats(
            habitId = habit.id,
            currentStreak = currentStreak,
            bestStreak = bestStreak,
            scheduledCount = scheduledCount,
            completedCount = completedCount,
            missedCount = missedCount,
            completionRate = rate
        )
    }

    fun isTaskCompletedOnDate(
        task: TaskEntity,
        date: LocalDate,
        taskLogsByTaskAndDate: Map<Pair<Long, String>, TaskLogEntity>
    ): Boolean {
        if (!task.isRecurring) return task.status == "COMPLETED"
        return taskLogsByTaskAndDate[task.id to DayFormClock.formatIso(date)]?.isCompleted == true
    }

    fun computeRecurringTaskStats(
        task: TaskEntity,
        taskLogs: List<TaskLogEntity>,
        today: LocalDate,
        journeyStartOnly: Boolean = false
    ): RecurringTaskStats {
        if (!task.isRecurring || task.status == "ARCHIVED") {
            return RecurringTaskStats(task.id, 0, 0, 0, 0, 0, 0f)
        }
        val logMap = taskLogs.filter { it.taskId == task.id }.associateBy { it.date }
        val start = task.dueDate?.let { runCatching { DayFormClock.parseIso(it) }.getOrNull() } ?: today
        val effectiveStart = if (journeyStartOnly && start.isBefore(DayFormClock.JOURNEY_START_2027)) {
            DayFormClock.JOURNEY_START_2027
        } else {
            start
        }
        if (today.isBefore(effectiveStart)) {
            return RecurringTaskStats(task.id, 0, 0, 0, 0, 0, 0f)
        }

        var scheduledCount = 0
        var completedCount = 0
        var missedCount = 0
        var runningStreak = 0
        var bestStreak = 0

        var cursor = effectiveStart
        while (!cursor.isAfter(today)) {
            if (isTaskScheduledOn(task, cursor)) {
                val done = logMap[DayFormClock.formatIso(cursor)]?.isCompleted == true
                if (cursor.isBefore(today) || done) {
                    scheduledCount++
                }
                if (done) {
                    completedCount++
                    runningStreak++
                    if (runningStreak > bestStreak) bestStreak = runningStreak
                } else if (cursor.isBefore(today)) {
                    missedCount++
                    runningStreak = 0
                }
            }
            cursor = cursor.plusDays(1)
        }

        var currentStreak = 0
        var backCursor = today
        var checkedToday = false
        while (!backCursor.isBefore(effectiveStart)) {
            if (isTaskScheduledOn(task, backCursor)) {
                val done = logMap[DayFormClock.formatIso(backCursor)]?.isCompleted == true
                if (done) {
                    currentStreak++
                } else if (!checkedToday && backCursor == today) {
                    // Today is still pending
                } else {
                    break
                }
            }
            checkedToday = true
            backCursor = backCursor.minusDays(1)
        }

        val rate = if (scheduledCount == 0) 0f else completedCount.toFloat() / scheduledCount.toFloat()
        return RecurringTaskStats(
            taskId = task.id,
            currentStreak = currentStreak,
            bestStreak = bestStreak,
            scheduledCount = scheduledCount,
            completedCount = completedCount,
            missedCount = missedCount,
            completionRate = rate
        )
    }

    fun summarizeDay(
        date: LocalDate,
        today: LocalDate,
        habits: List<HabitEntity>,
        habitLogs: List<HabitLogEntity>,
        tasks: List<TaskEntity>,
        routines: List<RoutineEntity>,
        routineLogs: List<RoutineLogEntity>,
        taskLogs: List<TaskLogEntity> = emptyList()
    ): DayActivitySummary {
        val logMap = habitLogs.associateBy { it.habitId to it.date }
        val taskLogMap = taskLogs.associateBy { it.taskId to it.date }
        val routineLogMap = routineLogs.associateBy { it.routineId to it.date }
        val dateIso = DayFormClock.formatIso(date)

        var totalScheduled = 0
        var completed = 0
        var missed = 0
        var pending = 0

        habits.filter { !it.isArchived }.forEach { habit ->
            when (habitStatusOnDate(habit, date, today, logMap)) {
                ActivityDayStatus.COMPLETED -> {
                    totalScheduled++
                    completed++
                }
                ActivityDayStatus.MISSED -> {
                    totalScheduled++
                    missed++
                }
                ActivityDayStatus.PENDING -> {
                    totalScheduled++
                    pending++
                }
                ActivityDayStatus.UNSCHEDULED -> Unit
            }
        }

        tasks.filter { isTaskScheduledOn(it, date) }.forEach { task ->
            totalScheduled++
            val isCompleted = isTaskCompletedOnDate(task, date, taskLogMap)
            when {
                isCompleted && !date.isAfter(today) -> completed++
                date.isBefore(today) && !isCompleted -> missed++
                else -> pending++
            }
        }

        routines.filter { isRoutineScheduledOn(it, date) }.forEach { routine ->
            totalScheduled++
            val isDone = routineLogMap[routine.id to dateIso]?.isCompleted == true
            when {
                isDone && !date.isAfter(today) -> completed++
                date.isBefore(today) && !isDone -> missed++
                else -> pending++
            }
        }

        val pct = if (totalScheduled == 0 || date.isAfter(today)) {
            0
        } else {
            ((completed.toFloat() / totalScheduled.toFloat()) * 100f).roundToInt()
        }

        return DayActivitySummary(
            date = date,
            totalScheduled = totalScheduled,
            completedCount = completed,
            missedCount = missed,
            pendingCount = pending,
            completionPercentage = pct
        )
    }

    fun isTaskOverdue(task: TaskEntity, today: LocalDate): Boolean {
        if (task.isRecurring || task.status == "COMPLETED" || task.status == "ARCHIVED") return false
        val due = task.dueDate?.let { runCatching { DayFormClock.parseIso(it) }.getOrNull() } ?: return false
        return due.isBefore(today)
    }

    fun computeYearInReview(
        year: Int = 2027,
        today: LocalDate,
        habits: List<HabitEntity>,
        habitLogs: List<HabitLogEntity>,
        tasks: List<TaskEntity>,
        routineLogs: List<RoutineLogEntity>,
        timerSessions: List<TimerSessionEntity>,
        categories: List<CategoryEntity>,
        taskLogs: List<TaskLogEntity> = emptyList()
    ): YearInReviewSummary {
        val start = LocalDate.of(year, 1, 1)
        val end = minOf(today, LocalDate.of(year, 12, 31))
        if (end.isBefore(start)) {
            return YearInReviewSummary(
                habitsCompleted = 0,
                tasksCompleted = 0,
                routinesCompleted = 0,
                focusMinutes = 0,
                bestStreak = 0,
                consistencyPercent = 0,
                activeDaysCount = 0,
                topCategoryName = null,
                bestMonthName = null,
                bestMonthCompletions = 0,
                milestones = emptyList()
            )
        }

        val yearHabitLogs = habitLogs.filter {
            val d = runCatching { DayFormClock.parseIso(it.date) }.getOrNull()
            d != null && !d.isBefore(start) && !d.isAfter(end) && it.isCompleted
        }
        val yearOneTimeTasksCompleted = tasks.filter { task ->
            if (task.isRecurring || task.status != "COMPLETED") return@filter false
            val d = task.dueDate?.let { runCatching { DayFormClock.parseIso(it) }.getOrNull() }
                ?: task.completedAt?.let {
                    java.time.Instant.ofEpochMilli(it).atZone(DayFormClock.ASIA_KOLKATA).toLocalDate()
                }
            d != null && !d.isBefore(start) && !d.isAfter(end)
        }
        val yearRecurringTaskLogs = taskLogs.filter {
            val d = runCatching { DayFormClock.parseIso(it.date) }.getOrNull()
            d != null && !d.isBefore(start) && !d.isAfter(end) && it.isCompleted
        }
        val totalTasksDoneCount = yearOneTimeTasksCompleted.size + yearRecurringTaskLogs.size

        val yearRoutinesCompleted = routineLogs.filter {
            val d = runCatching { DayFormClock.parseIso(it.date) }.getOrNull()
            d != null && !d.isBefore(start) && !d.isAfter(end) && it.isCompleted
        }
        val yearTimerMinutes = timerSessions.filter {
            val d = runCatching { DayFormClock.parseIso(it.date) }.getOrNull()
            d != null && !d.isBefore(start) && !d.isAfter(end)
        }.sumOf { it.durationSeconds } / 60

        val bestStreak = maxOf(
            habits.maxOfOrNull { computeHabitStats(it, habitLogs, end, journeyStartOnly = true).bestStreak } ?: 0,
            tasks.filter { it.isRecurring }.maxOfOrNull { computeRecurringTaskStats(it, taskLogs, end, journeyStartOnly = true).bestStreak } ?: 0
        )

        val totalHabitScheduled = habits.sumOf {
            computeHabitStats(it, habitLogs, end, journeyStartOnly = true).scheduledCount
        }
        val totalRecurringTaskScheduled = tasks.filter { it.isRecurring }.sumOf {
            computeRecurringTaskStats(it, taskLogs, end, journeyStartOnly = true).scheduledCount
        }
        val oneTimeTasksInRange = tasks.count { task ->
            if (task.isRecurring || task.status == "ARCHIVED") return@count false
            val d = task.dueDate?.let { runCatching { DayFormClock.parseIso(it) }.getOrNull() }
            d != null && !d.isBefore(start) && !d.isAfter(end)
        }
        val totalScheduledAll = totalHabitScheduled + totalRecurringTaskScheduled + oneTimeTasksInRange
        val totalCompletedAll = yearHabitLogs.size + totalTasksDoneCount
        val consistency = if (totalScheduledAll == 0) 0 else {
            ((totalCompletedAll.toFloat() / totalScheduledAll.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
        }

        val activeDates = buildSet {
            yearHabitLogs.forEach { add(it.date) }
            yearRecurringTaskLogs.forEach { add(it.date) }
            yearOneTimeTasksCompleted.forEach { t -> t.dueDate?.let { add(it) } }
            yearRoutinesCompleted.forEach { add(it.date) }
            timerSessions.filter {
                val d = runCatching { DayFormClock.parseIso(it.date) }.getOrNull()
                d != null && !d.isBefore(start) && !d.isAfter(end)
            }.forEach { add(it.date) }
        }

        val catMap = categories.associateBy { it.id }
        val categoryCounts = mutableMapOf<String, Int>()
        val habitMap = habits.associateBy { it.id }
        val taskMap = tasks.associateBy { it.id }
        yearHabitLogs.forEach { log ->
            val catName = habitMap[log.habitId]?.categoryId?.let { catMap[it]?.name } ?: return@forEach
            categoryCounts[catName] = (categoryCounts[catName] ?: 0) + 1
        }
        yearOneTimeTasksCompleted.forEach { task ->
            val catName = task.categoryId?.let { catMap[it]?.name } ?: return@forEach
            categoryCounts[catName] = (categoryCounts[catName] ?: 0) + 1
        }
        yearRecurringTaskLogs.forEach { log ->
            val catName = taskMap[log.taskId]?.categoryId?.let { catMap[it]?.name } ?: return@forEach
            categoryCounts[catName] = (categoryCounts[catName] ?: 0) + 1
        }
        val topCategory = categoryCounts.maxByOrNull { it.value }?.key

        val monthCounts = mutableMapOf<Month, Int>()
        yearHabitLogs.forEach {
            val m = DayFormClock.parseIso(it.date).month
            monthCounts[m] = (monthCounts[m] ?: 0) + 1
        }
        yearOneTimeTasksCompleted.forEach { t ->
            val d = t.dueDate?.let { runCatching { DayFormClock.parseIso(it) }.getOrNull() }
            if (d != null) monthCounts[d.month] = (monthCounts[d.month] ?: 0) + 1
        }
        yearRecurringTaskLogs.forEach { l ->
            val m = DayFormClock.parseIso(l.date).month
            monthCounts[m] = (monthCounts[m] ?: 0) + 1
        }
        val bestMonth = monthCounts.maxByOrNull { it.value }

        val milestones = buildList {
            if (yearHabitLogs.isNotEmpty()) add("Logged ${yearHabitLogs.size} genuine habit completions")
            if (totalTasksDoneCount > 0) add("Completed $totalTasksDoneCount tasks")
            if (bestStreak >= 7) add("Achieved a $bestStreak-day streak")
            if (yearTimerMinutes >= 60) add("Focused for $yearTimerMinutes minutes")
            if (yearRoutinesCompleted.isNotEmpty()) add("Finished ${yearRoutinesCompleted.size} routines")
        }

        return YearInReviewSummary(
            habitsCompleted = yearHabitLogs.size,
            tasksCompleted = totalTasksDoneCount,
            routinesCompleted = yearRoutinesCompleted.size,
            focusMinutes = yearTimerMinutes,
            bestStreak = bestStreak,
            consistencyPercent = consistency,
            activeDaysCount = activeDates.size,
            topCategoryName = topCategory,
            bestMonthName = bestMonth?.key?.name?.lowercase()?.replaceFirstChar { it.uppercase() },
            bestMonthCompletions = bestMonth?.value ?: 0,
            milestones = milestones
        )
    }

    fun detectFreePeriods(
        dayOfWeek: Int,
        slots: List<AcademicClassSlotEntity>,
        dayStart: LocalTime = LocalTime.of(8, 0),
        dayEnd: LocalTime = LocalTime.of(19, 0),
        minGapMinutes: Int = 30
    ): List<FreePeriodSlot> {
        val daySlots = slots
            .filter { it.dayOfWeek == dayOfWeek }
            .mapNotNull { slot ->
                val s = runCatching { LocalTime.parse(slot.startTime) }.getOrNull()
                val e = runCatching { LocalTime.parse(slot.endTime) }.getOrNull()
                if (s != null && e != null && e.isAfter(s)) s to e else null
            }
            .sortedBy { it.first }

        if (daySlots.isEmpty()) return emptyList()

        val gaps = mutableListOf<FreePeriodSlot>()
        var cursor = dayStart
        daySlots.forEach { (start, end) ->
            if (start.isAfter(cursor)) {
                val mins = ChronoUnit.MINUTES.between(cursor, start).toInt()
                if (mins >= minGapMinutes) {
                    gaps.add(FreePeriodSlot(dayOfWeek, cursor.toString().take(5), start.toString().take(5), mins))
                }
            }
            if (end.isAfter(cursor)) cursor = end
        }
        if (dayEnd.isAfter(cursor)) {
            val mins = ChronoUnit.MINUTES.between(cursor, dayEnd).toInt()
            if (mins >= minGapMinutes) {
                gaps.add(FreePeriodSlot(dayOfWeek, cursor.toString().take(5), dayEnd.toString().take(5), mins))
            }
        }
        return gaps
    }

    fun attendancePercentage(records: List<AcademicAttendanceEntity>, slotId: Long? = null): Int? {
        val filtered = records
            .filter { (slotId == null || it.classSlotId == slotId) && it.status != "CANCELLED" }
        if (filtered.isEmpty()) return null
        val present = filtered.count { it.status == "PRESENT" }
        return ((present.toFloat() / filtered.size.toFloat()) * 100f).roundToInt()
    }

    fun isNoClassImportantDate(item: AcademicImportantDateEntity): Boolean {
        return item.tag == "Holiday" || item.tag == "Exam"
    }

    fun effectiveClassesForDate(
        date: LocalDate,
        activeSemesterId: Long?,
        activeVersionId: Long?,
        slots: List<AcademicClassSlotEntity>,
        exceptions: List<AcademicExceptionEntity>,
        importantDates: List<AcademicImportantDateEntity> = emptyList(),
        semesterStartDate: String? = null,
        semesterEndDate: String? = null
    ): Pair<Boolean, List<AcademicClassSlotEntity>> {
        if (activeSemesterId == null) return false to emptyList()
        val dateIso = DayFormClock.formatIso(date)
        if (semesterStartDate != null && dateIso < semesterStartDate) {
            return false to emptyList()
        }
        val lastInstructionalIso = importantDates
            .firstOrNull { it.title.contains("Last instructional day", ignoreCase = true) }
            ?.endDateIso
        val effectiveEndIso = listOfNotNull(semesterEndDate, lastInstructionalIso).minOrNull()
        if (effectiveEndIso != null && dateIso > effectiveEndIso) {
            return false to emptyList()
        }
        val noClassImportant = importantDates.any {
            dateIso in it.startDateIso..it.endDateIso && isNoClassImportantDate(it)
        }
        val dayExceptions = exceptions.filter { it.semesterId == activeSemesterId && it.date == dateIso }
        val isHolidayOrExam = noClassImportant || dayExceptions.any { it.exceptionType == "HOLIDAY" }
        if (isHolidayOrExam) {
            // Special classes can still exist even on a holiday if explicitly added
            val special = dayExceptions.filter { it.exceptionType == "SPECIAL_CLASS" }.mapIndexed { idx, ex ->
                AcademicClassSlotEntity(
                    id = -1000L - idx,
                    semesterId = activeSemesterId,
                    versionId = activeVersionId ?: 0L,
                    courseCode = ex.courseCode.ifBlank { "SPECIAL" },
                    courseTitle = ex.title,
                    slotCode = "EXTRA",
                    roomNumber = ex.roomNumber,
                    dayOfWeek = date.dayOfWeek.value,
                    startTime = ex.startTime ?: "09:00",
                    endTime = ex.endTime ?: "10:00",
                    colorKey = "orange"
                )
            }
            return true to special
        }

        val regular = slots.filter {
            it.semesterId == activeSemesterId &&
                (activeVersionId == null || it.versionId == activeVersionId) &&
                it.dayOfWeek == date.dayOfWeek.value
        }
        val special = dayExceptions.filter { it.exceptionType == "SPECIAL_CLASS" }.mapIndexed { idx, ex ->
            AcademicClassSlotEntity(
                id = -1000L - idx,
                semesterId = activeSemesterId,
                versionId = activeVersionId ?: 0L,
                courseCode = ex.courseCode.ifBlank { "SPECIAL" },
                courseTitle = ex.title,
                slotCode = "EXTRA",
                roomNumber = ex.roomNumber,
                dayOfWeek = date.dayOfWeek.value,
                startTime = ex.startTime ?: "09:00",
                endTime = ex.endTime ?: "10:00",
                colorKey = "orange"
            )
        }
        return false to (regular + special).sortedBy { it.startTime }
    }
}
