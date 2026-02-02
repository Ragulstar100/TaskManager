package com.manway.taskmine.model

import kotlinx.serialization.Serializable

enum class TaskStatus {
    PENDING,
    IN_PROGRESS,
    DONE
}


@Serializable
data class TaskInfo(
    val id: String,
    val name: String,
    val taskStatus: TaskStatus,
    val description: String? = null,
    val place: String? = null,
    val dateRange: DateRange? = null,
    val priority: Priority = Priority.Normal
)
