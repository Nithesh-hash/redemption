package com.dayform.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, id ASC")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, id ASC")
    suspend fun getAllOnce(): List<CategoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CategoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<CategoryEntity>)

    @Update
    suspend fun update(category: CategoryEntity)

    @Delete
    suspend fun delete(category: CategoryEntity)

    @Query("DELETE FROM categories")
    suspend fun clearAll()
}

@Dao
interface CustomTaskListDao {
    @Query("SELECT * FROM custom_task_lists ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<CustomTaskListEntity>>

    @Query("SELECT * FROM custom_task_lists")
    suspend fun getAllOnce(): List<CustomTaskListEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(list: CustomTaskListEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(lists: List<CustomTaskListEntity>)

    @Update
    suspend fun update(list: CustomTaskListEntity)

    @Delete
    suspend fun delete(list: CustomTaskListEntity)

    @Query("DELETE FROM custom_task_lists")
    suspend fun clearAll()
}

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits ORDER BY isArchived ASC, createdAt DESC")
    fun observeAll(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits")
    suspend fun getAllOnce(): List<HabitEntity>

    @Query("SELECT * FROM habits WHERE id = :id")
    fun observeById(id: Long): Flow<HabitEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(habit: HabitEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(habits: List<HabitEntity>)

    @Update
    suspend fun update(habit: HabitEntity)

    @Delete
    suspend fun delete(habit: HabitEntity)

    @Query("DELETE FROM habits")
    suspend fun clearAll()
}

@Dao
interface HabitLogDao {
    @Query("SELECT * FROM habit_logs ORDER BY date DESC")
    fun observeAll(): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs")
    suspend fun getAllOnce(): List<HabitLogEntity>

    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId ORDER BY date DESC")
    fun observeForHabit(habitId: Long): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId AND date = :date LIMIT 1")
    suspend fun getForHabitAndDate(habitId: Long, date: String): HabitLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: HabitLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<HabitLogEntity>)

    @Update
    suspend fun update(log: HabitLogEntity)

    @Query("DELETE FROM habit_logs WHERE habitId = :habitId")
    suspend fun deleteForHabit(habitId: Long)

    @Query("DELETE FROM habit_logs")
    suspend fun clearAll()
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks")
    suspend fun getAllOnce(): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: TaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tasks: List<TaskEntity>)

    @Update
    suspend fun update(task: TaskEntity)

    @Delete
    suspend fun delete(task: TaskEntity)

    @Query("DELETE FROM tasks")
    suspend fun clearAll()
}

@Dao
interface TaskLogDao {
    @Query("SELECT * FROM task_logs ORDER BY date DESC")
    fun observeAll(): Flow<List<TaskLogEntity>>

    @Query("SELECT * FROM task_logs")
    suspend fun getAllOnce(): List<TaskLogEntity>

    @Query("SELECT * FROM task_logs WHERE taskId = :taskId AND date = :date LIMIT 1")
    suspend fun getForTaskAndDate(taskId: Long, date: String): TaskLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: TaskLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<TaskLogEntity>)

    @Query("DELETE FROM task_logs WHERE taskId = :taskId")
    suspend fun deleteForTask(taskId: Long)

    @Query("DELETE FROM task_logs")
    suspend fun clearAll()
}

@Dao
interface SubtaskDao {
    @Query("SELECT * FROM subtasks ORDER BY sortOrder ASC, id ASC")
    fun observeAll(): Flow<List<SubtaskEntity>>

    @Query("SELECT * FROM subtasks")
    suspend fun getAllOnce(): List<SubtaskEntity>

    @Query("SELECT * FROM subtasks WHERE taskId = :taskId ORDER BY sortOrder ASC, id ASC")
    suspend fun getForTask(taskId: Long): List<SubtaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(subtask: SubtaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(subtasks: List<SubtaskEntity>)

    @Update
    suspend fun update(subtask: SubtaskEntity)

    @Query("DELETE FROM subtasks WHERE taskId = :taskId")
    suspend fun deleteForTask(taskId: Long)

    @Query("DELETE FROM subtasks")
    suspend fun clearAll()
}

@Dao
interface RoutineDao {
    @Query("SELECT * FROM routines ORDER BY isArchived ASC, createdAt DESC")
    fun observeAll(): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM routines")
    suspend fun getAllOnce(): List<RoutineEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(routine: RoutineEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(routines: List<RoutineEntity>)

    @Update
    suspend fun update(routine: RoutineEntity)

    @Delete
    suspend fun delete(routine: RoutineEntity)

    @Query("DELETE FROM routines")
    suspend fun clearAll()
}

@Dao
interface RoutineStepDao {
    @Query("SELECT * FROM routine_steps ORDER BY sortOrder ASC, id ASC")
    fun observeAll(): Flow<List<RoutineStepEntity>>

