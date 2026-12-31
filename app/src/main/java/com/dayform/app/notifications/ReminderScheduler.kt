package com.dayform.app.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.dayform.app.MainActivity
import com.dayform.app.R
import com.dayform.app.data.local.DayFormDatabase
import com.dayform.app.data.preferences.UserPreferencesRepository
import com.dayform.app.domain.AnalyticsEngine
import com.dayform.app.domain.DayFormClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

object NotificationChannels {
    const val HABITS = "dayform_habits"
    const val TASKS = "dayform_tasks"
    const val ROUTINES = "dayform_routines"
    const val CLASSES = "dayform_classes"

    fun ensureCreated(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channels = listOf(
            NotificationChannel(HABITS, "Habit Reminders", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Daily and scheduled habit reminders"
            },
            NotificationChannel(TASKS, "Task Reminders", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Task due and recurring reminders"
            },
            NotificationChannel(ROUTINES, "Routine Reminders", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Morning, evening, study and custom routine prompts"
            },
            NotificationChannel(CLASSES, "Academic Class Alerts", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "VIT Academic Planner class reminders"
            }
        )
        manager.createNotificationChannels(channels)
    }
}

object ReminderScheduler {
    private const val TAG_REMINDER = "dayform_reminder"

    fun isInQuietHours(now: LocalTime, enabled: Boolean, startStr: String, endStr: String): Boolean {
        if (!enabled) return false
        val start = runCatching { LocalTime.parse(startStr) }.getOrNull() ?: return false
        val end = runCatching { LocalTime.parse(endStr) }.getOrNull() ?: return false
        return if (start <= end) {
            !now.isBefore(start) && now.isBefore(end)
        } else {
            !now.isBefore(start) || now.isBefore(end)
        }
    }

    fun scheduleSnooze(
        context: Context,
        title: String,
        body: String,
        channelId: String,
        notificationId: Int,
        minutes: Long = 10
    ) {
        val input = Data.Builder()
            .putString(ReminderWorker.KEY_TITLE, title)
            .putString(ReminderWorker.KEY_BODY, body)
            .putString(ReminderWorker.KEY_CHANNEL, channelId)
            .putInt(ReminderWorker.KEY_NOTIF_ID, notificationId)
            .build()

        val req = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(minutes, TimeUnit.MINUTES)
            .setInputData(input)
            .addTag(TAG_REMINDER)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "snooze_${notificationId}_${System.currentTimeMillis()}",
            ExistingWorkPolicy.REPLACE,
            req
        )
    }

    fun enqueueRescheduleAll(context: Context) {
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            val req = OneTimeWorkRequestBuilder<RescheduleAllRemindersWorker>()
                .addTag("dayform_reschedule")
                .build()
            WorkManager.getInstance(appContext).enqueueUniqueWork(
                "reschedule_all_reminders",
                ExistingWorkPolicy.REPLACE,
                req
            )
        }
    }

    internal fun scheduleSingleOccurrence(
        context: Context,
        uniqueKey: String,
        triggerAt: ZonedDateTime,
        title: String,
        body: String,
        channelId: String,
        notificationId: Int
    ) {
        val now = DayFormClock.nowKolkata()
        if (!triggerAt.isAfter(now)) return
        val delaySeconds = Duration.between(now, triggerAt).seconds.coerceAtLeast(1)

        val input = Data.Builder()
            .putString(ReminderWorker.KEY_TITLE, title)
            .putString(ReminderWorker.KEY_BODY, body)
            .putString(ReminderWorker.KEY_CHANNEL, channelId)
            .putInt(ReminderWorker.KEY_NOTIF_ID, notificationId)
            .build()

        val req = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delaySeconds, TimeUnit.SECONDS)
            .setInputData(input)
            .addTag(TAG_REMINDER)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            uniqueKey,
            ExistingWorkPolicy.REPLACE,
            req
        )
    }
}

