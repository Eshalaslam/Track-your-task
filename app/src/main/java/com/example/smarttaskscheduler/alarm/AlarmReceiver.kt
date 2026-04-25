package com.example.smarttaskscheduler.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.smarttaskscheduler.R
import com.example.smarttaskscheduler.data.local.AppDatabase
import com.example.smarttaskscheduler.data.model.TaskType
import com.example.smarttaskscheduler.data.model.TaskStatus
import com.example.smarttaskscheduler.ui.main.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {

        val isSnooze = intent?.getBooleanExtra("IS_SNOOZE", false) ?: false
        val action = intent?.action
        val taskId = intent?.getIntExtra("TASK_ID", -1) ?: -1
        val title = intent?.getStringExtra("TASK_TITLE") ?: "Task Reminder"

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val scheduler = AlarmScheduler(context)

        when (action) {

            "SNOOZE_5" -> {
                snoozeTask(scheduler, taskId, title, 5)
                notificationManager.cancel(taskId)
                return
            }

            "SNOOZE_10" -> {
                snoozeTask(scheduler, taskId, title, 10)
                notificationManager.cancel(taskId)
                return
            }

            "SNOOZE_60" -> {
                snoozeTask(scheduler, taskId, title, 60)
                notificationManager.cancel(taskId)
                return
            }

            "DONE" -> {
                scheduler.cancel(taskId)

                CoroutineScope(Dispatchers.IO).launch {
                    val dao = AppDatabase.getDatabase(context).taskDao()
                    val task = dao.getAllTasksOnce().find { it.id == taskId }
                    task?.let {
                        dao.updateTask(it.copy(status = TaskStatus.COMPLETED))
                    }
                }

                notificationManager.cancel(taskId)
                return
            }
        }

        showNotification(context, taskId, title)

        if (!isSnooze) {
            handleRecurrence(context, scheduler, taskId)
        }
    }

    // -----------------------------
    // Notification
    // -----------------------------

    private fun showNotification(context: Context, taskId: Int, title: String) {

        val channelId = "task_channel"

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Task Reminders",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        // Open App
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val openAppPendingIntent = PendingIntent.getActivity(
            context,
            taskId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Snooze 5
        val snooze5Intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "SNOOZE_5"
            putExtra("TASK_ID", taskId)
            putExtra("TASK_TITLE", title)
        }

        val snooze5Pending = PendingIntent.getBroadcast(
            context,
            taskId * 10 + 1,
            snooze5Intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Snooze 10
        val snooze10Intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "SNOOZE_10"
            putExtra("TASK_ID", taskId)
            putExtra("TASK_TITLE", title)
        }

        val snooze10Pending = PendingIntent.getBroadcast(
            context,
            taskId * 10 + 2,
            snooze10Intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Snooze 60
        val snooze60Intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "SNOOZE_60"
            putExtra("TASK_ID", taskId)
            putExtra("TASK_TITLE", title)
        }

        val snooze60Pending = PendingIntent.getBroadcast(
            context,
            taskId * 10 + 3,
            snooze60Intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Done
        val doneIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = "DONE"
            putExtra("TASK_ID", taskId)
            putExtra("TASK_TITLE", title)
        }

        val donePending = PendingIntent.getBroadcast(
            context,
            taskId * 10 + 4,
            doneIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setContentTitle("Reminder")
            .setContentText(title)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent)
            .addAction(0, "Snooze 5m", snooze5Pending)
            .addAction(0, "Snooze 10m", snooze10Pending)
            .addAction(0, "Snooze 1h", snooze60Pending)
            .addAction(0, "Done", donePending)
            .build()

        notificationManager.notify(taskId, notification)
    }

    // -----------------------------
    // Snooze
    // -----------------------------

    private fun snoozeTask(
        scheduler: AlarmScheduler,
        taskId: Int,
        title: String,
        minutes: Int
    ) {
        val newTime = System.currentTimeMillis() + minutes * 60 * 1000L

        scheduler.schedule(
            taskId = taskId,
            title = title,
            time = newTime,
            isSnooze = true
        )
    }

    // -----------------------------
    // Recurrence
    // -----------------------------

    private fun handleRecurrence(
        context: Context,
        scheduler: AlarmScheduler,
        taskId: Int
    ) {

        CoroutineScope(Dispatchers.IO).launch {

            val dao = AppDatabase.getDatabase(context).taskDao()
            val task = dao.getAllTasksOnce().find { it.id == taskId }

            task?.let {

                if (it.status == TaskStatus.COMPLETED) return@launch

                val nextTime = when (it.taskType) {

                    TaskType.DAILY ->
                        it.time + 24 * 60 * 60 * 1000L

                    TaskType.WEEKLY ->
                        it.time + 7 * 24 * 60 * 60 * 1000L

                    TaskType.MONTHLY -> {
                        val calendar = Calendar.getInstance()
                        calendar.timeInMillis = it.time
                        calendar.add(Calendar.MONTH, 1)
                        calendar.timeInMillis
                    }

                    TaskType.ONE_TIME -> null
                }

                nextTime?.let { time ->

                    dao.updateTask(
                        it.copy(
                            time = time,
                            status = TaskStatus.PENDING
                        )
                    )

                    scheduler.schedule(it.id, it.title, time)
                }
            }
        }
    }
}