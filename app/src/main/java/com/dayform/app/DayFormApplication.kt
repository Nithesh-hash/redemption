package com.dayform.app

import android.app.Application
import com.dayform.app.data.local.DayFormDatabase
import com.dayform.app.data.preferences.UserPreferencesRepository
import com.dayform.app.data.repository.DayFormRepository
import com.dayform.app.notifications.NotificationChannels
import com.dayform.app.notifications.ReminderScheduler

class AppContainer(application: Application) {
    val database: DayFormDatabase by lazy { DayFormDatabase.build(application) }
    val preferencesRepository: UserPreferencesRepository by lazy { UserPreferencesRepository(application) }
    val repository: DayFormRepository by lazy { DayFormRepository(database, preferencesRepository) }
}

class DayFormApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationChannels.ensureCreated(this)
        ReminderScheduler.ensurePeriodicRefresh(this)
        ReminderScheduler.enqueueRescheduleAll(this)
    }
}
