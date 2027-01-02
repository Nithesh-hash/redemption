package com.dayform.app.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dayform.app.DayFormApplication
import com.dayform.app.academic.ExtractedClassDraft
import com.dayform.app.academic.VitTimetableParser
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
import com.dayform.app.data.preferences.FontSizeOption
import com.dayform.app.data.preferences.UserPreferences
import com.dayform.app.domain.DayFormClock
import com.dayform.app.notifications.ReminderScheduler
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class TimerMode(val label: String) {
    POMODORO("Pomodoro"),
    COUNTDOWN("Countdown"),
    STOPWATCH("Stopwatch"),
    INTERVAL("Interval"),
    FOCUS("Focus Session")
}

data class TimerUiState(
    val mode: TimerMode = TimerMode.POMODORO,
    val isRunning: Boolean = false,
    val pomodoroWorkMinutes: Int = 25,
    val pomodoroBreakMinutes: Int = 5,
    val countdownMinutes: Int = 20,
    val intervalWorkSeconds: Int = 45,
    val intervalRestSeconds: Int = 15,
    val intervalTotalRounds: Int = 6,
    val currentRound: Int = 1,
    val isBreakPhase: Boolean = false,
    val elapsedSeconds: Int = 0,
    val targetSeconds: Int = 25 * 60,
    val linkedHabitId: Long? = null,
    val linkedTaskId: Long? = null,
    val linkedLabel: String? = null
) {
    val displaySeconds: Int
        get() = when (mode) {
            TimerMode.STOPWATCH -> elapsedSeconds
            else -> (targetSeconds - elapsedSeconds).coerceAtLeast(0)
        }

    val progress: Float
        get() = when (mode) {
            TimerMode.STOPWATCH -> ((elapsedSeconds % 60) / 60f)
            else -> if (targetSeconds <= 0) 0f else (elapsedSeconds.toFloat() / targetSeconds.toFloat()).coerceIn(0f, 1f)
        }
}

data class TimetableImportState(
    val isProcessing: Boolean = false,
    val selectedUris: List<Uri> = emptyList(),
    val drafts: List<ExtractedClassDraft> = emptyList(),
    val rawOcrText: String = "",
    val errorMessage: String? = null
)

class DayFormViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as DayFormApplication
    private val repo = app.container.repository
    private val prefsRepo = app.container.preferencesRepository

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        UserPreferences()
    )

    private val _initialOnboardingCompleted = MutableStateFlow<Boolean?>(null)
    val initialOnboardingCompleted: StateFlow<Boolean?> = _initialOnboardingCompleted.asStateFlow()

    init {
        viewModelScope.launch {
            _initialOnboardingCompleted.value = prefsRepo.getSnapshot().onboardingCompleted
        }
    }

    val today: StateFlow<LocalDate> = preferences
        .map { DayFormClock.effectiveToday(it.customDayStartHour) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            DayFormClock.effectiveToday(0)
        )

    private val _selectedDate = MutableStateFlow(DayFormClock.effectiveToday(0))
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    private val _appUnlocked = MutableStateFlow(false)
    val appUnlocked: StateFlow<Boolean> = _appUnlocked.asStateFlow()

    val categories: StateFlow<List<CategoryEntity>> = repo.categories.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val customLists: StateFlow<List<CustomTaskListEntity>> = repo.customTaskLists.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val habits: StateFlow<List<HabitEntity>> = repo.habits.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val habitLogs: StateFlow<List<HabitLogEntity>> = repo.habitLogs.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val tasks: StateFlow<List<TaskEntity>> = repo.tasks.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val taskLogs: StateFlow<List<TaskLogEntity>> = repo.taskLogs.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val subtasks: StateFlow<List<SubtaskEntity>> = repo.subtasks.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val routines: StateFlow<List<RoutineEntity>> = repo.routines.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val routineSteps: StateFlow<List<RoutineStepEntity>> = repo.routineSteps.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val routineLogs: StateFlow<List<RoutineLogEntity>> = repo.routineLogs.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val journalEntries: StateFlow<List<JournalEntryEntity>> = repo.journalEntries.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val timerSessions: StateFlow<List<TimerSessionEntity>> = repo.timerSessions.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val semesters: StateFlow<List<AcademicSemesterEntity>> = repo.semesters.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val timetableVersions: StateFlow<List<TimetableVersionEntity>> = repo.timetableVersions.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val classSlots: StateFlow<List<AcademicClassSlotEntity>> = repo.classSlots.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val academicExceptions: StateFlow<List<AcademicExceptionEntity>> = repo.academicExceptions.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val attendanceRecords: StateFlow<List<AcademicAttendanceEntity>> = repo.attendanceRecords.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val studyPlanNotes: StateFlow<List<StudyPlanNoteEntity>> = repo.studyPlanNotes.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val journeyPrepNotes: StateFlow<List<JourneyPrepNoteEntity>> = repo.journeyPrepNotes.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val importantDates: StateFlow<List<AcademicImportantDateEntity>> = repo.importantDates.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val courses: StateFlow<List<AcademicCourseEntity>> = repo.courses.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val syllabusModules: StateFlow<List<AcademicSyllabusModuleEntity>> = repo.syllabusModules.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val internalItems: StateFlow<List<AcademicInternalItemEntity>> = repo.internalItems.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )

    private val _timerState = MutableStateFlow(TimerUiState())
    val timerState: StateFlow<TimerUiState> = _timerState.asStateFlow()
    private var timerJob: Job? = null

    private val _importState = MutableStateFlow(TimetableImportState())
    val importState: StateFlow<TimetableImportState> = _importState.asStateFlow()

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun unlockWithPin(pin: String): Boolean {
        val ok = prefsRepo.verifyPin(pin, preferences.value.appLockPinHash)
        if (ok) _appUnlocked.value = true
        return ok
    }

    fun completeOnboarding() {
        viewModelScope.launch { prefsRepo.setOnboardingCompleted(true) }
    }

    // Preferences actions
    fun setAccentKey(key: String) = viewModelScope.launch { prefsRepo.setAccentKey(key) }
    fun setFontSize(option: FontSizeOption) = viewModelScope.launch { prefsRepo.setFontSize(option) }
    fun setNotificationsEnabled(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setNotificationsEnabled(enabled)
        ReminderScheduler.enqueueRescheduleAll(app)
    }

    fun setQuietHours(enabled: Boolean, start: String, end: String) = viewModelScope.launch {
        prefsRepo.setQuietHours(enabled, start, end)
    }

    fun setWeekStartDay(day: Int) = viewModelScope.launch { prefsRepo.setWeekStartDay(day) }
    fun setUse24HourFormat(use24: Boolean) = viewModelScope.launch { prefsRepo.setUse24HourFormat(use24) }
    fun setCustomDayStartHour(hour: Int) = viewModelScope.launch {
        prefsRepo.setCustomDayStartHour(hour)
        _selectedDate.value = DayFormClock.effectiveToday(hour)
    }

    fun setAppLock(enabled: Boolean, pinPlain: String? = null) = viewModelScope.launch {
        prefsRepo.setAppLock(enabled, pinPlain)
        if (!enabled) _appUnlocked.value = true
    }

    fun setUpdateUrl(url: String) = viewModelScope.launch {
        prefsRepo.setUpdateUrl(url)
    }

    // Categories & Lists
    fun saveCategory(category: CategoryEntity) = viewModelScope.launch { repo.saveCategory(category) }
    fun deleteCategory(category: CategoryEntity) = viewModelScope.launch { repo.deleteCategory(category) }
    fun saveCustomList(list: CustomTaskListEntity) = viewModelScope.launch { repo.saveCustomList(list) }
    fun deleteCustomList(list: CustomTaskListEntity) = viewModelScope.launch { repo.deleteCustomList(list) }

    // Habits
    fun saveHabit(habit: HabitEntity) = viewModelScope.launch {
        repo.saveHabit(habit)
        ReminderScheduler.enqueueRescheduleAll(app)
    }

    fun archiveHabit(habit: HabitEntity, archived: Boolean) = viewModelScope.launch {
        repo.archiveHabit(habit, archived)
        ReminderScheduler.enqueueRescheduleAll(app)
    }

    fun deleteHabit(habit: HabitEntity) = viewModelScope.launch {
        repo.deleteHabit(habit)
        ReminderScheduler.enqueueRescheduleAll(app)
    }

    fun toggleHabitCompletion(habit: HabitEntity, date: LocalDate) = viewModelScope.launch {
        repo.toggleHabitCompletion(habit, date, today.value)
        ReminderScheduler.enqueueRescheduleAll(app)
    }

    fun incrementHabitValue(habit: HabitEntity, delta: Float, date: LocalDate) = viewModelScope.launch {
        repo.incrementHabitValue(habit, delta, date, today.value)
    }

    fun logHabitExplicit(habit: HabitEntity, date: LocalDate, value: Float, completed: Boolean, note: String) =
        viewModelScope.launch {
            repo.logHabitProgress(habit, date, today.value, value, completed, note)
        }

    // Tasks
    fun saveTaskWithSubtasks(task: TaskEntity, subtaskTitles: List<String>) = viewModelScope.launch {
        repo.saveTaskWithSubtasks(task, subtaskTitles)
        ReminderScheduler.enqueueRescheduleAll(app)
    }

    fun updateTask(task: TaskEntity) = viewModelScope.launch {
        repo.updateTask(task)
        ReminderScheduler.enqueueRescheduleAll(app)
    }

    fun toggleTaskCompleted(task: TaskEntity, date: LocalDate = today.value) = viewModelScope.launch {
        repo.toggleTaskCompleted(task, date, today.value)
        ReminderScheduler.enqueueRescheduleAll(app)
    }

    fun toggleSubtask(subtask: SubtaskEntity) = viewModelScope.launch { repo.toggleSubtask(subtask) }

    fun deleteTask(task: TaskEntity) = viewModelScope.launch {
        repo.deleteTask(task)
        ReminderScheduler.enqueueRescheduleAll(app)
    }

    // Routines
    fun saveRoutineWithSteps(routine: RoutineEntity, steps: List<Pair<String, Int>>) = viewModelScope.launch {
        repo.saveRoutineWithSteps(routine, steps)
        ReminderScheduler.enqueueRescheduleAll(app)
    }

    fun toggleRoutineStep(routineId: Long, stepId: Long, allStepIds: List<Long>, date: LocalDate) =
        viewModelScope.launch {
            repo.toggleRoutineStep(routineId, stepId, allStepIds, date, today.value)
        }

    fun deleteRoutine(routine: RoutineEntity) = viewModelScope.launch {
        repo.deleteRoutine(routine)
        ReminderScheduler.enqueueRescheduleAll(app)
    }

    // Journal
    fun saveJournalEntry(entry: JournalEntryEntity) = viewModelScope.launch { repo.saveJournalEntry(entry) }
    fun deleteJournalEntry(entry: JournalEntryEntity) = viewModelScope.launch { repo.deleteJournalEntry(entry) }

    // Timer Logic
    fun setTimerMode(mode: TimerMode) {
        timerJob?.cancel()
        val state = _timerState.value
        val target = when (mode) {
            TimerMode.POMODORO -> state.pomodoroWorkMinutes * 60
            TimerMode.COUNTDOWN -> state.countdownMinutes * 60
            TimerMode.STOPWATCH -> 0
            TimerMode.INTERVAL -> state.intervalWorkSeconds
            TimerMode.FOCUS -> 45 * 60
        }
        _timerState.value = state.copy(
            mode = mode,
            isRunning = false,
            isBreakPhase = false,
            currentRound = 1,
            elapsedSeconds = 0,
            targetSeconds = target
        )
    }

    fun updateTimerConfig(
        pomodoroWorkMin: Int? = null,
        pomodoroBreakMin: Int? = null,
        countdownMin: Int? = null,
        intervalWorkSec: Int? = null,
        intervalRestSec: Int? = null,
        intervalRounds: Int? = null
    ) {
        val current = _timerState.value
        if (current.isRunning) return
        val updated = current.copy(
            pomodoroWorkMinutes = pomodoroWorkMin ?: current.pomodoroWorkMinutes,
            pomodoroBreakMinutes = pomodoroBreakMin ?: current.pomodoroBreakMinutes,
            countdownMinutes = countdownMin ?: current.countdownMinutes,
            intervalWorkSeconds = intervalWorkSec ?: current.intervalWorkSeconds,
            intervalRestSeconds = intervalRestSec ?: current.intervalRestSeconds,
            intervalTotalRounds = intervalRounds ?: current.intervalTotalRounds
        )
        val newTarget = when (updated.mode) {
            TimerMode.POMODORO -> updated.pomodoroWorkMinutes * 60
            TimerMode.COUNTDOWN -> updated.countdownMinutes * 60
            TimerMode.STOPWATCH -> 0
            TimerMode.INTERVAL -> updated.intervalWorkSeconds
            TimerMode.FOCUS -> 45 * 60
        }
        _timerState.value = updated.copy(elapsedSeconds = 0, targetSeconds = newTarget)
    }

    fun linkTimerActivity(habit: HabitEntity? = null, task: TaskEntity? = null) {
        _timerState.update {
            it.copy(
                linkedHabitId = habit?.id,
                linkedTaskId = task?.id,
                linkedLabel = habit?.title ?: task?.title
            )
        }
    }

    fun toggleTimerRunning() {
        val current = _timerState.value
        if (current.isRunning) {
            timerJob?.cancel()
            _timerState.update { it.copy(isRunning = false) }
        } else {
            _timerState.update { it.copy(isRunning = true) }
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (true) {
                    delay(1000L)
                    val s = _timerState.value
                    if (!s.isRunning) break
                    if (s.mode == TimerMode.STOPWATCH) {
                        _timerState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
                    } else {
                        val nextElapsed = s.elapsedSeconds + 1
                        if (nextElapsed >= s.targetSeconds) {
                            onTimerPhaseCompleted(s)
                        } else {
                            _timerState.update { it.copy(elapsedSeconds = nextElapsed) }
                        }
                    }
                }
            }
        }
    }

    fun resetTimer(saveStopwatchIfNonZero: Boolean = false) {
        val current = _timerState.value
        timerJob?.cancel()
        if (saveStopwatchIfNonZero && current.elapsedSeconds >= 10) {
            saveTimerRecord(current.mode, current.elapsedSeconds, current)
        }
        val resetTarget = when (current.mode) {
            TimerMode.POMODORO -> current.pomodoroWorkMinutes * 60
            TimerMode.COUNTDOWN -> current.countdownMinutes * 60
            TimerMode.STOPWATCH -> 0
            TimerMode.INTERVAL -> current.intervalWorkSeconds
            TimerMode.FOCUS -> 45 * 60
        }
        _timerState.value = current.copy(
            isRunning = false,
            isBreakPhase = false,
            currentRound = 1,
            elapsedSeconds = 0,
            targetSeconds = resetTarget
        )
    }

    private fun onTimerPhaseCompleted(s: TimerUiState) {
        if (!s.isBreakPhase) {
            saveTimerRecord(s.mode, s.targetSeconds, s)
        }
        when (s.mode) {
            TimerMode.POMODORO -> {
                val nextBreak = !s.isBreakPhase
                _timerState.update {
                    it.copy(
                        isRunning = false,
                        isBreakPhase = nextBreak,
                        elapsedSeconds = 0,
                        targetSeconds = if (nextBreak) it.pomodoroBreakMinutes * 60 else it.pomodoroWorkMinutes * 60
                    )
                }
                timerJob?.cancel()
            }
            TimerMode.INTERVAL -> {
                if (!s.isBreakPhase) {
                    _timerState.update {
                        it.copy(
                            isBreakPhase = true,
                            elapsedSeconds = 0,
                            targetSeconds = it.intervalRestSeconds
                        )
                    }
                } else if (s.currentRound < s.intervalTotalRounds) {
                    _timerState.update {
                        it.copy(
                            isBreakPhase = false,
                            currentRound = it.currentRound + 1,
                            elapsedSeconds = 0,
                            targetSeconds = it.intervalWorkSeconds
                        )
                    }
                } else {
                    timerJob?.cancel()
                    _timerState.update {
                        it.copy(
                            isRunning = false,
                            isBreakPhase = false,
                            currentRound = 1,
                            elapsedSeconds = 0,
                            targetSeconds = it.intervalWorkSeconds
                        )
                    }
                }
            }
            else -> {
                timerJob?.cancel()
                _timerState.update { it.copy(isRunning = false, elapsedSeconds = 0) }
            }
        }
    }

    private fun saveTimerRecord(mode: TimerMode, seconds: Int, state: TimerUiState) {
        viewModelScope.launch {
            repo.saveTimerSession(
                TimerSessionEntity(
                    mode = mode.name,
                    durationSeconds = seconds,
                    linkedHabitId = state.linkedHabitId,
                    linkedTaskId = state.linkedTaskId,
                    linkedLabel = state.linkedLabel,
                    date = DayFormClock.formatIso(today.value)
                )
            )
        }
    }

    fun deleteTimerSession(session: TimerSessionEntity) = viewModelScope.launch {
        repo.deleteTimerSession(session)
    }

    // Academic Planner & OCR Import
    fun createSemester(name: String, start: String, end: String) = viewModelScope.launch {
        repo.createSemester(name, start, end, activate = true)
    }

    fun setActiveSemester(semester: AcademicSemesterEntity) = viewModelScope.launch {
        repo.setActiveSemester(semester)
        ReminderScheduler.enqueueRescheduleAll(app)
    }

    fun createTimetableVersion(semesterId: Long, name: String) = viewModelScope.launch {
        repo.createTimetableVersion(semesterId, name)
        ReminderScheduler.enqueueRescheduleAll(app)
    }

    fun activateTimetableVersion(semesterId: Long, versionId: Long) = viewModelScope.launch {
        repo.activateTimetableVersion(semesterId, versionId)
        ReminderScheduler.enqueueRescheduleAll(app)
    }

    fun saveClassSlot(slot: AcademicClassSlotEntity) = viewModelScope.launch {
        repo.saveClassSlot(slot)
        ReminderScheduler.enqueueRescheduleAll(app)
    }

    fun deleteClassSlot(slot: AcademicClassSlotEntity) = viewModelScope.launch {
        repo.deleteClassSlot(slot)
        ReminderScheduler.enqueueRescheduleAll(app)
    }

    fun saveAcademicException(exception: AcademicExceptionEntity) = viewModelScope.launch {
        repo.saveAcademicException(exception)
        ReminderScheduler.enqueueRescheduleAll(app)
    }

    fun deleteAcademicException(exception: AcademicExceptionEntity) = viewModelScope.launch {
        repo.deleteAcademicException(exception)
        ReminderScheduler.enqueueRescheduleAll(app)
    }

    fun recordAttendance(slotId: Long, date: LocalDate, status: String) = viewModelScope.launch {
        repo.recordAttendance(slotId, date, status)
    }

    fun saveStudyPlanNote(note: StudyPlanNoteEntity) = viewModelScope.launch {
        repo.saveStudyPlanNote(note)
    }

    fun deleteStudyPlanNote(note: StudyPlanNoteEntity) = viewModelScope.launch {
        repo.deleteStudyPlanNote(note)
    }

    fun toggleImportantDate(item: AcademicImportantDateEntity) = viewModelScope.launch {
        repo.updateImportantDate(item.copy(isChecked = !item.isChecked))
    }

    fun saveImportantDate(item: AcademicImportantDateEntity) = viewModelScope.launch {
        repo.saveImportantDate(item)
    }

    fun deleteImportantDate(item: AcademicImportantDateEntity) = viewModelScope.launch {
        repo.deleteImportantDate(item)
    }

    fun toggleSyllabusModule(item: AcademicSyllabusModuleEntity) = viewModelScope.launch {
        repo.updateSyllabusModule(item.copy(isCompleted = !item.isCompleted))
    }

    fun toggleInternalItem(item: AcademicInternalItemEntity) = viewModelScope.launch {
        repo.updateInternalItem(item.copy(isCompleted = !item.isCompleted))
    }

    fun updateInternalScore(item: AcademicInternalItemEntity, scored: Float?) = viewModelScope.launch {
        repo.updateInternalItem(
            item.copy(
                scoredMarks = scored,
                isCompleted = scored != null || item.isCompleted
            )
        )
    }

    fun processTimetableImages(uris: List<Uri>) {
        if (uris.isEmpty()) return
        _importState.value = TimetableImportState(isProcessing = true, selectedUris = uris)
        viewModelScope.launch {
            runCatching { VitTimetableParser.recognizeFromUris(app, uris) }
                .onSuccess { result ->
                    _importState.value = TimetableImportState(
                        isProcessing = false,
                        selectedUris = uris,
                        drafts = result.drafts,
                        rawOcrText = result.rawText,
                        errorMessage = if (result.drafts.isEmpty()) {
                            "No structured timetable slots were automatically matched. You can review the extracted OCR text below and add slots manually."
                        } else null
                    )
                }
                .onFailure { err ->
                    _importState.value = TimetableImportState(
                        isProcessing = false,
                        selectedUris = uris,
                        errorMessage = err.localizedMessage ?: "Failed to read timetable image."
                    )
                }
        }
    }

    fun updateImportDraft(updated: ExtractedClassDraft) {
        _importState.update { state ->
            state.copy(drafts = state.drafts.map { if (it.tempId == updated.tempId) updated else it })
        }
    }

    fun addEmptyImportDraft() {
        _importState.update { state ->
            state.copy(
                drafts = state.drafts + ExtractedClassDraft(
                    tempId = "manual_${System.nanoTime()}",
                    dayOfWeek = 1,
                    startTime = "09:00",
                    endTime = "09:50",
                    courseCode = "",
                    courseTitle = "",
                    slotCode = "",
                    roomNumber = ""
                )
            )
        }
    }

    fun removeImportDraft(tempId: String) {
        _importState.update { state ->
            state.copy(drafts = state.drafts.filterNot { it.tempId == tempId })
        }
    }

    fun commitImportedDrafts(semesterId: Long, versionId: Long, onDone: () -> Unit) {
        val drafts = _importState.value.drafts.filter { it.courseTitle.isNotBlank() || it.courseCode.isNotBlank() }
        if (drafts.isEmpty()) return
        viewModelScope.launch {
            val entities = drafts.map {
                AcademicClassSlotEntity(
                    semesterId = semesterId,
                    versionId = versionId,
                    courseCode = it.courseCode.ifBlank { "COURSE" },
                    courseTitle = it.courseTitle.ifBlank { it.courseCode },
                    slotCode = it.slotCode,
                    roomNumber = it.roomNumber,
                    dayOfWeek = it.dayOfWeek,
                    startTime = it.startTime,
                    endTime = it.endTime,
                    colorKey = it.colorKey
                )
            }
            repo.saveClassSlots(entities)
            _importState.value = TimetableImportState()
            ReminderScheduler.enqueueRescheduleAll(app)
            onDone()
        }
    }

    fun clearImportState() {
        _importState.value = TimetableImportState()
    }

    // Journey 2027 Prep Notes
    fun saveJourneyPrepNote(note: JourneyPrepNoteEntity) = viewModelScope.launch { repo.saveJourneyPrepNote(note) }
    fun deleteJourneyPrepNote(note: JourneyPrepNoteEntity) = viewModelScope.launch { repo.deleteJourneyPrepNote(note) }

    // Backup & Restore
    suspend fun exportBackupJson(): String = repo.exportBackupJson()
    suspend fun exportCsv(): String = repo.exportSummaryCsv()
    fun parseBackupPreview(raw: String): Result<DayFormBackupBundle> = repo.parseBackupPreview(raw)
    suspend fun restoreBackup(bundle: DayFormBackupBundle) {
        repo.restoreFromBackup(bundle)
        ReminderScheduler.enqueueRescheduleAll(app)
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