    @Query("SELECT * FROM routine_steps")
    suspend fun getAllOnce(): List<RoutineStepEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(step: RoutineStepEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(steps: List<RoutineStepEntity>)

    @Query("DELETE FROM routine_steps WHERE routineId = :routineId")
    suspend fun deleteForRoutine(routineId: Long)

    @Query("DELETE FROM routine_steps")
    suspend fun clearAll()
}

@Dao
interface RoutineLogDao {
    @Query("SELECT * FROM routine_logs ORDER BY date DESC")
    fun observeAll(): Flow<List<RoutineLogEntity>>

    @Query("SELECT * FROM routine_logs")
    suspend fun getAllOnce(): List<RoutineLogEntity>

    @Query("SELECT * FROM routine_logs WHERE routineId = :routineId AND date = :date LIMIT 1")
    suspend fun getForRoutineAndDate(routineId: Long, date: String): RoutineLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: RoutineLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<RoutineLogEntity>)

    @Query("DELETE FROM routine_logs WHERE routineId = :routineId")
    suspend fun deleteForRoutine(routineId: Long)

    @Query("DELETE FROM routine_logs")
    suspend fun clearAll()
}

@Dao
interface JournalDao {
    @Query("SELECT * FROM journal_entries ORDER BY date DESC, updatedAt DESC")
    fun observeAll(): Flow<List<JournalEntryEntity>>

    @Query("SELECT * FROM journal_entries")
    suspend fun getAllOnce(): List<JournalEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: JournalEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<JournalEntryEntity>)

    @Update
    suspend fun update(entry: JournalEntryEntity)

    @Delete
    suspend fun delete(entry: JournalEntryEntity)

    @Query("DELETE FROM journal_entries")
    suspend fun clearAll()
}

@Dao
interface TimerSessionDao {
    @Query("SELECT * FROM timer_sessions ORDER BY completedAt DESC")
    fun observeAll(): Flow<List<TimerSessionEntity>>

    @Query("SELECT * FROM timer_sessions")
    suspend fun getAllOnce(): List<TimerSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: TimerSessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sessions: List<TimerSessionEntity>)

    @Delete
    suspend fun delete(session: TimerSessionEntity)

    @Query("DELETE FROM timer_sessions")
    suspend fun clearAll()
}

@Dao
interface AcademicDao {
    @Query("SELECT * FROM academic_semesters ORDER BY isActive DESC, createdAt DESC")
    fun observeSemesters(): Flow<List<AcademicSemesterEntity>>

