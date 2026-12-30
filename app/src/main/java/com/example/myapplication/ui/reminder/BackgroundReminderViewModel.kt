package com.example.myapplication.ui.reminder

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.myapplication.data.worker.QueueSummaryWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BackgroundReminderViewModel(context: Context) : ViewModel() {
    private val workManager = WorkManager.getInstance(context.applicationContext)
    private val _uiState = MutableStateFlow(BackgroundReminderUiState())
    val uiState: StateFlow<BackgroundReminderUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            workManager.getWorkInfosForUniqueWorkFlow(QueueSummaryWorker.UNIQUE_WORK_NAME)
                .collect { infos ->
                    val info = infos.lastOrNull()
                    _uiState.value = _uiState.value.copy(workStatus = info?.toDisplayStatus()
                        ?: "Not scheduled")
                }
        }
    }

    fun setRequireNetwork(required: Boolean) {
        _uiState.value = _uiState.value.copy(requireNetwork = required)
    }

    fun schedule() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(
                if (_uiState.value.requireNetwork) NetworkType.CONNECTED else NetworkType.NOT_REQUIRED
            )
            .build()
        val request = OneTimeWorkRequestBuilder<QueueSummaryWorker>()
            .setConstraints(constraints)
            .build()
        workManager.enqueueUniqueWork(
            QueueSummaryWorker.UNIQUE_WORK_NAME,
            ExistingWorkPolicy.KEEP,
            request
        )
    }

    fun cancel() {
        workManager.cancelUniqueWork(QueueSummaryWorker.UNIQUE_WORK_NAME)
    }

    private fun WorkInfo.toDisplayStatus(): String = when (state) {
        WorkInfo.State.ENQUEUED -> "ENQUEUED · Waiting"
        WorkInfo.State.RUNNING -> "RUNNING · Processing"
        WorkInfo.State.SUCCEEDED -> "SUCCEEDED · Complete"
        WorkInfo.State.FAILED -> "FAILED · Failed"
        WorkInfo.State.CANCELLED -> "CANCELLED · Cancelled"
        WorkInfo.State.BLOCKED -> "BLOCKED · Waiting"
    }
}
