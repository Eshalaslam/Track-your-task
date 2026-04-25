package com.example.smarttaskscheduler.ui.main

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smarttaskscheduler.SmartTaskSchedulerTheme
import com.example.smarttaskscheduler.data.local.entity.Task
import com.example.smarttaskscheduler.data.model.TaskStatus
import com.example.smarttaskscheduler.data.model.TaskType
import com.example.smarttaskscheduler.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    100
                )
            }
        }

        setContent {
            SmartTaskSchedulerTheme {
                MainScreen()
            }
        }
    }
}

@Composable
fun TaskScreen(taskViewModel: TaskViewModel = viewModel()) {

    var selectedType by remember { mutableStateOf(TaskType.ONE_TIME) }
    var taskInput by remember { mutableStateOf("") }
    var selectedTime by remember { mutableStateOf<Long?>(null) }
    var typeMenuExpanded by remember { mutableStateOf(false) }

    var editingTask by remember { mutableStateOf<Task?>(null) }

    val context = LocalContext.current
    val tasks by taskViewModel.tasks.collectAsStateWithLifecycle()

    val dateFormatter = remember {
        SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // ---------- INPUT ----------
        OutlinedTextField(
            value = taskInput,
            onValueChange = { taskInput = it },
            label = { Text("Enter Task") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        // ---------- DATE PICKER ----------
        Button(
            onClick = {
                val calendar = Calendar.getInstance()
                DatePickerDialog(
                    context,
                    { _, y, m, d ->
                        calendar.set(y, m, d)
                        TimePickerDialog(
                            context,
                            { _, h, min ->
                                calendar.set(Calendar.HOUR_OF_DAY, h)
                                calendar.set(Calendar.MINUTE, min)
                                calendar.set(Calendar.SECOND, 0)

                                val chosenTime = calendar.timeInMillis

                                if (chosenTime <= System.currentTimeMillis()) {
                                    Toast.makeText(
                                        context,
                                        "Please select a future date & time",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    return@TimePickerDialog
                                }

                                selectedTime = chosenTime

                            },
                            calendar.get(Calendar.HOUR_OF_DAY),
                            calendar.get(Calendar.MINUTE),
                            true
                        ).show()
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                ).show()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Select Date & Time")
        }

        selectedTime?.let {
            Text("Scheduled: ${dateFormatter.format(Date(it))}")
        }

        Spacer(Modifier.height(8.dp))

        // ---------- TYPE DROPDOWN ----------
        Text("Task Type")

        Box {
            Button(onClick = { typeMenuExpanded = true }) {
                Text(selectedType.name)
            }

            DropdownMenu(
                expanded = typeMenuExpanded,
                onDismissRequest = { typeMenuExpanded = false }
            ) {
                TaskType.entries.forEach { type ->
                    DropdownMenuItem(
                        text = { Text(type.name) },
                        onClick = {
                            selectedType = type
                            typeMenuExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // ---------- ADD BUTTON ----------
        Button(
            enabled = taskInput.isNotBlank() && selectedTime != null,
            onClick = {
                taskViewModel.addTask(
                    title = taskInput,
                    time = selectedTime!!,
                    taskType = selectedType
                )
                taskInput = ""
                selectedTime = null
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add Task")
        }

        Spacer(Modifier.height(16.dp))

        // ---------- TASK LIST ----------
        LazyColumn {

            items(tasks, key = { it.id }) { task ->

                val cardColor = when (task.status) {
                    TaskStatus.PENDING -> MaterialTheme.colorScheme.surface
                    TaskStatus.IN_PROGRESS -> MaterialTheme.colorScheme.tertiaryContainer
                    TaskStatus.DONE_TODAY -> MaterialTheme.colorScheme.primaryContainer
                    TaskStatus.COMPLETED -> MaterialTheme.colorScheme.errorContainer
                }

                var menuExpanded by remember { mutableStateOf(false) }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {

                    Column(Modifier.padding(16.dp)) {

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

                        // ---------- PRIMARY ACTIONS ----------
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                            TextButton(
                                onClick = { taskViewModel.markInProgress(task) }
                            ) {
                                Text("In-Progress")
                            }

                            TextButton(
                                onClick = { taskViewModel.completeOccurrence(task) }
                            ) {
                                Text("Done")
                            }

                            TextButton(
                                onClick = { taskViewModel.undoStatus(task) }
                            ) {
                                Text("Undo")
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            TextButton(
                                onClick = { taskViewModel.disableTaskForever(task) }
                            ) {
                                Text("Complete")
                            }

                            Box {
                                IconButton(onClick = { menuExpanded = true }) {
                                    Icon(Icons.Default.MoreVert, contentDescription = null)
                                }

                                DropdownMenu(
                                    expanded = menuExpanded,
                                    onDismissRequest = { menuExpanded = false }
                                ) {

                                    DropdownMenuItem(
                                        text = { Text("Edit") },
                                        onClick = {
                                            editingTask = task
                                            menuExpanded = false
                                        }
                                    )

                                    DropdownMenuItem(
                                        text = { Text("Delete") },
                                        onClick = {
                                            taskViewModel.deleteTask(task)
                                            menuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ---------- EDIT DIALOG ----------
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

