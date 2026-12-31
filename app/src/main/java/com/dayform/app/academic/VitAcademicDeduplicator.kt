package com.dayform.app.academic

import com.dayform.app.data.local.AcademicClassSlotEntity
import com.dayform.app.data.local.AcademicCourseEntity
import com.dayform.app.data.local.AcademicImportantDateEntity
import com.dayform.app.data.local.AcademicInternalItemEntity
import com.dayform.app.data.local.AcademicSyllabusModuleEntity

data class SlotDeduplicationPlan(
    val attendanceRemaps: List<Pair<Long, List<Long>>>,
    val deleteSlotIds: List<Long>
)

data class DeduplicationPlan<T>(
    val updates: List<T>,
    val deleteIds: List<Long>
)

/**
 * Computes idempotent deduplication plans for VIT Academic Planner tables while
 * preserving the lowest-ID record and merging any user progress flags or scores.
 */
object VitAcademicDeduplicator {

    fun planClassSlotDeduplication(slots: List<AcademicClassSlotEntity>): SlotDeduplicationPlan {
        val remaps = mutableListOf<Pair<Long, List<Long>>>()
        val deleteIds = mutableListOf<Long>()
        slots
            .sortedBy { it.id }
            .groupBy { slot ->
                listOf(
                    slot.semesterId.toString(),
                    slot.versionId.toString(),
                    slot.dayOfWeek.toString(),
                    slot.startTime.trim(),
                    slot.endTime.trim(),
                    slot.courseCode.trim().uppercase(),
                    slot.slotCode.trim().uppercase()
                ).joinToString("|")
            }
            .values
            .forEach { group ->
                if (group.size > 1) {
                    val keepId = group.first().id
                    val dupIds = group.drop(1).map { it.id }
                    remaps += keepId to dupIds
                    deleteIds += dupIds
                }
            }
        return SlotDeduplicationPlan(attendanceRemaps = remaps, deleteSlotIds = deleteIds)
    }

    fun planImportantDateDeduplication(
        dates: List<AcademicImportantDateEntity>
    ): DeduplicationPlan<AcademicImportantDateEntity> {
        val updates = mutableListOf<AcademicImportantDateEntity>()
        val deleteIds = mutableListOf<Long>()
        dates
            .sortedBy { it.id }
            .groupBy { item ->
                Triple(item.startDateIso.trim(), item.endDateIso.trim(), item.title.trim())
            }
            .values
            .forEach { group ->
                if (group.size > 1) {
                    val keep = group.first()
                    val mergedChecked = group.any { it.isChecked }
                    if (mergedChecked && !keep.isChecked) {
                        updates += keep.copy(isChecked = true)
                    }
                    deleteIds += group.drop(1).map { it.id }
                }
            }
        return DeduplicationPlan(updates = updates, deleteIds = deleteIds)
    }

    fun planCourseDeduplication(courses: List<AcademicCourseEntity>): List<Long> {
        val deleteIds = mutableListOf<Long>()
        courses
            .sortedBy { it.id }
            .groupBy { course ->
                course.courseCode.trim().uppercase() to course.classId.trim().uppercase()
            }
            .values
            .forEach { group ->
                if (group.size > 1) {
                    deleteIds += group.drop(1).map { it.id }
                }
            }
        return deleteIds
    }

    fun planSyllabusDeduplication(
        modules: List<AcademicSyllabusModuleEntity>
    ): DeduplicationPlan<AcademicSyllabusModuleEntity> {
        val updates = mutableListOf<AcademicSyllabusModuleEntity>()
        val deleteIds = mutableListOf<Long>()
        modules
            .sortedBy { it.id }
            .groupBy { mod ->
                Triple(mod.courseCode.trim().uppercase(), mod.moduleTitle.trim(), mod.sortOrder)
            }
            .values
            .forEach { group ->
                if (group.size > 1) {
                    val keep = group.first()
                    val mergedDone = group.any { it.isCompleted }
                    if (mergedDone && !keep.isCompleted) {
                        updates += keep.copy(isCompleted = true)
                    }
                    deleteIds += group.drop(1).map { it.id }
                }
            }
        return DeduplicationPlan(updates = updates, deleteIds = deleteIds)
    }

    fun planInternalDeduplication(
        items: List<AcademicInternalItemEntity>
    ): DeduplicationPlan<AcademicInternalItemEntity> {
        val updates = mutableListOf<AcademicInternalItemEntity>()
        val deleteIds = mutableListOf<Long>()
        items
            .sortedBy { it.id }
            .groupBy { item ->
                Triple(item.courseCode.trim().uppercase(), item.itemName.trim(), item.sortOrder)
            }
            .values
            .forEach { group ->
                if (group.size > 1) {
                    val keep = group.first()
                    val mergedDone = group.any { it.isCompleted }
                    val mergedScore = group.firstNotNullOfOrNull { it.scoredMarks }
                    if ((mergedDone != keep.isCompleted) || (mergedScore != keep.scoredMarks)) {
                        updates += keep.copy(isCompleted = mergedDone, scoredMarks = mergedScore)
                    }
                    deleteIds += group.drop(1).map { it.id }
                }
            }
        return DeduplicationPlan(updates = updates, deleteIds = deleteIds)
    }
}
