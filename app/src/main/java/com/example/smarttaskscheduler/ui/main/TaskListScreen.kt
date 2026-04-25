package com.example.smarttaskscheduler.ui.main

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smarttaskscheduler.viewmodel.TaskViewModel
import com.example.smarttaskscheduler.data.model.TaskType
import com.example.smarttaskscheduler.data.model.TaskStatus
import com.example.smarttaskscheduler.data.local.entity.Task
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.ui.graphics.Color

@Composable
fun TaskListScreen(
    taskViewModel: TaskViewModel,
    filterType: TaskType? = null,
    showTodayOnly: Boolean = false,
    modifier: Modifier = Modifier
) {

    val allTasks by taskViewModel.tasks.collectAsStateWithLifecycle()
    var editingTask by remember { mutableStateOf<Task?>(null) }

    val dateFormatter = remember {
        SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    }

    val todayStart = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    val todayEnd = todayStart + 24 * 60 * 60 * 1000L

    val tasks = allTasks.filter { task ->
        val matchesType = filterType == null || task.taskType == filterType
        val matchesToday = if (showTodayOnly) {
            task.time in todayStart until todayEnd
        } else true
        matchesType && matchesToday
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp)
    ) {

        items(tasks, key = { it.id }) { task ->

            val dismissState = rememberSwipeToDismissBoxState(
                confirmValueChange = { value ->
                    if (value == SwipeToDismissBoxValue.EndToStart ||
                        value == SwipeToDismissBoxValue.StartToEnd
                    ) {
                        taskViewModel.deleteTask(task)
                        true
                    } else false
                }
            )

            SwipeToDismissBox(
                state = dismissState,
                backgroundContent = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Text(
                            text = "Delete",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            ) {

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    elevation = CardDefaults.cardElevation(6.dp)
                ) {

                    Column(modifier = Modifier.padding(16.dp)) {

                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(
                            text = "Due: ${dateFormatter.format(Date(task.time))}",
                            style = MaterialTheme.typography.bodySmall
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(
                            text = "Type: ${task.taskType.name}",
                            style = MaterialTheme.typography.bodySmall
                        )

                        Spacer(Modifier.height(12.dp))

                        TaskActionButtons(
                            task = task,
                            viewModel = taskViewModel,
                            onEdit = { editingTask = task }
                        )
                    }
                }
            }
        }
    }

    editingTask?.let { task ->
        AddTaskDialog(
            existingTask = task,
            onDismiss = { editingTask = null },
            onAdd = { _, _, _ -> },
            onUpdate = {
                taskViewModel.updateTask(it)
                editingTask = null
            }
        )
    }
}
@Composable
private fun TaskActionButtons(
    task: Task,
    viewModel: TaskViewModel,
    onEdit: () -> Unit
) {

    var statusExpanded by remember { mutableStateOf(false) }
    var actionExpanded by remember { mutableStateOf(false) }

    val statusColor = when (task.status) {
        TaskStatus.PENDING -> Color.Gray
        TaskStatus.IN_PROGRESS -> Color(0xFF2196F3)     // 🔵 Blue
        TaskStatus.DONE_TODAY -> Color(0xFF4CAF50)      // 🟢 Green
        TaskStatus.COMPLETED -> Color(0xFFF44336)       // 🔴 Red
    }

    val statusText = when (task.status) {
        TaskStatus.PENDING -> "Pending"
        TaskStatus.IN_PROGRESS -> "In Progress"
        TaskStatus.DONE_TODAY -> "Done Today"
        TaskStatus.COMPLETED -> "Completed"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // STATUS BUTTON
        Box(modifier = Modifier.weight(1f)) {

            Button(
                onClick = { statusExpanded = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = statusColor
                )
            ) {
                Text(statusText)
            }

            DropdownMenu(
                expanded = statusExpanded,
                onDismissRequest = { statusExpanded = false }
            ) {

                if (task.status != TaskStatus.IN_PROGRESS) {
                    DropdownMenuItem(
                        text = { Text("In Progress") },
                        onClick = {
                            viewModel.markInProgress(task)
                            statusExpanded = false
                        }
                    )
                }

                if (task.status != TaskStatus.DONE_TODAY) {
                    DropdownMenuItem(
                        text = { Text("Done Today") },
                        onClick = {
                            viewModel.completeOccurrence(task)
                            statusExpanded = false
                        }
                    )
                }

                if (task.status != TaskStatus.COMPLETED) {
                    DropdownMenuItem(
                        text = { Text("Complete Forever") },
                        onClick = {
                            viewModel.disableTaskForever(task)
                            statusExpanded = false
                        }
                    )
                }
            }
        }

        // ACTION BUTTON
        Box(modifier = Modifier.weight(1f)) {

            OutlinedButton(
                onClick = { actionExpanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Actions")
            }

            DropdownMenu(
                expanded = actionExpanded,
                onDismissRequest = { actionExpanded = false }
            ) {

                DropdownMenuItem(
                    text = { Text("Undo") },
                    onClick = {
                        viewModel.undoStatus(task)
                        actionExpanded = false
                    }
                )

                DropdownMenuItem(
                    text = { Text("Edit") },
                    onClick = {
                        onEdit()
                        actionExpanded = false
                    }
                )

                DropdownMenuItem(
                    text = { Text("Delete") },
                    onClick = {
                        viewModel.deleteTask(task)
                        actionExpanded = false
                    }
                )
            }
        }
    }
}