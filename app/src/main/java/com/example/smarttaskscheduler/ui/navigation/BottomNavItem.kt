package com.example.smarttaskscheduler.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.List
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {

    object All : BottomNavItem(
        route = "all",
        title = "All",
        icon = Icons.Default.List
    )

    object Daily : BottomNavItem(
        route = "daily",
        title = "Daily",
        icon = Icons.Default.CalendarToday
    )

    object Weekly : BottomNavItem(
        route = "weekly",
        title = "Weekly",
        icon = Icons.Default.CalendarToday
    )

    object Monthly : BottomNavItem(
        route = "monthly",
        title = "Monthly",
        icon = Icons.Default.CalendarToday
    )

    object OneTime : BottomNavItem(
        route = "onetime",
        title = "One-Time",
        icon = Icons.Default.CalendarToday
    )
}
