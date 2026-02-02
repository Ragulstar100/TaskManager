# TaskMine Project Workflow

This document outlines the development workflow and architecture of the TaskMine project, providing a guide for developers to understand and extend the application.

## 1. Project Structure

The project follows a standard Kotlin Multiplatform structure. The core logic and UI are located in `composeApp/src/commonMain`.

-   `composeApp/src/commonMain/kotlin/com/manway/taskmine/model`: Contains the data models for the application.
    -   `TaskInfo.kt`: The central data class for a task.
    -   `TaskStatus.kt`: Enum for task statuses.
    -   `Priority.kt`: Enum for task priorities, including associated colors.
    -   `DateRange.kt`: Data class for date ranges (future use).
-   `composeApp/src/commonMain/kotlin/com/manway/taskmine/ui`: Contains all Jetpack Compose UI components.
    -   `HomeScreen.kt`: The main screen of the application, which orchestrates all other UI components and holds the application state.
    -   `DragAndDrop.kt`: Contains the reusable composables (`Draggable`, `DragTarget`, `DragAndDropContainer`) for the drag-and-drop functionality.
-   `composeApp/src/commonMain/composeResources`: Contains project resources. (Note: The `raw` folder is not supported and should not be used).

## 2. Data Models & Schema

The application's data revolves around the `TaskInfo` model.

-   **`TaskInfo`**: Represents a single task. It includes an `id`, `name`, `taskStatus`, an optional `description`, `place`, `dateRange`, and a `priority`.
-   **`TaskStatus`**: An enum representing the task's current state (`PENDING`, `IN_PROGRESS`, `DONE`).
-   **`Priority`**: An enum for the task's importance (`High`, `Medium`, `Normal`, `Low`), which also defines a `Color` for UI representation.

## 3. UI Component Architecture

The UI is built entirely with Jetpack Compose, centered around the `HomeScreen` composable.

-   **`HomeScreen`**:
    -   Manages the state of the task list (`tasks`).
    -   Handles the visibility of the `AddTaskForm` dialog.
    -   Contains the `TabRow` to switch between different views (`Table`, `Card`, `Kanban`).
    -   Renders the appropriate view based on the `selectedTab`.

-   **Task Views**:
    -   **`TaskTable`**: Displays tasks in a `LazyColumn` with headers.
    -   **`TaskCards`**: Displays tasks in a `LazyVerticalGrid` using the custom `AntDesignCard`.
    -   **`TaskKanban`**: A more complex view that displays tasks in columns based on their `TaskStatus`.

-   **Core Components**:
    -   **`AddTaskForm`**: A dialog for creating new tasks. It takes an `onAddTask` lambda to pass the new `TaskInfo` object back to the `HomeScreen`.
    -   **`AntDesignCard`**: A custom `Surface`-based card that displays a shadow colored according to the task's `priority`. This is used in `TaskCards` and `TaskKanban`.
    -   **`PriorityTag` & `StatusTag`**: Small `Surface` composables used to display the priority and status of a task in a visually distinct way.

## 4. Drag-and-Drop Workflow (Kanban)

The drag-and-drop functionality allows users to change a task's status by moving it between columns in the Kanban view.

1.  **`DragAndDropContainer`**: This composable wraps the entire drag-and-drop area (`TaskKanban`) and provides the `DragState` via a `CompositionLocal`. It is also responsible for rendering the draggable item while it's being moved.

2.  **`Draggable`**: Each task card in the Kanban view is wrapped in a `Draggable` composable. When a drag gesture is detected, it updates the `DragState` with the item's data (`TaskInfo`) and its current position.

3.  **`DragTarget`**: Each status column in the Kanban view is wrapped in a `DragTarget`. It monitors the drag state. When a draggable item is dropped within its bounds, it fires the `onDrop` lambda, passing the `TaskInfo` data.

4.  **State Update**: The `onDrop` lambda in `TaskKanban` finds the task in the main `tasks` list and updates its `taskStatus` to the status of the column it was dropped into. Compose recomposes the UI to reflect the change.

## 5. Filtering Workflow (Kanban)

The Kanban view has two filters: one for **Priority** and one for **Task Status**.

1.  **State Management**: The `TaskKanban` composable holds the state for the selected priorities (`selectedPriorities`) and statuses (`selectedTaskStatuses`) in a `Set`.

2.  **Dropdown Menus**:
    -   Two `OutlinedButton`s trigger `DropdownMenu`s.
    -   Each `DropdownMenuItem` contains a `Checkbox` to show the current selection state.
    -   Clicking a menu item adds or removes the corresponding enum from the state `Set`.

3.  **Filtering Logic**:
    -   Before rendering the Kanban board, the main `tasks` list is filtered based on the `selectedPriorities` and `selectedTaskStatuses` sets.
    -   The UI then renders only the columns and tasks that match the filter criteria.

## Example: How to Add an "Edit Task" Feature

To illustrate the workflow, here is a high-level guide to implementing an "edit task" feature.

1.  **Create `EditTaskForm`**: Create a new composable similar to `AddTaskForm`, but pre-filled with the existing task's data. It would take a `TaskInfo` object as a parameter and an `onUpdateTask: (TaskInfo) -> Unit` lambda.

2.  **Add an "Edit" Button**: Add an "Edit" button to the actions in `TaskTable` and `TaskCards`.

3.  **Manage State in `HomeScreen`**:
    -   Create a new state variable in `HomeScreen`, for example: `var taskToEdit by remember { mutableStateOf<TaskInfo?>(null) }`.
    -   When the "Edit" button is clicked, set `taskToEdit` to the corresponding task.
    -   When `taskToEdit` is not null, show the `EditTaskForm`.

4.  **Update the Task**: The `onUpdateTask` lambda from `EditTaskForm` would find the task in the main `tasks` list (e.g., by its `id`) and replace it with the updated `TaskInfo` object.
