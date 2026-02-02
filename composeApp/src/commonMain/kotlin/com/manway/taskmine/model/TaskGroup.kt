package com.manway.taskmine.model

import kotlinx.serialization.Serializable

@Serializable
data class TaskGroup(
    val id: String,
    val name: String,
    val description: String? = null,
    val createdAt: Long? = null
)
