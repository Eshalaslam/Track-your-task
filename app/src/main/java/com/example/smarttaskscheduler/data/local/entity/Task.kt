package com.example.smarttaskscheduler.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.smarttaskscheduler.data.model.TaskType
import com.example.smarttaskscheduler.data.model.TaskStatus


@Entity(tableName = "tasks")
data class Task(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,

    val time: Long,

    val taskType: TaskType = TaskType.ONE_TIME,

    val status: TaskStatus = TaskStatus.PENDING
)

