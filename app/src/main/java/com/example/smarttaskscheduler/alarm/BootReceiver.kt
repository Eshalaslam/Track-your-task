package com.example.smarttaskscheduler.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.smarttaskscheduler.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {

        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {

            val scheduler = AlarmScheduler(context)

            CoroutineScope(Dispatchers.IO).launch {

                val dao = AppDatabase.getDatabase(context).taskDao()
                val tasks = dao.getAllTasksOnce()

                tasks.filter { it.time > System.currentTimeMillis() }
                    .forEach { task ->
                        scheduler.schedule(task.id, task.title, task.time)
                    }
            }
        }
    }
}
