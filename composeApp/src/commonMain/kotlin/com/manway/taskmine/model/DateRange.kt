package com.manway.taskmine.model

import kotlinx.serialization.Serializable

@Serializable
data class DateRange(val from: Long, val to: Long)
