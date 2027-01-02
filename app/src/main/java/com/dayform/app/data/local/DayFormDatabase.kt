package com.dayform.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.room.withTransaction
import androidx.sqlite.db.SupportSQLiteDatabase
import com.dayform.app.academic.VitAcademicDeduplicator
import com.dayform.app.academic.VitWinter2027Seed
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Database(
    entities = [
        CategoryEntity::class,
        CustomTaskListEntity::class,
        HabitEntity::class,
        HabitLogEntity::class,
        TaskEntity::class,
        TaskLogEntity::class,
        SubtaskEntity::class,
        RoutineEntity::class,
        RoutineStepEntity::class,
        RoutineLogEntity::class,
        JournalEntryEntity::class,
        TimerSessionEntity::class,
        AcademicSemesterEntity::class,
        TimetableVersionEntity::class,
        AcademicClassSlotEntity::class,
        AcademicExceptionEntity::class,
        AcademicAttendanceEntity::class,
        StudyPlanNoteEntity::class,
        JourneyPrepNoteEntity::class,
        AcademicImportantDateEntity::class,
        AcademicCourseEntity::class,
        AcademicSyllabusModuleEntity::class,
        AcademicInternalItemEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class DayFormDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun customTaskListDao(): CustomTaskListDao
    abstract fun habitDao(): HabitDao
    abstract fun habitLogDao(): HabitLogDao
    abstract fun taskDao(): TaskDao
    abstract fun taskLogDao(): TaskLogDao
    abstract fun subtaskDao(): SubtaskDao
    abstract fun routineDao(): RoutineDao
    abstract fun routineStepDao(): RoutineStepDao
    abstract fun routineLogDao(): RoutineLogDao
    abstract fun journalDao(): JournalDao
    abstract fun timerSessionDao(): TimerSessionDao
    abstract fun academicDao(): AcademicDao
    abstract fun journeyPrepDao(): JourneyPrepDao

    companion object {
        val DEFAULT_CATEGORIES = listOf(
            CategoryEntity(name = "Personal", colorKey = "rose", iconKey = "heart", isDefault = true, sortOrder = 0),
            CategoryEntity(name = "Education", colorKey = "cobalt", iconKey = "school", isDefault = true, sortOrder = 1),
            CategoryEntity(name = "Work", colorKey = "burgundy", iconKey = "work", isDefault = true, sortOrder = 2),
            CategoryEntity(name = "Health", colorKey = "forest", iconKey = "spa", isDefault = true, sortOrder = 3),
            CategoryEntity(name = "Fitness", colorKey = "orange", iconKey = "fitness", isDefault = true, sortOrder = 4),
            CategoryEntity(name = "Finance", colorKey = "teal", iconKey = "finance", isDefault = true, sortOrder = 5),
            CategoryEntity(name = "Productivity", colorKey = "mustard", iconKey = "sparkle", isDefault = true, sortOrder = 6),
            CategoryEntity(name = "Lifestyle", colorKey = "lavender", iconKey = "sun", isDefault = true, sortOrder = 7),
            CategoryEntity(name = "Social", colorKey = "cherry", iconKey = "social", isDefault = true, sortOrder = 8),
            CategoryEntity(name = "Other", colorKey = "lavender", iconKey = "compass", isDefault = true, sortOrder = 9)
        )

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `academic_important_dates` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `dateLabel` TEXT NOT NULL,
                        `startDateIso` TEXT NOT NULL,
                        `endDateIso` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `tag` TEXT NOT NULL,
                        `isChecked` INTEGER NOT NULL,
                        `sortOrder` INTEGER NOT NULL
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `academic_courses` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `courseCode` TEXT NOT NULL,
                        `courseTitle` TEXT NOT NULL,
                        `courseType` TEXT NOT NULL,
                        `credits` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `courseOption` TEXT NOT NULL,
                        `classId` TEXT NOT NULL,
                        `slotVenue` TEXT NOT NULL,
                        `faculty` TEXT NOT NULL,
                        `colorKey` TEXT NOT NULL
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `academic_syllabus_modules` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `courseCode` TEXT NOT NULL,
                        `moduleTitle` TEXT NOT NULL,
                        `topicsText` TEXT NOT NULL,
                        `isCompleted` INTEGER NOT NULL,
                        `sortOrder` INTEGER NOT NULL
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `academic_internal_items` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `courseCode` TEXT NOT NULL,
                        `courseTitle` TEXT NOT NULL,
                        `totalMax` INTEGER NOT NULL,
                        `itemName` TEXT NOT NULL,
                        `maxMarks` REAL NOT NULL,
                        `scoredMarks` REAL,
                        `isCompleted` INTEGER NOT NULL,
                        `sortOrder` INTEGER NOT NULL
                    )"""
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `task_logs` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `taskId` INTEGER NOT NULL,
                        `date` TEXT NOT NULL,
                        `isCompleted` INTEGER NOT NULL,
                        `completedAt` INTEGER
                    )"""
                )
                // Preserve any previously completed recurring tasks on the date they were completed,
                // then reset recurring task template status so each new day starts fresh.
                db.execSQL(
                    """INSERT INTO `task_logs` (`taskId`, `date`, `isCompleted`, `completedAt`)
                       SELECT `id`,
                              COALESCE(
                                  CASE
                                      WHEN `completedAt` IS NOT NULL THEN date(`completedAt` / 1000, 'unixepoch', '+5 hours', '+30 minutes')
                                      ELSE `dueDate`
                                  END,
                                  date('now', '+5 hours', '+30 minutes')
                              ),
                              1,
                              `completedAt`
                       FROM `tasks`
                       WHERE `isRecurring` = 1 AND `status` = 'COMPLETED'"""
                )
                db.execSQL(
                    """UPDATE `tasks`
                       SET `status` = 'PENDING', `completedAt` = NULL
                       WHERE `isRecurring` = 1 AND `status` = 'COMPLETED'"""
                )
            }
        }

        private val seedMutex = Mutex()

        suspend fun seedVitWinter2027IfEmpty(db: DayFormDatabase) {
            seedMutex.withLock {
                db.withTransaction {
                    seedVitWinter2027Locked(db)
                    deduplicateVitAcademicDataLocked(db)
                }
            }
        }

        private suspend fun seedVitWinter2027Locked(db: DayFormDatabase) {
            val dao = db.academicDao()
            if (dao.getSemestersOnce().isEmpty()) {
                val semId = dao.insertSemester(VitWinter2027Seed.defaultSemester())
                val verId = dao.insertVersion(VitWinter2027Seed.defaultVersion(semId))
                dao.insertAllClassSlots(VitWinter2027Seed.defaultClassSlots(semId, verId))
            }
            if (dao.getImportantDatesOnce().isEmpty()) {
                dao.insertAllImportantDates(VitWinter2027Seed.IMPORTANT_DATES)
            }
            if (dao.getCoursesOnce().isEmpty()) {
                dao.insertAllCourses(VitWinter2027Seed.COURSES)
            }
            if (dao.getSyllabusModulesOnce().isEmpty()) {
                dao.insertAllSyllabusModules(VitWinter2027Seed.SYLLABUS_MODULES)
            }
            if (dao.getInternalItemsOnce().isEmpty()) {
                dao.insertAllInternalItems(VitWinter2027Seed.INTERNALS)
            }
        }

        private suspend fun deduplicateVitAcademicDataLocked(db: DayFormDatabase) {
            val dao = db.academicDao()

            dao.getSemestersOnce()
                .filter { it.name == "Winter Semester 2026-27" && it.endDate > "2027-04-16" }
                .forEach { sem -> dao.updateSemester(sem.copy(endDate = "2027-04-16")) }

            val slotPlan = VitAcademicDeduplicator.planClassSlotDeduplication(dao.getClassSlotsOnce())
            slotPlan.attendanceRemaps.forEach { (keepId, dupIds) ->
                if (dupIds.isNotEmpty()) {
                    dao.remapAttendanceSlotIds(keepId, dupIds)
                }
            }
            slotPlan.deleteSlotIds.chunked(500).forEach { dao.deleteClassSlotsByIds(it) }

            val datePlan = VitAcademicDeduplicator.planImportantDateDeduplication(dao.getImportantDatesOnce())
            datePlan.updates.forEach { dao.updateImportantDate(it) }
            datePlan.deleteIds.chunked(500).forEach { dao.deleteImportantDatesByIds(it) }

            val dupCourseIds = VitAcademicDeduplicator.planCourseDeduplication(dao.getCoursesOnce())
            dupCourseIds.chunked(500).forEach { dao.deleteCoursesByIds(it) }

            val syllabusPlan = VitAcademicDeduplicator.planSyllabusDeduplication(dao.getSyllabusModulesOnce())
            syllabusPlan.updates.forEach { dao.updateSyllabusModule(it) }
            syllabusPlan.deleteIds.chunked(500).forEach { dao.deleteSyllabusModulesByIds(it) }

            val internalPlan = VitAcademicDeduplicator.planInternalDeduplication(dao.getInternalItemsOnce())
            internalPlan.updates.forEach { dao.updateInternalItem(it) }
            internalPlan.deleteIds.chunked(500).forEach { dao.deleteInternalItemsByIds(it) }
        }

        fun build(context: Context): DayFormDatabase {
            lateinit var instance: DayFormDatabase
            instance = Room.databaseBuilder(
                context.applicationContext,
                DayFormDatabase::class.java,
                "dayform.db"
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            seedMutex.withLock {
                                instance.withTransaction {
                                    if (instance.categoryDao().getAllOnce().isEmpty()) {
                                        instance.categoryDao().insertAll(DEFAULT_CATEGORIES)
                                    }
                                    seedVitWinter2027Locked(instance)
                                    deduplicateVitAcademicDataLocked(instance)
                                }
                            }
                        }
                    }

                    override fun onOpen(db: SupportSQLiteDatabase) {
                        super.onOpen(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            seedVitWinter2027IfEmpty(instance)
                        }
                    }
                })
                .build()
            return instance
        }
    }
}
