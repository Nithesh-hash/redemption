package com.dayform.app.data.repository

import androidx.room.withTransaction
import com.dayform.app.data.backup.DayFormBackupBundle
import com.dayform.app.data.local.AcademicAttendanceEntity
import com.dayform.app.data.local.AcademicClassSlotEntity
import com.dayform.app.data.local.AcademicCourseEntity
import com.dayform.app.data.local.AcademicExceptionEntity
import com.dayform.app.data.local.AcademicImportantDateEntity
import com.dayform.app.data.local.AcademicInternalItemEntity
import com.dayform.app.data.local.AcademicSemesterEntity
import com.dayform.app.data.local.AcademicSyllabusModuleEntity
import com.dayform.app.data.local.CategoryEntity
import com.dayform.app.data.local.CustomTaskListEntity
import com.dayform.app.data.local.DayFormDatabase
import com.dayform.app.data.local.HabitEntity
import com.dayform.app.data.local.HabitLogEntity
import com.dayform.app.data.local.JournalEntryEntity
import com.dayform.app.data.local.JourneyPrepNoteEntity
import com.dayform.app.data.local.RoutineEntity
import com.dayform.app.data.local.RoutineLogEntity
import com.dayform.app.data.local.RoutineStepEntity
import com.dayform.app.data.local.StudyPlanNoteEntity
import com.dayform.app.data.local.SubtaskEntity
import com.dayform.app.data.local.TaskEntity
import com.dayform.app.data.local.TaskLogEntity
import com.dayform.app.data.local.TimerSessionEntity
import com.dayform.app.data.local.TimetableVersionEntity
import com.dayform.app.data.preferences.UserPreferencesRepository
import com.dayform.app.domain.AnalyticsEngine
import com.dayform.app.domain.DayFormClock
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate

