package com.rezzalab.demodata.workers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters

class DelayedNotificationWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        val manager = applicationContext.getSystemService(NotificationManager::class.java)
        val channelId = "lab5_notifications"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(channelId, "Lab 5", NotificationManager.IMPORTANCE_HIGH)
            )
        }
        manager.notify(
            5001,
            NotificationCompat.Builder(applicationContext, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Notificación programada")
                .setContentText(inputData.getString("input_message") ?: "Tarea completada")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build()
        )
        return Result.success()
    }
}
