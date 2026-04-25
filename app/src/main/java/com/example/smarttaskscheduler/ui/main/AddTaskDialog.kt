package com.example.smarttaskscheduler.ui.main

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.smarttaskscheduler.data.local.entity.Task
import com.example.smarttaskscheduler.data.model.TaskType
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AddTaskDialog(
    existingTask: Task? = null,
    onDismiss: () -> Unit,
    onAdd: (String, Long, TaskType) -> Unit,
    onUpdate: (Task) -> Unit = {}
) {

    var title by remember { mutableStateOf(existingTask?.title ?: "") }
    var selectedTime by remember { mutableStateOf(existingTask?.time) }
    var selectedType by remember { mutableStateOf(existingTask?.taskType ?: TaskType.ONE_TIME) }
    var expanded by remember { mutableStateOf(false) }

    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,

        confirmButton = {
            TextButton(
                onClick = {
                    if (title.isBlank() || selectedTime == null) {
                        Toast.makeText(context, "Fill all fields", Toast.LENGTH_SHORT).show()
                        return@TextButton
                    }

                    if (existingTask == null) {
                        onAdd(title, selectedTime!!, selectedType)
                    } else {
                        onUpdate(
                            existingTask.copy(
                                title = title,
                                time = selectedTime!!,
                                taskType = selectedType
                            )
                        )
                    }
                }
            ) {
                Text(if (existingTask == null) "Add" else "Update")
            }
        },

        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },

        title = {
            Text(if (existingTask == null) "New Task" else "Edit Task")
        },

        text = {
            Column {

                // ---------- TITLE ----------
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task Title") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))

                // ---------- DATE & TIME ----------
                Button(
                    onClick = {

                        val now = Calendar.getInstance()
                        val calendar = Calendar.getInstance()

                        val datePicker = DatePickerDialog(
                            context,
                            { _, year, month, day ->

                                calendar.set(Calendar.YEAR, year)
                                calendar.set(Calendar.MONTH, month)
                                calendar.set(Calendar.DAY_OF_MONTH, day)

                                val timePicker = TimePickerDialog(
                                    context,
                                    { _, hour, minute ->

                                        calendar.set(Calendar.HOUR_OF_DAY, hour)
                                        calendar.set(Calendar.MINUTE, minute)
                                        calendar.set(Calendar.SECOND, 0)
                                        calendar.set(Calendar.MILLISECOND, 0)

                                        val chosenTime = calendar.timeInMillis
                                        val currentTime = System.currentTimeMillis()

                                        if (chosenTime <= currentTime) {
                                            Toast.makeText(
                                                context,
                                                "Select a future time",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            return@TimePickerDialog
                                        }

                                        selectedTime = chosenTime
                                    },
                                    now.get(Calendar.HOUR_OF_DAY),
                                    now.get(Calendar.MINUTE),
                                    true
                                )

                                // Prevent past time if today selected
                                if (year == now.get(Calendar.YEAR) &&
                                    month == now.get(Calendar.MONTH) &&
                                    day == now.get(Calendar.DAY_OF_MONTH)
                                ) {
                                    timePicker.updateTime(
                                        now.get(Calendar.HOUR_OF_DAY),
                                        now.get(Calendar.MINUTE)
                                    )
                                }

                                timePicker.show()
                            },
                            now.get(Calendar.YEAR),
                            now.get(Calendar.MONTH),
                            now.get(Calendar.DAY_OF_MONTH)
                        )

                        // Prevent past dates
                        datePicker.datePicker.minDate = System.currentTimeMillis()

                        datePicker.show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Select Date & Time")
                }

                selectedTime?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Scheduled: ${
                            SimpleDateFormat(
                                "dd MMM yyyy, HH:mm",
                                Locale.getDefault()
                            ).format(Date(it))
                        }"
                    )
                }

                Spacer(Modifier.height(12.dp))

                // ---------- TASK TYPE DROPDOWN ----------
                Box {

                    Button(
                        onClick = { expanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(selectedType.name)
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        TaskType.entries.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type.name) },
                                onClick = {
                                    selectedType = type
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        }
    )
}