class DayFormRepository(
    private val db: DayFormDatabase,
    private val prefsRepo: UserPreferencesRepository
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    val categories: Flow<List<CategoryEntity>> = db.categoryDao().observeAll()
    val customTaskLists: Flow<List<CustomTaskListEntity>> = db.customTaskListDao().observeAll()
    val habits: Flow<List<HabitEntity>> = db.habitDao().observeAll()
    val habitLogs: Flow<List<HabitLogEntity>> = db.habitLogDao().observeAll()
    val tasks: Flow<List<TaskEntity>> = db.taskDao().observeAll()
    val taskLogs: Flow<List<TaskLogEntity>> = db.taskLogDao().observeAll()
    val subtasks: Flow<List<SubtaskEntity>> = db.subtaskDao().observeAll()
    val routines: Flow<List<RoutineEntity>> = db.routineDao().observeAll()
    val routineSteps: Flow<List<RoutineStepEntity>> = db.routineStepDao().observeAll()
    val routineLogs: Flow<List<RoutineLogEntity>> = db.routineLogDao().observeAll()
    val journalEntries: Flow<List<JournalEntryEntity>> = db.journalDao().observeAll()
    val timerSessions: Flow<List<TimerSessionEntity>> = db.timerSessionDao().observeAll()
    val semesters: Flow<List<AcademicSemesterEntity>> = db.academicDao().observeSemesters()
    val timetableVersions: Flow<List<TimetableVersionEntity>> = db.academicDao().observeVersions()
    val classSlots: Flow<List<AcademicClassSlotEntity>> = db.academicDao().observeClassSlots()
    val academicExceptions: Flow<List<AcademicExceptionEntity>> = db.academicDao().observeExceptions()
    val attendanceRecords: Flow<List<AcademicAttendanceEntity>> = db.academicDao().observeAttendance()
    val studyPlanNotes: Flow<List<StudyPlanNoteEntity>> = db.academicDao().observeStudyNotes()
    val journeyPrepNotes: Flow<List<JourneyPrepNoteEntity>> = db.journeyPrepDao().observeAll()
    val importantDates: Flow<List<AcademicImportantDateEntity>> = db.academicDao().observeImportantDates()
    val courses: Flow<List<AcademicCourseEntity>> = db.academicDao().observeCourses()
    val syllabusModules: Flow<List<AcademicSyllabusModuleEntity>> = db.academicDao().observeSyllabusModules()
    val internalItems: Flow<List<AcademicInternalItemEntity>> = db.academicDao().observeInternalItems()

    // Categories & Custom Lists
    suspend fun saveCategory(category: CategoryEntity): Long = db.categoryDao().insert(category)
    suspend fun deleteCategory(category: CategoryEntity) = db.categoryDao().delete(category)
    suspend fun saveCustomList(list: CustomTaskListEntity): Long = db.customTaskListDao().insert(list)
    suspend fun deleteCustomList(list: CustomTaskListEntity) = db.customTaskListDao().delete(list)

    // Habits
    suspend fun saveHabit(habit: HabitEntity): Long = db.habitDao().insert(habit)
    suspend fun updateHabit(habit: HabitEntity) = db.habitDao().update(habit)
    suspend fun archiveHabit(habit: HabitEntity, archived: Boolean) =
        db.habitDao().update(habit.copy(isArchived = archived))

    suspend fun deleteHabit(habit: HabitEntity) {
        db.withTransaction {
            db.habitLogDao().deleteForHabit(habit.id)
            db.habitDao().delete(habit)
        }
    }

    suspend fun logHabitProgress(
        habit: HabitEntity,
        date: LocalDate,
        today: LocalDate,
        value: Float,
        isCompleted: Boolean,
        note: String = ""
    ) {
        // Never allow logging completion for future dates
        if (date.isAfter(today)) return
        val iso = DayFormClock.formatIso(date)
        val existing = db.habitLogDao().getForHabitAndDate(habit.id, iso)
        val updated = existing?.copy(
            value = value,
            isCompleted = isCompleted,
            note = note,
            updatedAt = System.currentTimeMillis()
        ) ?: HabitLogEntity(
            habitId = habit.id,
            date = iso,
            value = value,
            isCompleted = isCompleted,
            note = note
        )
        db.habitLogDao().insert(updated)
    }

    suspend fun toggleHabitCompletion(habit: HabitEntity, date: LocalDate, today: LocalDate) {
        if (date.isAfter(today)) return
        val iso = DayFormClock.formatIso(date)
        val existing = db.habitLogDao().getForHabitAndDate(habit.id, iso)
        val nextCompleted = !(existing?.isCompleted ?: false)
        val nextValue = if (nextCompleted) habit.targetValue else 0f
        logHabitProgress(habit, date, today, nextValue, nextCompleted, existing?.note.orEmpty())
    }

    suspend fun incrementHabitValue(habit: HabitEntity, delta: Float, date: LocalDate, today: LocalDate) {
        if (date.isAfter(today)) return
        val iso = DayFormClock.formatIso(date)
        val existing = db.habitLogDao().getForHabitAndDate(habit.id, iso)
        val nextVal = ((existing?.value ?: 0f) + delta).coerceAtLeast(0f)
        val completed = nextVal >= habit.targetValue
        logHabitProgress(habit, date, today, nextVal, completed, existing?.note.orEmpty())
    }

    // Tasks & Subtasks
    suspend fun saveTaskWithSubtasks(task: TaskEntity, subtaskTitles: List<String>): Long {
        val sanitizedTask = if (task.isRecurring && task.status == "COMPLETED") {
            task.copy(status = "PENDING", completedAt = null)
        } else {
            task
        }
        return db.withTransaction {
            val taskId = db.taskDao().insert(sanitizedTask)
            db.subtaskDao().deleteForTask(taskId)
            val entities = subtaskTitles.filter { it.isNotBlank() }.mapIndexed { idx, title ->
                SubtaskEntity(taskId = taskId, title = title.trim(), isCompleted = false, sortOrder = idx)
            }
            if (entities.isNotEmpty()) db.subtaskDao().insertAll(entities)
            taskId
        }
    }

    suspend fun updateTask(task: TaskEntity) = db.taskDao().update(task)

    suspend fun toggleTaskCompleted(task: TaskEntity, date: LocalDate, today: LocalDate) {
        if (task.isRecurring) {
            if (date.isAfter(today)) return
            val iso = DayFormClock.formatIso(date)
            val existing = db.taskLogDao().getForTaskAndDate(task.id, iso)
            val nextCompleted = !(existing?.isCompleted ?: false)
            val log = existing?.copy(
                isCompleted = nextCompleted,
                completedAt = if (nextCompleted) System.currentTimeMillis() else null
            ) ?: TaskLogEntity(
                taskId = task.id,
                date = iso,
                isCompleted = nextCompleted,
                completedAt = if (nextCompleted) System.currentTimeMillis() else null
            )
            db.taskLogDao().insert(log)
            return
        }
        val nextCompleted = task.status != "COMPLETED"
        db.taskDao().update(
            task.copy(
                status = if (nextCompleted) "COMPLETED" else "PENDING",
                completedAt = if (nextCompleted) System.currentTimeMillis() else null
            )
        )
    }

    suspend fun toggleSubtask(subtask: SubtaskEntity) {
        db.subtaskDao().update(subtask.copy(isCompleted = !subtask.isCompleted))
    }

    suspend fun deleteTask(task: TaskEntity) {
        db.withTransaction {
            db.subtaskDao().deleteForTask(task.id)
            db.taskLogDao().deleteForTask(task.id)
            db.taskDao().delete(task)
        }
    }

    // Routines
    suspend fun saveRoutineWithSteps(
        routine: RoutineEntity,
        steps: List<Pair<String, Int>>
    ): Long {
        return db.withTransaction {
            val routineId = db.routineDao().insert(routine)
            db.routineStepDao().deleteForRoutine(routineId)
            val stepEntities = steps.filter { it.first.isNotBlank() }.mapIndexed { idx, (title, mins) ->
                RoutineStepEntity(
                    routineId = routineId,
                    title = title.trim(),
                    estimatedMinutes = mins.coerceAtLeast(1),
                    sortOrder = idx,
                    colorKey = routine.colorKey
                )
            }
            if (stepEntities.isNotEmpty()) db.routineStepDao().insertAll(stepEntities)
            routineId
        }
    }

    suspend fun toggleRoutineStep(
        routineId: Long,
        stepId: Long,
        allStepIds: List<Long>,
        date: LocalDate,
        today: LocalDate
    ) {
        if (date.isAfter(today)) return
        val iso = DayFormClock.formatIso(date)
        val existing = db.routineLogDao().getForRoutineAndDate(routineId, iso)
        val currentIds = existing?.let { AnalyticsEngine.parseLongList(it.completedStepIdsJson) }?.toMutableSet()
            ?: mutableSetOf()
        if (stepId in currentIds) currentIds.remove(stepId) else currentIds.add(stepId)
        val completed = allStepIds.isNotEmpty() && currentIds.containsAll(allStepIds)
        val log = existing?.copy(
            completedStepIdsJson = AnalyticsEngine.encodeLongList(currentIds.toList()),
            isCompleted = completed,
            completedAt = if (completed) System.currentTimeMillis() else null
        ) ?: RoutineLogEntity(
            routineId = routineId,
            date = iso,
            completedStepIdsJson = AnalyticsEngine.encodeLongList(currentIds.toList()),
            isCompleted = completed,
            completedAt = if (completed) System.currentTimeMillis() else null
        )
        db.routineLogDao().insert(log)
    }

    suspend fun deleteRoutine(routine: RoutineEntity) {
        db.withTransaction {
            db.routineStepDao().deleteForRoutine(routine.id)
            db.routineLogDao().deleteForRoutine(routine.id)
            db.routineDao().delete(routine)
        }
    }

    // Journal
    suspend fun saveJournalEntry(entry: JournalEntryEntity): Long = db.journalDao().insert(entry)
    suspend fun deleteJournalEntry(entry: JournalEntryEntity) = db.journalDao().delete(entry)

    // Timer
    suspend fun saveTimerSession(session: TimerSessionEntity): Long = db.timerSessionDao().insert(session)
    suspend fun deleteTimerSession(session: TimerSessionEntity) = db.timerSessionDao().delete(session)

    // Academic Planner
    suspend fun createSemester(name: String, startDate: String, endDate: String, activate: Boolean = true): Long {
        return db.withTransaction {
            if (activate) db.academicDao().deactivateAllSemesters()
            val semId = db.academicDao().insertSemester(
                AcademicSemesterEntity(
                    name = name,
                    startDate = startDate,
                    endDate = endDate,
                    isActive = activate
                )
            )
            db.academicDao().insertVersion(
                TimetableVersionEntity(semesterId = semId, name = "Base Timetable", isActive = true)
            )
            semId
        }
    }

    suspend fun setActiveSemester(semester: AcademicSemesterEntity) {
        db.withTransaction {
            db.academicDao().deactivateAllSemesters()
            db.academicDao().updateSemester(semester.copy(isActive = true))
        }
    }

    suspend fun createTimetableVersion(semesterId: Long, name: String): Long {
        return db.withTransaction {
            db.academicDao().deactivateVersionsForSemester(semesterId)
            db.academicDao().insertVersion(
                TimetableVersionEntity(semesterId = semesterId, name = name, isActive = true)
            )
        }
    }

    suspend fun activateTimetableVersion(semesterId: Long, versionId: Long) {
        db.withTransaction {
            db.academicDao().deactivateVersionsForSemester(semesterId)
            db.academicDao().activateVersion(versionId)
        }
    }

    suspend fun saveClassSlot(slot: AcademicClassSlotEntity): Long = db.academicDao().insertClassSlot(slot)
    suspend fun saveClassSlots(slots: List<AcademicClassSlotEntity>) = db.academicDao().insertAllClassSlots(slots)
    suspend fun deleteClassSlot(slot: AcademicClassSlotEntity) = db.academicDao().deleteClassSlot(slot)

    suspend fun saveAcademicException(exception: AcademicExceptionEntity): Long =
        db.academicDao().insertException(exception)

    suspend fun deleteAcademicException(exception: AcademicExceptionEntity) =
        db.academicDao().deleteException(exception)

    suspend fun recordAttendance(slotId: Long, date: LocalDate, status: String) {
        val iso = DayFormClock.formatIso(date)
        val existing = db.academicDao().getAttendanceForSlotAndDate(slotId, iso)
        val entity = existing?.copy(status = status, updatedAt = System.currentTimeMillis())
            ?: AcademicAttendanceEntity(classSlotId = slotId, date = iso, status = status)
        db.academicDao().insertAttendance(entity)
    }

    suspend fun saveStudyPlanNote(note: StudyPlanNoteEntity): Long = db.academicDao().insertStudyNote(note)
    suspend fun deleteStudyPlanNote(note: StudyPlanNoteEntity) = db.academicDao().deleteStudyNote(note)

    suspend fun saveImportantDate(item: AcademicImportantDateEntity): Long = db.academicDao().insertImportantDate(item)
    suspend fun updateImportantDate(item: AcademicImportantDateEntity) = db.academicDao().updateImportantDate(item)
    suspend fun deleteImportantDate(item: AcademicImportantDateEntity) = db.academicDao().deleteImportantDate(item)
    suspend fun updateSyllabusModule(item: AcademicSyllabusModuleEntity) = db.academicDao().updateSyllabusModule(item)
    suspend fun updateInternalItem(item: AcademicInternalItemEntity) = db.academicDao().updateInternalItem(item)

    // Journey 2027 Prep Notes
    suspend fun saveJourneyPrepNote(note: JourneyPrepNoteEntity): Long = db.journeyPrepDao().insert(note)
    suspend fun deleteJourneyPrepNote(note: JourneyPrepNoteEntity) = db.journeyPrepDao().delete(note)

    // Backup & Restore
    suspend fun exportBackupJson(): String {
        val bundle = DayFormBackupBundle(
            preferences = prefsRepo.getSnapshot(),
            categories = db.categoryDao().getAllOnce(),
            customTaskLists = db.customTaskListDao().getAllOnce(),
            habits = db.habitDao().getAllOnce(),
            habitLogs = db.habitLogDao().getAllOnce(),
            tasks = db.taskDao().getAllOnce(),
            taskLogs = db.taskLogDao().getAllOnce(),
            subtasks = db.subtaskDao().getAllOnce(),
            routines = db.routineDao().getAllOnce(),
            routineSteps = db.routineStepDao().getAllOnce(),
            routineLogs = db.routineLogDao().getAllOnce(),
            journalEntries = db.journalDao().getAllOnce(),
            timerSessions = db.timerSessionDao().getAllOnce(),
            semesters = db.academicDao().getSemestersOnce(),
            timetableVersions = db.academicDao().getVersionsOnce(),
            classSlots = db.academicDao().getClassSlotsOnce(),
            academicExceptions = db.academicDao().getExceptionsOnce(),
            attendanceRecords = db.academicDao().getAttendanceOnce(),
            studyPlanNotes = db.academicDao().getStudyNotesOnce(),
            journeyPrepNotes = db.journeyPrepDao().getAllOnce(),
            importantDates = db.academicDao().getImportantDatesOnce(),
            courses = db.academicDao().getCoursesOnce(),
            syllabusModules = db.academicDao().getSyllabusModulesOnce(),
            internalItems = db.academicDao().getInternalItemsOnce()
        )
        return json.encodeToString(bundle)
    }

    fun parseBackupPreview(rawJson: String): Result<DayFormBackupBundle> = runCatching {
        json.decodeFromString<DayFormBackupBundle>(rawJson)
    }

    suspend fun restoreFromBackup(bundle: DayFormBackupBundle) {
        db.withTransaction {
            db.categoryDao().clearAll()
            db.customTaskListDao().clearAll()
            db.habitDao().clearAll()
            db.habitLogDao().clearAll()
            db.taskDao().clearAll()
            db.taskLogDao().clearAll()
            db.subtaskDao().clearAll()
            db.routineDao().clearAll()
            db.routineStepDao().clearAll()
            db.routineLogDao().clearAll()
            db.journalDao().clearAll()
            db.timerSessionDao().clearAll()
            db.academicDao().clearSemesters()
            db.academicDao().clearVersions()
            db.academicDao().clearClassSlots()
            db.academicDao().clearExceptions()
            db.academicDao().clearAttendance()
            db.academicDao().clearStudyNotes()
            db.journeyPrepDao().clearAll()
            db.academicDao().clearImportantDates()
            db.academicDao().clearCourses()
            db.academicDao().clearSyllabusModules()
            db.academicDao().clearInternalItems()

            val cats = bundle.categories.ifEmpty { DayFormDatabase.DEFAULT_CATEGORIES }
            db.categoryDao().insertAll(cats)
            db.customTaskListDao().insertAll(bundle.customTaskLists)
            db.habitDao().insertAll(bundle.habits)
            db.habitLogDao().insertAll(bundle.habitLogs)
            db.taskDao().insertAll(bundle.tasks)
            db.taskLogDao().insertAll(bundle.taskLogs)
            db.subtaskDao().insertAll(bundle.subtasks)
            db.routineDao().insertAll(bundle.routines)
            db.routineStepDao().insertAll(bundle.routineSteps)
            db.routineLogDao().insertAll(bundle.routineLogs)
            db.journalDao().insertAll(bundle.journalEntries)
            db.timerSessionDao().insertAll(bundle.timerSessions)
            db.academicDao().insertAllSemesters(bundle.semesters)
            db.academicDao().insertAllVersions(bundle.timetableVersions)
            db.academicDao().insertAllClassSlots(bundle.classSlots)
            db.academicDao().insertAllExceptions(bundle.academicExceptions)
            db.academicDao().insertAllAttendance(bundle.attendanceRecords)
            db.academicDao().insertAllStudyNotes(bundle.studyPlanNotes)
            db.journeyPrepDao().insertAll(bundle.journeyPrepNotes)
            if (bundle.importantDates.isNotEmpty()) db.academicDao().insertAllImportantDates(bundle.importantDates)
            if (bundle.courses.isNotEmpty()) db.academicDao().insertAllCourses(bundle.courses)
            if (bundle.syllabusModules.isNotEmpty()) db.academicDao().insertAllSyllabusModules(bundle.syllabusModules)
            if (bundle.internalItems.isNotEmpty()) db.academicDao().insertAllInternalItems(bundle.internalItems)
        }
        DayFormDatabase.seedVitWinter2027IfEmpty(db)
        prefsRepo.restoreFrom(bundle.preferences)
    }

    suspend fun exportSummaryCsv(): String {
        val habits = db.habitDao().getAllOnce()
        val logs = db.habitLogDao().getAllOnce()
        val tasks = db.taskDao().getAllOnce()
        val tLogs = db.taskLogDao().getAllOnce()
        val sessions = db.timerSessionDao().getAllOnce()
        return buildString {
            appendLine("Type,Title,Date,Status,Value,Notes")
            habits.forEach { h ->
                val hLogs = logs.filter { it.habitId == h.id }
                if (hLogs.isEmpty()) {
                    appendLine("Habit,\"${h.title.replace("\"", "\"\"")}\",${h.startDate},Active,0,\"${h.notes.replace("\"", "\"\"")}\"")
                } else {
                    hLogs.forEach { l ->
                        appendLine("HabitLog,\"${h.title.replace("\"", "\"\"")}\",${l.date},${if (l.isCompleted) "Completed" else "Partial"},${l.value},\"${l.note.replace("\"", "\"\"")}\"")
                    }
                }
            }
            tasks.forEach { t ->
                if (t.isRecurring) {
                    val recLogs = tLogs.filter { it.taskId == t.id }
                    if (recLogs.isEmpty()) {
                        appendLine("RecurringTask,\"${t.title.replace("\"", "\"\"")}\",${t.dueDate ?: ""},${t.status},${t.priority},\"${t.notes.replace("\"", "\"\"")}\"")
                    } else {
                        recLogs.forEach { l ->
                            appendLine("RecurringTaskLog,\"${t.title.replace("\"", "\"\"")}\",${l.date},${if (l.isCompleted) "Completed" else "Pending"},${t.priority},\"${t.notes.replace("\"", "\"\"")}\"")
                        }
                    }
                } else {
                    appendLine("Task,\"${t.title.replace("\"", "\"\"")}\",${t.dueDate ?: ""},${t.status},${t.priority},\"${t.notes.replace("\"", "\"\"")}\"")
                }
            }
            sessions.forEach { s ->
                appendLine("Timer,\"${s.linkedLabel ?: s.mode}\",${s.date},Completed,${s.durationSeconds}s,")
            }
        }
    }
}
