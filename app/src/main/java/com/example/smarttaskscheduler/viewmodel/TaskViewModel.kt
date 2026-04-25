package com.example.smarttaskscheduler.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smarttaskscheduler.alarm.AlarmScheduler
import com.example.smarttaskscheduler.data.local.AppDatabase
import com.example.smarttaskscheduler.data.local.entity.Task
import com.example.smarttaskscheduler.data.model.TaskStatus
import com.example.smarttaskscheduler.data.model.TaskType
import com.example.smarttaskscheduler.data.repository.TaskRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).taskDao()
    private val repository = TaskRepository(dao)

    private val scheduler = AlarmScheduler(application)

    // -----------------------------
    // All Tasks Flow
    // -----------------------------

    val tasks = repository.allTasks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // -----------------------------
    // Add Task
    // -----------------------------

    fun addTask(title: String, time: Long, taskType: TaskType) {
        viewModelScope.launch {

            val currentTime = System.currentTimeMillis()

            if (time <= currentTime) return@launch

            val task = Task(
                title = title,
                time = time,
                taskType = taskType,
                status = TaskStatus.PENDING
            )

            val id = repository.insert(task).toInt()

            scheduler.schedule(id, title, time)
        }
    }

    // -----------------------------
    // Delete Task
    // -----------------------------

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            scheduler.cancel(task.id)
            repository.delete(task)
        }
    }

    // -----------------------------
    // Update Full Task (Edit)
    // -----------------------------

    fun updateTask(task: Task) {
        viewModelScope.launch {

            scheduler.cancel(task.id)
            repository.update(task)

            if (task.status != TaskStatus.COMPLETED) {
                scheduler.schedule(task.id, task.title, task.time)
            }
        }
    }

    // -----------------------------
    // Mark In Progress
    // -----------------------------

    fun markInProgress(task: Task) {
        viewModelScope.launch {

            repository.update(task.copy(status = TaskStatus.IN_PROGRESS))

            if (task.status == TaskStatus.COMPLETED) {
                scheduler.schedule(task.id, task.title, task.time)
            }
        }
    }

    // -----------------------------
    // Done For Today (Recurrence Safe)
    // -----------------------------

    fun completeOccurrence(task: Task) {
        viewModelScope.launch {

            if (task.taskType == TaskType.ONE_TIME) {
                repository.update(task.copy(status = TaskStatus.COMPLETED))
                scheduler.cancel(task.id)
                return@launch
            }

            val nextTime = when (task.taskType) {

                TaskType.DAILY ->
                    task.time + 24 * 60 * 60 * 1000L

                TaskType.WEEKLY ->
                    task.time + 7 * 24 * 60 * 60 * 1000L

                TaskType.MONTHLY -> {
                    val calendar = Calendar.getInstance()
                    calendar.timeInMillis = task.time
                    calendar.add(Calendar.MONTH, 1)
                    calendar.timeInMillis
                }

                TaskType.ONE_TIME -> null
            }

            nextTime?.let {

                repository.update(
                    task.copy(
                        time = it,
                        status = TaskStatus.DONE_TODAY
                    )
                )

                scheduler.schedule(task.id, task.title, it)
            }
        }
    }

    // -----------------------------
    // Disable Forever
    // -----------------------------

    fun disableTaskForever(task: Task) {
        viewModelScope.launch {

            scheduler.cancel(task.id)

            repository.update(
                task.copy(status = TaskStatus.COMPLETED)
            )
        }
    }

    // -----------------------------
    // Undo Status
    // -----------------------------

    fun undoStatus(task: Task) {
        viewModelScope.launch {

            val updatedTask = task.copy(status = TaskStatus.PENDING)

            repository.update(updatedTask)

            if (updatedTask.status != TaskStatus.COMPLETED) {
                scheduler.schedule(
                    updatedTask.id,
                    updatedTask.title,
                    updatedTask.time
                )
            }
        }
    }
}