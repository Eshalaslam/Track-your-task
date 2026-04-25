package com.example.smarttaskscheduler.data.model

enum class TaskStatus {
    PENDING,        // Default
    IN_PROGRESS,    // Green
    DONE_TODAY,     // Blue (for recurring)
    COMPLETED,      // Red (forever completed)
}
