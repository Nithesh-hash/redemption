package com.dayform.app.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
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
                enableVibration(true)
            },
            NotificationChannel(TASKS, "Task Reminders", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Task due and recurring reminders"
                enableVibration(true)
            },
            NotificationChannel(ROUTINES, "Routine Reminders", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Morning, evening, study and custom routine prompts"
            },
            NotificationChannel(CLASSES, "Academic Class Alerts", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "VIT Academic Planner class reminders"
                enableVibration(true)
            }
        )
        manager.createNotificationChannels(channels)
    }
}

object ReminderScheduler {
    private const val TAG_REMINDER = "dayform_reminder"
    private const val ALARM_PREFS = "dayform_alarm_registry"
    private const val KEY_ACTIVE_CODES = "active_codes"
    private const val UNIQUE_PERIODIC_REFRESH = "redemption_periodic_alarm_refresh"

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

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return alarmManager.canScheduleExactAlarms()
    }

    fun openExactAlarmSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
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
        val triggerAt = DayFormClock.nowKolkata().plusMinutes(minutes)
        scheduleAlarmAt(
            context = context,
            uniqueKey = "snooze_${notificationId}_${System.currentTimeMillis()}",
            triggerAtMillis = triggerAt.toInstant().toEpochMilli(),
            title = title,
            body = body,
            channelId = channelId,
            notificationId = notificationId,
            bypassQuietHours = true
        )
    }

    fun scheduleTestNotification(context: Context, delaySeconds: Long = 5) {
        val triggerAtMillis = System.currentTimeMillis() + (delaySeconds * 1000L)
        scheduleAlarmAt(
            context = context,
            uniqueKey = "test_alarm_${System.currentTimeMillis()}",
            triggerAtMillis = triggerAtMillis,
            title = "Redemption Reminder Ready",
            body = "Background alarms are active even when the app is closed.",
            channelId = NotificationChannels.HABITS,
            notificationId = 99001,
            bypassQuietHours = true
        )
    }

    fun ensurePeriodicRefresh(context: Context) {
        val req = PeriodicWorkRequestBuilder<RescheduleAllRemindersWorker>(12, TimeUnit.HOURS)
            .addTag("dayform_reschedule_periodic")
            .build()
        WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
            UNIQUE_PERIODIC_REFRESH,
            ExistingPeriodicWorkPolicy.KEEP,
            req
        )
    }

    fun enqueueRescheduleAll(context: Context) {
        val appContext = context.applicationContext
        val req = OneTimeWorkRequestBuilder<RescheduleAllRemindersWorker>()
            .addTag("dayform_reschedule")
            .build()
        WorkManager.getInstance(appContext).enqueueUniqueWork(
            "reschedule_all_reminders",
            ExistingWorkPolicy.REPLACE,
            req
        )
    }

    internal fun cancelAllScheduledAlarms(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val prefs = context.getSharedPreferences(ALARM_PREFS, Context.MODE_PRIVATE)
        val existing = prefs.getStringSet(KEY_ACTIVE_CODES, emptySet()).orEmpty()
        existing.forEach { codeStr ->
            val code = codeStr.toIntOrNull() ?: return@forEach
            val intent = Intent(context, ReminderAlarmReceiver::class.java)
            val pi = PendingIntent.getBroadcast(
                context,
                code,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pi != null) {
                alarmManager.cancel(pi)
                pi.cancel()
            }
        }
        prefs.edit().remove(KEY_ACTIVE_CODES).apply()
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
        scheduleAlarmAt(
            context = context,
            uniqueKey = uniqueKey,
            triggerAtMillis = triggerAt.toInstant().toEpochMilli(),
            title = title,
            body = body,
            channelId = channelId,
            notificationId = notificationId,
            bypassQuietHours = false
        )
    }

    @SuppressLint("MissingPermission")
    private fun scheduleAlarmAt(
        context: Context,
        uniqueKey: String,
        triggerAtMillis: Long,
        title: String,
        body: String,
        channelId: String,
        notificationId: Int,
        bypassQuietHours: Boolean
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val reqCode = uniqueKey.hashCode()
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            putExtra(ReminderWorker.KEY_TITLE, title)
            putExtra(ReminderWorker.KEY_BODY, body)
            putExtra(ReminderWorker.KEY_CHANNEL, channelId)
            putExtra(ReminderWorker.KEY_NOTIF_ID, notificationId)
            putExtra(ReminderWorker.KEY_BYPASS_QUIET, bypassQuietHours)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val prefs = context.getSharedPreferences(ALARM_PREFS, Context.MODE_PRIVATE)
        val updated = prefs.getStringSet(KEY_ACTIVE_CODES, emptySet()).orEmpty().toMutableSet()
        updated.add(reqCode.toString())
        prefs.edit().putStringSet(KEY_ACTIVE_CODES, updated).apply()

        if (canScheduleExactAlarms(context)) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        }
    }

    internal suspend fun postNotificationNow(
        context: Context,
        title: String,
        body: String,
        channelId: String,
        notifId: Int,
        bypassQuietHours: Boolean = false
    ) {
        val prefs = UserPreferencesRepository(context).getSnapshot()
        if (!prefs.notificationsEnabled && !bypassQuietHours) return

        val nowTime = DayFormClock.nowKolkata().toLocalTime()
        if (!bypassQuietHours && isInQuietHours(nowTime, prefs.quietHoursEnabled, prefs.quietHoursStart, prefs.quietHoursEnd)) {
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        NotificationChannels.ensureCreated(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_SNOOZE
            putExtra(ReminderWorker.KEY_TITLE, title)
            putExtra(ReminderWorker.KEY_BODY, body)
            putExtra(ReminderWorker.KEY_CHANNEL, channelId)
            putExtra(ReminderWorker.KEY_NOTIF_ID, notifId)
        }
        val snoozePending = PendingIntent.getBroadcast(
            context,
            notifId + 50000,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openPending)
            .addAction(0, "Snooze 10m", snoozePending)
            .build()

        NotificationManagerCompat.from(context).notify(notifId, notification)
    }
}

class ReminderAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        val title = intent.getStringExtra(ReminderWorker.KEY_TITLE) ?: "Redemption Reminder"
        val body = intent.getStringExtra(ReminderWorker.KEY_BODY) ?: "Shape your day."
        val channelId = intent.getStringExtra(ReminderWorker.KEY_CHANNEL) ?: NotificationChannels.HABITS
        val notifId = intent.getIntExtra(ReminderWorker.KEY_NOTIF_ID, (System.currentTimeMillis() % 100000).toInt())
        val bypassQuiet = intent.getBooleanExtra(ReminderWorker.KEY_BYPASS_QUIET, false)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                ReminderScheduler.postNotificationNow(
                    context = appContext,
                    title = title,
                    body = body,
                    channelId = channelId,
                    notifId = notifId,
                    bypassQuietHours = bypassQuiet
                )
                if (!bypassQuiet) {
                    ReminderScheduler.enqueueRescheduleAll(appContext)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val title = inputData.getString(KEY_TITLE) ?: "Redemption Reminder"
        val body = inputData.getString(KEY_BODY) ?: "Shape your day."
        val channelId = inputData.getString(KEY_CHANNEL) ?: NotificationChannels.HABITS
        val notifId = inputData.getInt(KEY_NOTIF_ID, (System.currentTimeMillis() % 100000).toInt())
        val bypassQuiet = inputData.getBoolean(KEY_BYPASS_QUIET, false)

        ReminderScheduler.postNotificationNow(
            context = applicationContext,
            title = title,
            body = body,
            channelId = channelId,
            notifId = notifId,
            bypassQuietHours = bypassQuiet
        )
        return Result.success()
    }

    companion object {
        const val KEY_TITLE = "title"
        const val KEY_BODY = "body"
        const val KEY_CHANNEL = "channel"
        const val KEY_NOTIF_ID = "notif_id"
        const val KEY_BYPASS_QUIET = "bypass_quiet"
    }
}

class RescheduleAllRemindersWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val prefs = UserPreferencesRepository(applicationContext).getSnapshot()
        WorkManager.getInstance(applicationContext).cancelAllWorkByTag("dayform_reminder")
        ReminderScheduler.cancelAllScheduledAlarms(applicationContext)
        if (!prefs.notificationsEnabled) return Result.success()

        val db = (applicationContext as? com.dayform.app.DayFormApplication)?.container?.database
            ?: DayFormDatabase.build(applicationContext)
        val now = DayFormClock.nowKolkata()
        val today = now.toLocalDate()
        val horizonDays = 6L

        // Schedule Habits (skip dates already completed)
        val habits = db.habitDao().getAllOnce().filter { !it.isArchived }
        val habitLogSet = db.habitLogDao().getAllOnce()
            .filter { it.isCompleted }
            .mapTo(mutableSetOf()) { it.habitId to it.date }
        habits.forEach { habit ->
            val times = AnalyticsEngine.parseStringList(habit.remindersJson)
            for (offset in 0L..horizonDays) {
                val date = today.plusDays(offset)
                if (!AnalyticsEngine.isHabitScheduledOn(habit, date)) continue
                val dateIso = DayFormClock.formatIso(date)
                if ((habit.id to dateIso) in habitLogSet) continue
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
                        notificationId = ("h_${habit.id}_${date}_$idx").hashCode()
                    )
                }
            }
        }

        // Schedule One-Time & Recurring Tasks (respecting per-day task_logs for recurring tasks)
        val tasks = db.taskDao().getAllOnce().filter { it.status != "ARCHIVED" }
        val taskLogMap = db.taskLogDao().getAllOnce().associateBy { it.taskId to it.date }
        tasks.forEach { task ->
            val explicitReminders = AnalyticsEngine.parseStringList(task.remindersJson)
            val times = if (explicitReminders.isNotEmpty()) explicitReminders else listOfNotNull(task.dueTime?.takeIf { it.isNotBlank() })
            if (times.isEmpty()) return@forEach
            for (offset in 0L..horizonDays) {
                val date = today.plusDays(offset)
                if (!AnalyticsEngine.isTaskScheduledOn(task, date)) continue
                if (AnalyticsEngine.isTaskCompletedOnDate(task, date, taskLogMap)) continue
                times.forEachIndexed { idx, hhMm ->
                    val lt = runCatching { LocalTime.parse(hhMm) }.getOrNull() ?: return@forEachIndexed
                    val trigger = ZonedDateTime.of(LocalDateTime.of(date, lt), DayFormClock.ASIA_KOLKATA)
                    ReminderScheduler.scheduleSingleOccurrence(
                        context = applicationContext,
                        uniqueKey = "task_${task.id}_${date}_$idx",
                        triggerAt = trigger,
                        title = if (task.isRecurring) "Recurring Task: ${task.title}" else "Task: ${task.title}",
                        body = "Priority: ${task.priority}",
                        channelId = NotificationChannels.TASKS,
                        notificationId = ("t_${task.id}_${date}_$idx").hashCode()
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
                        notificationId = ("r_${routine.id}_${date}_$idx").hashCode()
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
                        notificationId = ("c_${slot.id}_$date").hashCode()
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
            intent.action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            intent.action == Intent.ACTION_TIME_CHANGED ||
            intent.action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            NotificationChannels.ensureCreated(context)
            ReminderScheduler.ensurePeriodicRefresh(context)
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
