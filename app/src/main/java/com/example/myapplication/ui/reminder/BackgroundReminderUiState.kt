package com.example.myapplication.ui.reminder

data class BackgroundReminderUiState(
    val workStatus: String = "Not scheduled",
    val requireNetwork: Boolean = false
)
