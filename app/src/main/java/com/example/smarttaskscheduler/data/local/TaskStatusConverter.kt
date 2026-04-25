package com.example.smarttaskscheduler.data.local

import androidx.room.TypeConverter
import com.example.smarttaskscheduler.data.model.TaskStatus

class TaskStatusConverter {

    @TypeConverter
    fun fromStatus(status: TaskStatus): String = status.name

    @TypeConverter
    fun toStatus(value: String): TaskStatus =
        TaskStatus.valueOf(value)
}
