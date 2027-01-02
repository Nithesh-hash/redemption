package com.dayform.app

import com.dayform.app.data.local.AcademicAttendanceEntity
import com.dayform.app.data.local.AcademicClassSlotEntity
import com.dayform.app.data.local.HabitEntity
import com.dayform.app.data.local.HabitLogEntity
import com.dayform.app.data.local.TaskEntity
import com.dayform.app.data.local.TaskLogEntity
import com.dayform.app.domain.ActivityDayStatus
import com.dayform.app.domain.AnalyticsEngine
import com.dayform.app.domain.DayFormClock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class AnalyticsEngineTest {

    @Test
    fun emptyRecordsYieldZeroStatsAndZeroStreaks() {
        val habit = HabitEntity(
            id = 1L,
            title = "Read 20 Pages",
            scheduleType = "DAILY",
            startDate = "2027-01-01"
        )
        val stats = AnalyticsEngine.computeHabitStats(
            habit = habit,
            logs = emptyList(),
            today = LocalDate.of(2027, 1, 1)
        )
        assertEquals(0, stats.currentStreak)
        assertEquals(0, stats.bestStreak)
        assertEquals(0, stats.completedCount)
        assertEquals(0f, stats.completionRate)
    }

    @Test
    fun unscheduledDaysAreExcludedFromDenominator() {
        // Weekly habit only on Monday (1) and Wednesday (3)
        val habit = HabitEntity(
            id = 2L,
            title = "Gym",
            scheduleType = "WEEKLY",
            scheduleDaysJson = "[1,3]",
            startDate = "2027-01-04" // Monday
        )
        val logs = listOf(
            HabitLogEntity(id = 1, habitId = 2L, date = "2027-01-04", value = 1f, isCompleted = true), // Mon
            HabitLogEntity(id = 2, habitId = 2L, date = "2027-01-06", value = 1f, isCompleted = true)  // Wed
        )
        // Evaluate on Thursday 2027-01-07: Tue & Thu are unscheduled
        val stats = AnalyticsEngine.computeHabitStats(
            habit = habit,
            logs = logs,
            today = LocalDate.of(2027, 1, 7)
        )
        assertEquals(2, stats.scheduledCount)
        assertEquals(2, stats.completedCount)
        assertEquals(0, stats.missedCount)
        assertEquals(2, stats.currentStreak)
        assertEquals(1f, stats.completionRate)
    }

    @Test
    fun futureDatesNeverCountAsCompleted() {
        val habit = HabitEntity(id = 3L, title = "Hydrate", scheduleType = "DAILY", startDate = "2027-01-01")
        val logs = listOf(
            HabitLogEntity(id = 1, habitId = 3L, date = "2027-01-10", value = 1f, isCompleted = true)
        )
        val today = LocalDate.of(2027, 1, 5)
        val status = AnalyticsEngine.habitStatusOnDate(
            habit = habit,
            date = LocalDate.of(2027, 1, 10),
            today = today,
            logsByHabitAndDate = logs.associateBy { it.habitId to it.date }
        )
        assertEquals(ActivityDayStatus.PENDING, status)

        val summaryFuture = AnalyticsEngine.summarizeDay(
            date = LocalDate.of(2027, 1, 10),
            today = today,
            habits = listOf(habit),
            habitLogs = logs,
            tasks = listOf(TaskEntity(id = 1L, title = "Future", dueDate = "2027-01-10", status = "COMPLETED")),
            routines = emptyList(),
            routineLogs = emptyList()
        )
        assertEquals(0, summaryFuture.completedCount)
        assertEquals(0, summaryFuture.completionPercentage)
    }

    @Test
    fun journey2027CountdownAndDayNumber() {
        val dec31_2026 = LocalDate.of(2026, 12, 31)
        assertTrue(DayFormClock.isBefore2027(dec31_2026))
        assertEquals(1L, DayFormClock.daysUntil2027(dec31_2026))
        assertNull(DayFormClock.journeyDayNumber(dec31_2026))

        val jan1_2027 = LocalDate.of(2027, 1, 1)
        assertFalse(DayFormClock.isBefore2027(jan1_2027))
        assertEquals(1, DayFormClock.journeyDayNumber(jan1_2027))

        val dec31_2027 = LocalDate.of(2027, 12, 31)
        assertEquals(365, DayFormClock.journeyDayNumber(dec31_2027))
        assertTrue(DayFormClock.isYearInReviewReady(dec31_2027))
    }

    @Test
    fun pre2027RecordsAreExcludedFromYearInReview2027() {
        val habit = HabitEntity(id = 1L, title = "Meditate", scheduleType = "DAILY", startDate = "2026-12-20")
        val logs = listOf(
            HabitLogEntity(id = 1, habitId = 1L, date = "2026-12-31", value = 1f, isCompleted = true),
            HabitLogEntity(id = 2, habitId = 1L, date = "2027-01-01", value = 1f, isCompleted = true)
        )
        val reviewBefore2027 = AnalyticsEngine.computeYearInReview(
            year = 2027,
            today = LocalDate.of(2026, 12, 31),
            habits = listOf(habit),
            habitLogs = logs,
            tasks = emptyList(),
            routineLogs = emptyList(),
            timerSessions = emptyList(),
            categories = emptyList()
        )
        assertEquals(0, reviewBefore2027.habitsCompleted)

        val reviewJan1 = AnalyticsEngine.computeYearInReview(
            year = 2027,
            today = LocalDate.of(2027, 1, 1),
            habits = listOf(habit),
            habitLogs = logs,
            tasks = emptyList(),
            routineLogs = emptyList(),
            timerSessions = emptyList(),
            categories = emptyList()
        )
        assertEquals(1, reviewJan1.habitsCompleted)
    }

    @Test
    fun freePeriodDetectionAndAttendancePercentage() {
        val slots = listOf(
            AcademicClassSlotEntity(1, 1, 1, "BCSE301L", "Software Engineering", "A1", "SJT-401", 1, "09:00", "09:50"),
            AcademicClassSlotEntity(2, 1, 1, "BCSE302L", "Database Systems", "C1", "SJT-302", 1, "11:00", "11:50")
        )
        val gaps = AnalyticsEngine.detectFreePeriods(dayOfWeek = 1, slots = slots)
        assertTrue(gaps.any { it.startTime == "09:50" && it.endTime == "11:00" && it.durationMinutes == 70 })

        val attendance = listOf(
            AcademicAttendanceEntity(1, 1, "2027-01-04", "PRESENT"),
            AcademicAttendanceEntity(2, 1, "2027-01-05", "ABSENT"),
            AcademicAttendanceEntity(3, 1, "2027-01-06", "CANCELLED")
        )
        assertEquals(50, AnalyticsEngine.attendancePercentage(attendance, slotId = 1L))
    }

    @Test
    fun vitWinter2027SeedMatchesAllProvidedData() {
        val slots = com.dayform.app.academic.VitWinter2027Seed.defaultClassSlots()
        assertEquals(24, slots.size)
        assertEquals(22, com.dayform.app.academic.VitWinter2027Seed.IMPORTANT_DATES.size)
        assertEquals(11, com.dayform.app.academic.VitWinter2027Seed.COURSES.size)
        assertTrue(com.dayform.app.academic.VitWinter2027Seed.SYLLABUS_MODULES.none {
            it.topicsText.contains("quantumsecuritydefence", ignoreCase = true)
        })
        assertEquals(10, com.dayform.app.academic.VitWinter2027Seed.INTERNALS.map { it.courseCode }.distinct().size)
    }

    @Test
    fun noRegularClassesDuringCat1AndCat2Exams() {
        val slots = com.dayform.app.academic.VitWinter2027Seed.defaultClassSlots(1L, 1L)
        val dates = com.dayform.app.academic.VitWinter2027Seed.IMPORTANT_DATES

        // Regular instructional Monday (Jan 18, 2027) has 5 classes
        val (noClassNormal, normalClasses) = AnalyticsEngine.effectiveClassesForDate(
            date = LocalDate.of(2027, 1, 18),
            activeSemesterId = 1L,
            activeVersionId = 1L,
            slots = slots,
            exceptions = emptyList(),
            importantDates = dates
        )
        assertFalse(noClassNormal)
        assertEquals(5, normalClasses.size)

        // CAT-I Wednesday (Jan 27, 2027) has 0 regular classes
        val (noClassCat1, cat1Classes) = AnalyticsEngine.effectiveClassesForDate(
            date = LocalDate.of(2027, 1, 27),
            activeSemesterId = 1L,
            activeVersionId = 1L,
            slots = slots,
            exceptions = emptyList(),
            importantDates = dates
        )
        assertTrue(noClassCat1)
        assertTrue(cat1Classes.isEmpty())

        // CAT-II Wednesday (Mar 10, 2027) has 0 regular classes
        val (noClassCat2, cat2Classes) = AnalyticsEngine.effectiveClassesForDate(
            date = LocalDate.of(2027, 3, 10),
            activeSemesterId = 1L,
            activeVersionId = 1L,
            slots = slots,
            exceptions = emptyList(),
            importantDates = dates
        )
        assertTrue(noClassCat2)
        assertTrue(cat2Classes.isEmpty())
    }

    @Test
    fun noClassesAfterApril16LastInstructionalDay() {
        val sem = com.dayform.app.academic.VitWinter2027Seed.defaultSemester()
        val slots = com.dayform.app.academic.VitWinter2027Seed.defaultClassSlots(1L, 1L)
        val dates = com.dayform.app.academic.VitWinter2027Seed.IMPORTANT_DATES

        // April 16, 2027 (Friday) IS the last instructional day -> classes show
        val (noClassApr16, apr16Classes) = AnalyticsEngine.effectiveClassesForDate(
            date = LocalDate.of(2027, 4, 16),
            activeSemesterId = sem.id,
            activeVersionId = 1L,
            slots = slots,
            exceptions = emptyList(),
            importantDates = dates,
            semesterStartDate = sem.startDate,
            semesterEndDate = sem.endDate
        )
        assertFalse(noClassApr16)
        assertEquals(6, apr16Classes.size)

        // April 19, 2027 (Monday, after April 16) -> 0 classes shown
        val (_, apr19Classes) = AnalyticsEngine.effectiveClassesForDate(
            date = LocalDate.of(2027, 4, 19),
            activeSemesterId = sem.id,
            activeVersionId = 1L,
            slots = slots,
            exceptions = emptyList(),
            importantDates = dates,
            semesterStartDate = sem.startDate,
            semesterEndDate = sem.endDate
        )
        assertTrue(apr19Classes.isEmpty())

        // Even if an un-migrated semester endDate was still 2027-04-30, ImportantDate cutoff stops classes after Apr 16
        val (_, apr21LegacyEnd) = AnalyticsEngine.effectiveClassesForDate(
            date = LocalDate.of(2027, 4, 21),
            activeSemesterId = sem.id,
            activeVersionId = 1L,
            slots = slots,
            exceptions = emptyList(),
            importantDates = dates,
            semesterStartDate = "2026-12-02",
            semesterEndDate = "2027-04-30"
        )
        assertTrue(apr21LegacyEnd.isEmpty())
    }

    @Test
    fun recurringTaskCompletionsResetPerDayAndDriveProgressAndAnalytics() {
        val jan1 = LocalDate.of(2027, 1, 1)
        val jan2 = LocalDate.of(2027, 1, 2)

        val breakfast = TaskEntity(
            id = 10L,
            title = "Breakfast",
            isRecurring = true,
            recurrenceType = "DAILY",
            dueDate = "2027-01-01",
            status = "PENDING"
        )
        val lunch = TaskEntity(
            id = 11L,
            title = "Lunch",
            isRecurring = true,
            recurrenceType = "DAILY",
            dueDate = "2027-01-01",
            status = "PENDING"
        )
        val habit = HabitEntity(
            id = 20L,
            title = "Hydrate",
            scheduleType = "DAILY",
            startDate = "2027-01-01"
        )

        val taskLogs = listOf(
            TaskLogEntity(id = 1L, taskId = 10L, date = "2027-01-01", isCompleted = true),
            TaskLogEntity(id = 2L, taskId = 11L, date = "2027-01-01", isCompleted = true)
        )
        val habitLogs = listOf(
            HabitLogEntity(id = 1L, habitId = 20L, date = "2027-01-02", value = 1f, isCompleted = true)
        )
        val taskLogMap = taskLogs.associateBy { it.taskId to it.date }

        assertTrue(AnalyticsEngine.isTaskCompletedOnDate(breakfast, jan1, taskLogMap))
        assertFalse(AnalyticsEngine.isTaskCompletedOnDate(breakfast, jan2, taskLogMap))
        assertFalse(AnalyticsEngine.isTaskOverdue(breakfast, jan2))

        val jan1Summary = AnalyticsEngine.summarizeDay(
            date = jan1,
            today = jan2,
            habits = listOf(habit),
            habitLogs = habitLogs,
            tasks = listOf(breakfast, lunch),
            routines = emptyList(),
            routineLogs = emptyList(),
            taskLogs = taskLogs
        )
        assertEquals(3, jan1Summary.totalScheduled)
        assertEquals(2, jan1Summary.completedCount)
        assertEquals(1, jan1Summary.missedCount)
        assertEquals(67, jan1Summary.completionPercentage)

        val jan2Summary = AnalyticsEngine.summarizeDay(
            date = jan2,
            today = jan2,
            habits = listOf(habit),
            habitLogs = habitLogs,
            tasks = listOf(breakfast, lunch),
            routines = emptyList(),
            routineLogs = emptyList(),
            taskLogs = taskLogs
        )
        assertEquals(3, jan2Summary.totalScheduled)
        assertEquals(1, jan2Summary.completedCount)
        assertEquals(2, jan2Summary.pendingCount)
        assertEquals(33, jan2Summary.completionPercentage)

        val bStats = AnalyticsEngine.computeRecurringTaskStats(breakfast, taskLogs, jan2)
        assertEquals(1, bStats.completedCount)
        assertEquals(1, bStats.scheduledCount)
        assertEquals(1, bStats.currentStreak)

        val review = AnalyticsEngine.computeYearInReview(
            year = 2027,
            today = jan2,
            habits = listOf(habit),
            habitLogs = habitLogs,
            tasks = listOf(breakfast, lunch),
            routineLogs = emptyList(),
            timerSessions = emptyList(),
            categories = emptyList(),
            taskLogs = taskLogs
        )
        assertEquals(1, review.habitsCompleted)
        assertEquals(2, review.tasksCompleted)
    }
}