    @Query("SELECT * FROM academic_semesters")
    suspend fun getSemestersOnce(): List<AcademicSemesterEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSemester(semester: AcademicSemesterEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllSemesters(semesters: List<AcademicSemesterEntity>)

    @Update
    suspend fun updateSemester(semester: AcademicSemesterEntity)

    @Delete
    suspend fun deleteSemester(semester: AcademicSemesterEntity)

    @Query("UPDATE academic_semesters SET isActive = 0")
    suspend fun deactivateAllSemesters()

    @Query("SELECT * FROM timetable_versions ORDER BY isActive DESC, createdAt DESC")
    fun observeVersions(): Flow<List<TimetableVersionEntity>>

    @Query("SELECT * FROM timetable_versions")
    suspend fun getVersionsOnce(): List<TimetableVersionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVersion(version: TimetableVersionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllVersions(versions: List<TimetableVersionEntity>)

    @Query("UPDATE timetable_versions SET isActive = 0 WHERE semesterId = :semesterId")
    suspend fun deactivateVersionsForSemester(semesterId: Long)

    @Query("UPDATE timetable_versions SET isActive = 1 WHERE id = :versionId")
    suspend fun activateVersion(versionId: Long)

    @Delete
    suspend fun deleteVersion(version: TimetableVersionEntity)

    @Query("SELECT * FROM academic_class_slots ORDER BY dayOfWeek ASC, startTime ASC")
    fun observeClassSlots(): Flow<List<AcademicClassSlotEntity>>

    @Query("SELECT * FROM academic_class_slots")
    suspend fun getClassSlotsOnce(): List<AcademicClassSlotEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClassSlot(slot: AcademicClassSlotEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllClassSlots(slots: List<AcademicClassSlotEntity>)

    @Update
    suspend fun updateClassSlot(slot: AcademicClassSlotEntity)

    @Delete
    suspend fun deleteClassSlot(slot: AcademicClassSlotEntity)

    @Query("DELETE FROM academic_class_slots WHERE id IN (:ids)")
    suspend fun deleteClassSlotsByIds(ids: List<Long>)

    @Query("UPDATE academic_attendance SET classSlotId = :keepId WHERE classSlotId IN (:dupIds)")
    suspend fun remapAttendanceSlotIds(keepId: Long, dupIds: List<Long>)

    @Query("SELECT * FROM academic_exceptions ORDER BY date ASC")
    fun observeExceptions(): Flow<List<AcademicExceptionEntity>>

    @Query("SELECT * FROM academic_exceptions")
    suspend fun getExceptionsOnce(): List<AcademicExceptionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertException(exception: AcademicExceptionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllExceptions(exceptions: List<AcademicExceptionEntity>)

    @Delete
    suspend fun deleteException(exception: AcademicExceptionEntity)

    @Query("SELECT * FROM academic_attendance ORDER BY date DESC")
    fun observeAttendance(): Flow<List<AcademicAttendanceEntity>>

    @Query("SELECT * FROM academic_attendance")
    suspend fun getAttendanceOnce(): List<AcademicAttendanceEntity>

    @Query("SELECT * FROM academic_attendance WHERE classSlotId = :slotId AND date = :date LIMIT 1")
    suspend fun getAttendanceForSlotAndDate(slotId: Long, date: String): AcademicAttendanceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(record: AcademicAttendanceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllAttendance(records: List<AcademicAttendanceEntity>)

    @Query("SELECT * FROM study_plan_notes ORDER BY dayOfWeek ASC, startTime ASC")
    fun observeStudyNotes(): Flow<List<StudyPlanNoteEntity>>

    @Query("SELECT * FROM study_plan_notes")
    suspend fun getStudyNotesOnce(): List<StudyPlanNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyNote(note: StudyPlanNoteEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllStudyNotes(notes: List<StudyPlanNoteEntity>)

    @Delete
    suspend fun deleteStudyNote(note: StudyPlanNoteEntity)

    @Query("DELETE FROM academic_semesters")
    suspend fun clearSemesters()

    @Query("DELETE FROM timetable_versions")
    suspend fun clearVersions()

    @Query("DELETE FROM academic_class_slots")
    suspend fun clearClassSlots()

    @Query("DELETE FROM academic_exceptions")
    suspend fun clearExceptions()

    @Query("DELETE FROM academic_attendance")
    suspend fun clearAttendance()

    @Query("DELETE FROM study_plan_notes")
    suspend fun clearStudyNotes()

    @Query("SELECT * FROM academic_important_dates ORDER BY sortOrder ASC, id ASC")
    fun observeImportantDates(): Flow<List<AcademicImportantDateEntity>>

    @Query("SELECT * FROM academic_important_dates")
    suspend fun getImportantDatesOnce(): List<AcademicImportantDateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertImportantDate(item: AcademicImportantDateEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllImportantDates(items: List<AcademicImportantDateEntity>)

    @Update
    suspend fun updateImportantDate(item: AcademicImportantDateEntity)

    @Delete
    suspend fun deleteImportantDate(item: AcademicImportantDateEntity)

    @Query("DELETE FROM academic_important_dates WHERE id IN (:ids)")
    suspend fun deleteImportantDatesByIds(ids: List<Long>)

    @Query("DELETE FROM academic_important_dates")
    suspend fun clearImportantDates()

    @Query("SELECT * FROM academic_courses ORDER BY id ASC")
    fun observeCourses(): Flow<List<AcademicCourseEntity>>

    @Query("SELECT * FROM academic_courses")
    suspend fun getCoursesOnce(): List<AcademicCourseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllCourses(items: List<AcademicCourseEntity>)

    @Query("DELETE FROM academic_courses WHERE id IN (:ids)")
    suspend fun deleteCoursesByIds(ids: List<Long>)

    @Query("DELETE FROM academic_courses")
    suspend fun clearCourses()

    @Query("SELECT * FROM academic_syllabus_modules ORDER BY courseCode ASC, sortOrder ASC, id ASC")
    fun observeSyllabusModules(): Flow<List<AcademicSyllabusModuleEntity>>

    @Query("SELECT * FROM academic_syllabus_modules")
    suspend fun getSyllabusModulesOnce(): List<AcademicSyllabusModuleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllSyllabusModules(items: List<AcademicSyllabusModuleEntity>)

    @Update
    suspend fun updateSyllabusModule(item: AcademicSyllabusModuleEntity)

    @Query("DELETE FROM academic_syllabus_modules WHERE id IN (:ids)")
    suspend fun deleteSyllabusModulesByIds(ids: List<Long>)

    @Query("DELETE FROM academic_syllabus_modules")
    suspend fun clearSyllabusModules()

    @Query("SELECT * FROM academic_internal_items ORDER BY id ASC")
    fun observeInternalItems(): Flow<List<AcademicInternalItemEntity>>

    @Query("SELECT * FROM academic_internal_items")
    suspend fun getInternalItemsOnce(): List<AcademicInternalItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllInternalItems(items: List<AcademicInternalItemEntity>)

    @Update
    suspend fun updateInternalItem(item: AcademicInternalItemEntity)

    @Query("DELETE FROM academic_internal_items WHERE id IN (:ids)")
    suspend fun deleteInternalItemsByIds(ids: List<Long>)

    @Query("DELETE FROM academic_internal_items")
    suspend fun clearInternalItems()
}

@Dao
interface JourneyPrepDao {
    @Query("SELECT * FROM journey_prep_notes ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<JourneyPrepNoteEntity>>

    @Query("SELECT * FROM journey_prep_notes")
    suspend fun getAllOnce(): List<JourneyPrepNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: JourneyPrepNoteEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notes: List<JourneyPrepNoteEntity>)

    @Update
    suspend fun update(note: JourneyPrepNoteEntity)

    @Delete
    suspend fun delete(note: JourneyPrepNoteEntity)

    @Query("DELETE FROM journey_prep_notes")
    suspend fun clearAll()
}