class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val prefs = UserPreferencesRepository(applicationContext).getSnapshot()
        if (!prefs.notificationsEnabled) return Result.success()

        val nowTime = DayFormClock.nowKolkata().toLocalTime()
        if (ReminderScheduler.isInQuietHours(nowTime, prefs.quietHoursEnabled, prefs.quietHoursStart, prefs.quietHoursEnd)) {
            return Result.success()
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return Result.success()
        }

        NotificationChannels.ensureCreated(applicationContext)

        val title = inputData.getString(KEY_TITLE) ?: "Redemption Reminder"
        val body = inputData.getString(KEY_BODY) ?: "Shape your day."
        val channelId = inputData.getString(KEY_CHANNEL) ?: NotificationChannels.HABITS
        val notifId = inputData.getInt(KEY_NOTIF_ID, (System.currentTimeMillis() % 100000).toInt())

        val openIntent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            applicationContext,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(applicationContext, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_SNOOZE
            putExtra(KEY_TITLE, title)
            putExtra(KEY_BODY, body)
            putExtra(KEY_CHANNEL, channelId)
            putExtra(KEY_NOTIF_ID, notifId)
        }
        val snoozePending = PendingIntent.getBroadcast(
            applicationContext,
            notifId + 50000,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openPending)
            .addAction(0, "Snooze 10m", snoozePending)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(notifId, notification)

        // Note: Do not re-enqueue reschedule_all_reminders from inside RescheduleAllRemindersWorker
        // or Application.onCreate() to avoid cancelling/restarting active SystemJobService jobs.
        return Result.success()
    }

    companion object {
        const val KEY_TITLE = "title"
        const val KEY_BODY = "body"
        const val KEY_CHANNEL = "channel"
        const val KEY_NOTIF_ID = "notif_id"
    }
}

class RescheduleAllRemindersWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val prefs = UserPreferencesRepository(applicationContext).getSnapshot()
        WorkManager.getInstance(applicationContext).cancelAllWorkByTag("dayform_reminder")
        if (!prefs.notificationsEnabled) return Result.success()

        val db = (applicationContext as? com.dayform.app.DayFormApplication)?.container?.database
            ?: DayFormDatabase.build(applicationContext)
        val now = DayFormClock.nowKolkata()
        val today = now.toLocalDate()
        val horizonDays = 3L

        // Schedule Habits
        val habits = db.habitDao().getAllOnce().filter { !it.isArchived }
        habits.forEach { habit ->
            val times = AnalyticsEngine.parseStringList(habit.remindersJson)
            for (offset in 0L..horizonDays) {
                val date = today.plusDays(offset)
                if (!AnalyticsEngine.isHabitScheduledOn(habit, date)) continue
                times.forEachIndexed { idx, hhMm ->
                    val lt = runCatching { LocalTime.parse(hhMm) }.getOrNull() ?: return@forEachIndexed
                    val trigger = ZonedDateTime.of(LocalDateTime.of(date, lt), DayFormClock.ASIA_KOLKATA)
                    ReminderScheduler.scheduleSingleOccurrence(
                        context = applicationContext,
                        uniqueKey = "habit_${habit.id}_${date}_$idx",
                        triggerAt = trigger,
                        title = "Habit: ${habit.title}",
                        body = if (habit.isPositive) "Time to build your habit." else "Stay mindful today.",
                        channelId = NotificationChannels.HABITS,
                        notificationId = ("h_${habit.id}_$idx").hashCode()
                    )
                }
            }
        }

        // Schedule Tasks
        val tasks = db.taskDao().getAllOnce().filter { it.status != "COMPLETED" && it.status != "ARCHIVED" }
        tasks.forEach { task ->
            val times = AnalyticsEngine.parseStringList(task.remindersJson)
            for (offset in 0L..horizonDays) {
                val date = today.plusDays(offset)
                if (!AnalyticsEngine.isTaskScheduledOn(task, date)) continue
                times.forEachIndexed { idx, hhMm ->
                    val lt = runCatching { LocalTime.parse(hhMm) }.getOrNull() ?: return@forEachIndexed
                    val trigger = ZonedDateTime.of(LocalDateTime.of(date, lt), DayFormClock.ASIA_KOLKATA)
                    ReminderScheduler.scheduleSingleOccurrence(
                        context = applicationContext,
                        uniqueKey = "task_${task.id}_${date}_$idx",
                        triggerAt = trigger,
                        title = "Task: ${task.title}",
                        body = "Priority: ${task.priority}",
                        channelId = NotificationChannels.TASKS,
                        notificationId = ("t_${task.id}_$idx").hashCode()
                    )
                }
            }
        }

        // Schedule Routines
        val routines = db.routineDao().getAllOnce().filter { !it.isArchived }
        routines.forEach { routine ->
            val times = AnalyticsEngine.parseStringList(routine.remindersJson)
            for (offset in 0L..horizonDays) {
                val date = today.plusDays(offset)
                if (!AnalyticsEngine.isRoutineScheduledOn(routine, date)) continue
                times.forEachIndexed { idx, hhMm ->
                    val lt = runCatching { LocalTime.parse(hhMm) }.getOrNull() ?: return@forEachIndexed
                    val trigger = ZonedDateTime.of(LocalDateTime.of(date, lt), DayFormClock.ASIA_KOLKATA)
                    ReminderScheduler.scheduleSingleOccurrence(
                        context = applicationContext,
                        uniqueKey = "routine_${routine.id}_${date}_$idx",
                        triggerAt = trigger,
                        title = "Routine: ${routine.title}",
                        body = "Start your ${routine.routineType.lowercase()} flow.",
                        channelId = NotificationChannels.ROUTINES,
                        notificationId = ("r_${routine.id}_$idx").hashCode()
                    )
                }
            }
        }

        // Schedule Academic Classes
        val activeSem = db.academicDao().getSemestersOnce().firstOrNull { it.isActive }
        val activeVer = activeSem?.let { sem ->
            db.academicDao().getVersionsOnce().firstOrNull { it.semesterId == sem.id && it.isActive }
        }
        if (activeSem != null) {
            val allSlots = db.academicDao().getClassSlotsOnce()
            val allExceptions = db.academicDao().getExceptionsOnce()
            val allImportantDates = db.academicDao().getImportantDatesOnce()
            for (offset in 0L..horizonDays) {
                val date = today.plusDays(offset)
                val (isHoliday, classes) = AnalyticsEngine.effectiveClassesForDate(
                    date = date,
                    activeSemesterId = activeSem.id,
                    activeVersionId = activeVer?.id,
                    slots = allSlots,
                    exceptions = allExceptions,
                    importantDates = allImportantDates,
                    semesterStartDate = activeSem.startDate,
                    semesterEndDate = activeSem.endDate
                )
                if (isHoliday && classes.isEmpty()) continue
                classes.forEach { slot ->
                    val startLt = runCatching { LocalTime.parse(slot.startTime) }.getOrNull() ?: return@forEach
                    val remindLt = startLt.minusMinutes(slot.reminderMinutesBefore.toLong().coerceAtLeast(0L))
                    val trigger = ZonedDateTime.of(LocalDateTime.of(date, remindLt), DayFormClock.ASIA_KOLKATA)
                    ReminderScheduler.scheduleSingleOccurrence(
                        context = applicationContext,
                        uniqueKey = "class_${slot.id}_$date",
                        triggerAt = trigger,
                        title = "${slot.courseCode} • ${slot.courseTitle}",
                        body = "Room ${slot.roomNumber.ifBlank { "TBA" }} at ${slot.startTime}",
                        channelId = NotificationChannels.CLASSES,
                        notificationId = ("c_${slot.id}").hashCode()
                    )
                }
            }
        }

        return Result.success()
    }
}

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_TIME_CHANGED ||
            intent.action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            ReminderScheduler.enqueueRescheduleAll(context)
        }
    }
}

class NotificationActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_SNOOZE) {
            val title = intent.getStringExtra(ReminderWorker.KEY_TITLE) ?: "Redemption Reminder"
            val body = intent.getStringExtra(ReminderWorker.KEY_BODY) ?: ""
            val channel = intent.getStringExtra(ReminderWorker.KEY_CHANNEL) ?: NotificationChannels.HABITS
            val notifId = intent.getIntExtra(ReminderWorker.KEY_NOTIF_ID, 1001)
            NotificationManagerCompat.from(context).cancel(notifId)
            ReminderScheduler.scheduleSnooze(context, title, body, channel, notifId, minutes = 10)
        }
    }

    companion object {
        const val ACTION_SNOOZE = "com.dayform.app.ACTION_SNOOZE"
    }
}
