package com.example.accounts_manager

import android.app.Application
import android.util.Log
import com.example.accounts_manager.backup.BackupScheduler
import com.example.accounts_manager.di.AppContainer
import com.example.accounts_manager.di.DefaultAppContainer
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AccountsApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()

        val originalHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US).format(Date())
                val logFile = File(filesDir, "crash_log.txt")
                logFile.appendText("[$timestamp] Crash on thread ${thread.name}\n")
                
                val sw = StringWriter()
                val pw = PrintWriter(sw)
                throwable.printStackTrace(pw)
                logFile.appendText(sw.toString())
                logFile.appendText("\n----------------------------------------\n\n")
            } catch (e: Exception) {
                Log.e("AccountsApplication", "Failed to write crash log", e)
            } finally {
                originalHandler?.uncaughtException(thread, throwable)
            }
        }

        container = DefaultAppContainer(this)
        BackupScheduler.scheduleDailyBackup(this)
    }
}
