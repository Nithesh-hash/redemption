package com.dayform.app

import com.dayform.app.academic.VitAcademicDeduplicator
import com.dayform.app.academic.VitWinter2027Seed
import com.dayform.app.data.local.AcademicClassSlotEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VitAcademicDeduplicatorTest {

    @Test
    fun seedDataContainsNoIntrinsicDuplicates() {
        val slots = VitWinter2027Seed.defaultClassSlots(1L, 1L)
        assertEquals(0, VitAcademicDeduplicator.planClassSlotDeduplication(slots).deleteSlotIds.size)
        assertEquals(0, VitAcademicDeduplicator.planImportantDateDeduplication(VitWinter2027Seed.IMPORTANT_DATES).deleteIds.size)
        assertEquals(0, VitAcademicDeduplicator.planCourseDeduplication(VitWinter2027Seed.COURSES).size)
        assertEquals(0, VitAcademicDeduplicator.planSyllabusDeduplication(VitWinter2027Seed.SYLLABUS_MODULES).deleteIds.size)
        assertEquals(0, VitAcademicDeduplicator.planInternalDeduplication(VitWinter2027Seed.INTERNALS).deleteIds.size)
    }

    @Test
    fun deduplicatesDoubleSeededSlotsDatesCoursesModulesAndInternalsWhilePreservingProgress() {
        val seedSlots = VitWinter2027Seed.defaultClassSlots(1L, 1L)
        val doubledSlots: List<AcademicClassSlotEntity> =
            seedSlots.mapIndexed { idx, s -> s.copy(id = idx + 1L) } +
                seedSlots.mapIndexed { idx, s -> s.copy(id = seedSlots.size + idx + 1L) }

        val slotPlan = VitAcademicDeduplicator.planClassSlotDeduplication(doubledSlots)
        assertEquals(seedSlots.size, slotPlan.deleteSlotIds.size)
        assertEquals(seedSlots.size, slotPlan.attendanceRemaps.size)
        assertEquals(1L to listOf(seedSlots.size + 1L), slotPlan.attendanceRemaps.first())

        val seedDates = VitWinter2027Seed.IMPORTANT_DATES
        val doubledDates = seedDates.mapIndexed { idx, d -> d.copy(id = idx + 1L) } +
            seedDates.mapIndexed { idx, d ->
                d.copy(id = seedDates.size + idx + 1L, isChecked = idx == 0)
            }
        val datePlan = VitAcademicDeduplicator.planImportantDateDeduplication(doubledDates)
        assertEquals(seedDates.size, datePlan.deleteIds.size)
        assertEquals(1, datePlan.updates.size)
        assertEquals(1L, datePlan.updates.first().id)
        assertTrue(datePlan.updates.first().isChecked)

        val seedCourses = VitWinter2027Seed.COURSES
        val doubledCourses = seedCourses.mapIndexed { idx, c -> c.copy(id = idx + 1L) } +
            seedCourses.mapIndexed { idx, c -> c.copy(id = seedCourses.size + idx + 1L) }
        val dupCourses = VitAcademicDeduplicator.planCourseDeduplication(doubledCourses)
        assertEquals(seedCourses.size, dupCourses.size)

        val seedModules = VitWinter2027Seed.SYLLABUS_MODULES
        val doubledModules = seedModules.mapIndexed { idx, m -> m.copy(id = idx + 1L) } +
            seedModules.mapIndexed { idx, m ->
                m.copy(id = seedModules.size + idx + 1L, isCompleted = idx == 2)
            }
        val modulePlan = VitAcademicDeduplicator.planSyllabusDeduplication(doubledModules)
        assertEquals(seedModules.size, modulePlan.deleteIds.size)
        assertEquals(1, modulePlan.updates.size)
        assertEquals(3L, modulePlan.updates.first().id)
        assertTrue(modulePlan.updates.first().isCompleted)

        val seedInternals = VitWinter2027Seed.INTERNALS
        val doubledInternals = seedInternals.mapIndexed { idx, it -> it.copy(id = idx + 1L) } +
            seedInternals.mapIndexed { idx, it ->
                it.copy(
                    id = seedInternals.size + idx + 1L,
                    isCompleted = idx == 0,
                    scoredMarks = if (idx == 0) 14.5f else null
                )
            }
        val internalPlan = VitAcademicDeduplicator.planInternalDeduplication(doubledInternals)
        assertEquals(seedInternals.size, internalPlan.deleteIds.size)
        assertEquals(1, internalPlan.updates.size)
        assertEquals(1L, internalPlan.updates.first().id)
        assertTrue(internalPlan.updates.first().isCompleted)
        assertEquals(14.5f, internalPlan.updates.first().scoredMarks)
    }
}
