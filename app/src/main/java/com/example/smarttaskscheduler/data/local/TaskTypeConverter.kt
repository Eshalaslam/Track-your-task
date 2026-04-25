package com.example.smarttaskscheduler.data.local

import androidx.room.TypeConverter
import com.example.smarttaskscheduler.data.model.TaskType

class TaskTypeConverter {

    @TypeConverter
    fun fromTaskType(type: TaskType): String {
        return type.name
    }

    @TypeConverter
    fun toTaskType(value: String): TaskType {
        return TaskType.valueOf(value)
    }
}
