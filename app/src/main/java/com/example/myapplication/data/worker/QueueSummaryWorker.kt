package com.example.myapplication.data.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.myapplication.data.notification.ReminderNotification
import kotlinx.coroutines.delay

class QueueSummaryWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        delay(WORK_DURATION_MILLIS)
        ReminderNotification.show(applicationContext)
        return Result.success()
    }

    companion object {
        const val WORK_DURATION_MILLIS = 10_000L
        const val UNIQUE_WORK_NAME = "queue_summary_reminder_work"
    }
}
