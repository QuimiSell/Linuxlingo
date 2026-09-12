package com.linuxlingo.app

import android.app.Application
import com.linuxlingo.app.worker.StreakReminderWorker

class LinuxLingoApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        StreakReminderWorker.schedule(this)
    }
}
