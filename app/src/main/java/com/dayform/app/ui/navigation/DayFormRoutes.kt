package com.dayform.app.ui.navigation

object DayFormRoutes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val TODAY = "today"
    const val HABITS = "habits"
    const val HABIT_EDIT = "habit_edit?habitId={habitId}"
    const val HABIT_DETAIL = "habit_detail/{habitId}"
    const val TASKS = "tasks"
    const val TASK_EDIT = "task_edit?taskId={taskId}&isRecurring={isRecurring}"
    const val CATEGORIES = "categories"
    const val TIMER = "timer"
    const val CALENDAR = "calendar"
    const val ANALYTICS = "analytics"
    const val ROUTINES = "routines"
    const val JOURNAL = "journal"
    const val ACADEMIC = "academic"
    const val TIMETABLE_IMPORT = "timetable_import"
    const val ARCHIVED = "archived"
    const val SETTINGS = "settings"
    const val BACKUP = "backup"
    const val APP_UPDATE = "app_update"
    const val JOURNEY_2027 = "journey_2027"
    const val YEAR_IN_REVIEW = "year_in_review"

    fun habitEdit(habitId: Long? = null): String =
        if (habitId != null) "habit_edit?habitId=$habitId" else "habit_edit"

    fun habitDetail(habitId: Long): String = "habit_detail/$habitId"

    fun taskEdit(taskId: Long? = null, isRecurring: Boolean = false): String =
        if (taskId != null) "task_edit?taskId=$taskId&isRecurring=$isRecurring"
        else "task_edit?isRecurring=$isRecurring"
}
