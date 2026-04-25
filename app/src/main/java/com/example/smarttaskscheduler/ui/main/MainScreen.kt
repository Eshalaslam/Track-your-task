package com.example.smarttaskscheduler.ui.main

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smarttaskscheduler.viewmodel.TaskViewModel
import com.example.smarttaskscheduler.data.model.TaskType

@Composable
fun MainScreen(taskViewModel: TaskViewModel = viewModel()) {

    var selectedTab by remember { mutableStateOf("ALL") }
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(

        bottomBar = {

            Column {

                Button(
                    onClick = { showAddDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Add Task")
                }

                NavigationBar {

                    NavigationBarItem(
                        selected = selectedTab == "ALL",
                        onClick = { selectedTab = "ALL" },
                        label = { Text("All") },
                        icon = {}
                    )

                    NavigationBarItem(
                        selected = selectedTab == "TODAY",
                        onClick = { selectedTab = "TODAY" },
                        label = { Text("Today") },
                        icon = {}
                    )

                    NavigationBarItem(
                        selected = selectedTab == "DAILY",
                        onClick = { selectedTab = "DAILY" },
                        label = { Text("Daily") },
                        icon = {}
                    )

                    NavigationBarItem(
                        selected = selectedTab == "WEEKLY",
                        onClick = { selectedTab = "WEEKLY" },
                        label = { Text("Weekly") },
                        icon = {}
                    )

                    NavigationBarItem(
                        selected = selectedTab == "MONTHLY",
                        onClick = { selectedTab = "MONTHLY" },
                        label = { Text("Monthly") },
                        icon = {}
                    )
                }
            }
        }

    ) { paddingValues ->

        val filterType = when (selectedTab) {
            "DAILY" -> TaskType.DAILY
            "WEEKLY" -> TaskType.WEEKLY
            "MONTHLY" -> TaskType.MONTHLY
            else -> null
        }

        val showTodayOnly = selectedTab == "TODAY"

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            TaskListScreen(
                taskViewModel = taskViewModel,
                filterType = filterType,
                showTodayOnly = showTodayOnly
            )
        }
    }

    if (showAddDialog) {
        AddTaskDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { title, time, type ->
                taskViewModel.addTask(title, time, type)
                showAddDialog = false
            }
        )
    }
}
