package com.example.smarttaskscheduler.data.repository

import com.example.smarttaskscheduler.data.local.dao.TaskDao
import com.example.smarttaskscheduler.data.local.entity.Task
import com.example.smarttaskscheduler.data.model.TaskType
import com.example.smarttaskscheduler.data.model.TaskStatus   // ✅ MISSING IMPORT
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {

    val allTasks: Flow<List<Task>> = taskDao.getAllTasks()

    suspend fun insert(task: Task): Long {
        return taskDao.insertTask(task)
    }

    suspend fun delete(task: Task) {
        taskDao.deleteTask(task)
    }

    suspend fun update(task: Task) {
        taskDao.updateTask(task)
    }

    fun getTasksByType(type: TaskType): Flow<List<Task>> {
        return taskDao.getTasksByType(type)
    }

    // Optional partial status update
    suspend fun updateTaskStatus(taskId: Int, status: TaskStatus) {
        taskDao.updateTaskStatus(taskId, status)
    }
}