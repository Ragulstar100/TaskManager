package com.manway.taskmine.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.manway.taskmine.model.Priority
import com.manway.taskmine.model.TaskStatus

@Composable
fun StatusTag(status: TaskStatus) {
    val color = when (status) {
        TaskStatus.PENDING -> Color(0xFFFAAD14)
        TaskStatus.IN_PROGRESS -> Color(0xFF1677FF)
        TaskStatus.DONE -> Color(0xFF52C41A)
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.1f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(status.name, color = color, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun PriorityTag(priority: Priority) {
    val color = when (priority) {
        Priority.High -> Color(0xFFFF4D4F)
        Priority.Medium -> Color(0xFFFAAD14)
        Priority.Normal -> Color(0xFF1677FF)
        Priority.Low -> Color(0xFF52C41A)
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.1f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(priority.name, color = color, style = MaterialTheme.typography.labelSmall)
    }
}
