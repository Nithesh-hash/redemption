package com.dayform.app.data.backup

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
import com.dayform.app.data.preferences.UserPreferences
import kotlinx.serialization.Serializable

@Serializable
data class DayFormBackupBundle(
    val schemaVersion: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val preferences: UserPreferences = UserPreferences(),
    val categories: List<CategoryEntity> = emptyList(),
    val customTaskLists: List<CustomTaskListEntity> = emptyList(),
    val habits: List<HabitEntity> = emptyList(),
    val habitLogs: List<HabitLogEntity> = emptyList(),
    val tasks: List<TaskEntity> = emptyList(),
    val taskLogs: List<TaskLogEntity> = emptyList(),
    val subtasks: List<SubtaskEntity> = emptyList(),
    val routines: List<RoutineEntity> = emptyList(),
    val routineSteps: List<RoutineStepEntity> = emptyList(),
    val routineLogs: List<RoutineLogEntity> = emptyList(),
    val journalEntries: List<JournalEntryEntity> = emptyList(),
    val timerSessions: List<TimerSessionEntity> = emptyList(),
    val semesters: List<AcademicSemesterEntity> = emptyList(),
    val timetableVersions: List<TimetableVersionEntity> = emptyList(),
    val classSlots: List<AcademicClassSlotEntity> = emptyList(),
    val academicExceptions: List<AcademicExceptionEntity> = emptyList(),
    val attendanceRecords: List<AcademicAttendanceEntity> = emptyList(),
    val studyPlanNotes: List<StudyPlanNoteEntity> = emptyList(),
    val journeyPrepNotes: List<JourneyPrepNoteEntity> = emptyList(),
    val importantDates: List<AcademicImportantDateEntity> = emptyList(),
    val courses: List<AcademicCourseEntity> = emptyList(),
    val syllabusModules: List<AcademicSyllabusModuleEntity> = emptyList(),
    val internalItems: List<AcademicInternalItemEntity> = emptyList()
)
