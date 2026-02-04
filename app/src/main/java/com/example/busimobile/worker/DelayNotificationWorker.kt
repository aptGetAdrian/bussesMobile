package com.example.busimobile.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.busimobile.MainActivity
import com.example.busimobile.R
import com.example.busimobile.data.model.RecentDelay
import com.example.busimobile.data.repository.DelayRepository
import com.example.busimobile.util.PreferencesManager
import com.example.busimobile.util.Resource
import kotlinx.coroutines.flow.first

class DelayNotificationWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    private val delayRepository = DelayRepository()
    private val preferencesManager = PreferencesManager.getInstance(context)

    override suspend fun doWork(): Result {
        if (!preferencesManager.delayNotificationsEnabled) {
            return Result.success()
        }

        val result = delayRepository.getRecentDelays().first { it !is Resource.Loading }
        return when (result) {
            is Resource.Success -> {
                val delays = result.data ?: emptyList()
                processDelays(delays)
                Result.success()
            }
            is Resource.Error -> {
                Result.retry()
            }
            is Resource.Loading -> Result.success()
        }
    }

    private fun processDelays(delays: List<RecentDelay>) {
        val previousIds = preferencesManager.lastSeenDelayIds
        val currentIds = delays.map { it.id }.toSet()

        val newDelayIds = currentIds - previousIds
        val newDelays = delays.filter { it.id in newDelayIds }

        if (newDelays.isNotEmpty()) {
            sendNotification(newDelays)
        }

        preferencesManager.lastSeenDelayIds = currentIds
    }

    private fun sendNotification(newDelays: List<RecentDelay>) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
        }

        createNotificationChannel()

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val title = context.getString(R.string.new_delays_title)
        val message = if (newDelays.size == 1) {
            val delay = newDelays.first()
            context.getString(
                R.string.new_delay_notification,
                delay.stopName ?: context.getString(R.string.unknown_stop),
                delay.lineCode ?: delay.lineId.toString(),
                delay.delayMinutes
            )
        } else {
            context.getString(R.string.multiple_new_delays, newDelays.size)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_delay)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = context.getString(R.string.delay_notification_channel_name)
            val descriptionText = context.getString(R.string.delay_notification_channel_desc)
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
                enableVibration(true)
                enableLights(true)
            }
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "delay_notifications"
        const val NOTIFICATION_ID = 1001
        const val WORK_NAME = "delay_notification_work"
    }
}
