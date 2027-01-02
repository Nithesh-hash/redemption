package com.dayform.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val colorKey: String,
    val iconKey: String,
    val isDefault: Boolean = false,
    val sortOrder: Int = 0
)

@Serializable
@Entity(tableName = "custom_task_lists")
data class CustomTaskListEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val categoryId: Long? = null,
    val colorKey: String = "burgundy",
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val notes: String = "",
    val isPositive: Boolean = true,
    val scheduleType: String = "DAILY", // DAILY, WEEKLY, MONTHLY, CUSTOM
    val scheduleDaysJson: String = "[]", // JSON list of ints (1..7 or 1..31)
    val customIntervalDays: Int = 2,
    val goalType: String = "YES_NO", // YES_NO, NUMERICAL, DURATION, REPETITION, QUANTITY
    val targetValue: Float = 1f,
    val unit: String = "",
    val colorKey: String = "lavender",
    val iconKey: String = "sparkle",
    val categoryId: Long? = null,
    val remindersJson: String = "[]", // JSON list of HH:mm
    val startDate: String, // ISO yyyy-MM-dd
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "habit_logs")
data class HabitLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val habitId: Long,
    val date: String, // ISO yyyy-MM-dd
    val value: Float = 0f,
    val isCompleted: Boolean = false,
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val notes: String = "",
    val isRecurring: Boolean = false,
    val recurrenceType: String = "NONE", // NONE, DAILY, WEEKLY, MONTHLY, CUSTOM
    val recurrenceIntervalDays: Int = 1,
    val recurrenceDaysJson: String = "[]",
    val dueDate: String? = null, // ISO yyyy-MM-dd
    val dueTime: String? = null, // HH:mm
    val remindersJson: String = "[]", // JSON list of HH:mm
    val priority: String = "MEDIUM", // LOW, MEDIUM, HIGH, URGENT
    val status: String = "PENDING", // PENDING, IN_PROGRESS, COMPLETED, ARCHIVED
    val categoryId: Long? = null,
    val customListId: Long? = null,
    val completedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "task_logs")
data class TaskLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val taskId: Long,
    val date: String, // ISO yyyy-MM-dd
    val isCompleted: Boolean = false,
    val completedAt: Long? = null
)

@Serializable
@Entity(tableName = "subtasks")
data class SubtaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val taskId: Long,
    val title: String,
    val isCompleted: Boolean = false,
    val sortOrder: Int = 0
)

@Serializable
@Entity(tableName = "routines")
data class RoutineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val routineType: String = "MORNING", // MORNING, NIGHT, STUDY, FITNESS, WEEKEND, CUSTOM
    val scheduledTime: String? = null, // HH:mm
    val remindersJson: String = "[]",
    val colorKey: String = "mustard",
    val iconKey: String = "sun",
    val daysOfWeekJson: String = "[1,2,3,4,5,6,7]",
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "routine_steps")
data class RoutineStepEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val routineId: Long,
    val title: String,
    val estimatedMinutes: Int = 10,
    val sortOrder: Int = 0,
    val colorKey: String = "teal"
)

@Serializable
@Entity(tableName = "routine_logs")
data class RoutineLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val routineId: Long,
    val date: String, // ISO yyyy-MM-dd
    val completedStepIdsJson: String = "[]",
    val isCompleted: Boolean = false,
    val completedAt: Long? = null
)

@Serializable
@Entity(tableName = "journal_entries")
data class JournalEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val date: String, // ISO yyyy-MM-dd
    val title: String = "",
    val notes: String = "",
    val reflection: String = "",
    val highlightsJson: String = "[]",
    val mood: String? = null,
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "timer_sessions")
data class TimerSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val mode: String, // POMODORO, COUNTDOWN, STOPWATCH, INTERVAL, FOCUS
    val durationSeconds: Int,
    val linkedHabitId: Long? = null,
    val linkedTaskId: Long? = null,
    val linkedLabel: String? = null,
    val date: String, // ISO yyyy-MM-dd
    val completedAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "academic_semesters")
data class AcademicSemesterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val startDate: String, // ISO yyyy-MM-dd
    val endDate: String, // ISO yyyy-MM-dd
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "timetable_versions")
data class TimetableVersionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val semesterId: Long,
    val name: String,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "academic_class_slots")
data class AcademicClassSlotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val semesterId: Long,
    val versionId: Long,
    val courseCode: String,
    val courseTitle: String,
    val slotCode: String = "",
    val roomNumber: String = "",
    val dayOfWeek: Int, // 1=Monday .. 7=Sunday
    val startTime: String, // HH:mm
    val endTime: String, // HH:mm
    val colorKey: String = "cobalt",
    val reminderMinutesBefore: Int = 10,
    val trackAttendance: Boolean = true
)

@Serializable
@Entity(tableName = "academic_exceptions")
data class AcademicExceptionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val semesterId: Long,
    val date: String, // ISO yyyy-MM-dd
    val exceptionType: String, // HOLIDAY, SPECIAL_CLASS
    val title: String,
    val courseCode: String = "",
    val roomNumber: String = "",
    val startTime: String? = null,
    val endTime: String? = null,
    val notes: String = ""
)

@Serializable
@Entity(tableName = "academic_attendance")
data class AcademicAttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val classSlotId: Long,
    val date: String, // ISO yyyy-MM-dd
    val status: String, // PRESENT, ABSENT, CANCELLED
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "study_plan_notes")
data class StudyPlanNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val semesterId: Long,
    val dayOfWeek: Int,
    val startTime: String,
    val endTime: String,
    val planTitle: String,
    val notes: String = ""
)

@Serializable
@Entity(tableName = "journey_prep_notes")
data class JourneyPrepNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val content: String = "",
    val isDone: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "academic_important_dates")
data class AcademicImportantDateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val dateLabel: String,
    val startDateIso: String,
    val endDateIso: String,
    val title: String,
    val tag: String = "Academic", // Holiday, Exam, Registration, Event, Academic
    val isChecked: Boolean = false,
    val sortOrder: Int = 0
)

@Serializable
@Entity(tableName = "academic_courses")
data class AcademicCourseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val courseCode: String,
    val courseTitle: String,
    val courseType: String,
    val credits: String,
    val category: String,
    val courseOption: String,
    val classId: String,
    val slotVenue: String,
    val faculty: String,
    val colorKey: String = "cobalt"
)

@Serializable
@Entity(tableName = "academic_syllabus_modules")
data class AcademicSyllabusModuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val courseCode: String,
    val moduleTitle: String,
    val topicsText: String,
    val isCompleted: Boolean = false,
    val sortOrder: Int = 0
)

@Serializable
@Entity(tableName = "academic_internal_items")
data class AcademicInternalItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val courseCode: String,
    val courseTitle: String,
    val totalMax: Int,
    val itemName: String,
    val maxMarks: Float,
    val scoredMarks: Float? = null,
    val isCompleted: Boolean = false,
    val sortOrder: Int = 0
)
