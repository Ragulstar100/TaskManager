# TaskMine Project

TaskMine is a multiplatform task management application built with Jetpack Compose. It provides a flexible and visually organized way to manage tasks.

## Current Features

This project is currently in a prototyping phase. The following features have been implemented:

*   **Multiple Task Views:**
    *   **Table View:** A simple, spreadsheet-like view of all tasks.
    *   **Card View:** A grid-based layout displaying tasks as individual cards.
    *   **Kanban View:** A board-style view to visualize task workflow, with columns for different statuses.

*   **Task Management:**
    *   **Add Tasks:** Users can add new tasks with a name, description, place, and priority through a dialog form.
    *   **Update Task Status:**
        *   In the Table and Card views, users can cycle through statuses using an "Update" button.
        *   In the Kanban view, users can change a task's status by dragging and dropping it into a different status column.
    *   **Delete Tasks:** Tasks can be deleted from the Table and Card views.

*   **Kanban View Enhancements:**
    *   **Drag-and-Drop:** Implemented a full drag-and-drop system to change task statuses visually.
    *   **Filtering:** Added Ant Design-style dropdowns to filter the Kanban board by both **Priority** and **Task Status**.

*   **Custom UI Components:**
    *   **Ant Design-Style Card:** Replaced the default Material Card with a custom `AntDesignCard` composable that mimics the look and feel of Ant Design.
    *   **Priority Shadow:** The custom card displays a shadow color-coded to the task's priority (High, Medium, Normal, Low), providing a quick visual cue.

## Model Schema

The application's data is structured using the following Kotlin data classes:

### `TaskInfo.kt`

Defines the core task object.

```kotlin
package com.manway.taskmine.model

import kotlinx.serialization.Serializable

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
```

### `TaskStatus.kt`

Represents the different statuses a task can have.

```kotlin
package com.manway.taskmine.model

enum class TaskStatus {
    PENDING,
    IN_PROGRESS,
    DONE
}
```

### `Priority.kt`

Represents the priority levels for a task, each with an associated color.

```kotlin
package com.manway.taskmine.model

import androidx.compose.ui.graphics.Color

enum class Priority(val color: Color) {
    High(Color.Red),
    Medium(Color.Green),
    Normal(Color.Blue),
    Low(Color.Gray)
}
```

### `DateRange.kt`

Represents a date range (currently included in `TaskInfo` but not yet used in the UI).

```kotlin
package com.manway.taskmine.model

import kotlinx.serialization.Serializable

@Serializable
data class DateRange(val from: Long, val to: Long)
```
