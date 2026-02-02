package com.manway.taskmine.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.manway.taskmine.model.DateRange
import com.manway.taskmine.model.Priority
import com.manway.taskmine.model.TaskInfo
import com.manway.taskmine.model.TaskStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class TaskView(val title: String) {
    Table("Table"),
    Card("Card"),
    Kanban("Kanban"),
    Calendar("Calendar")
}

@Composable
fun AddTaskForm(onAddTask: (TaskInfo) -> Unit, onDismiss: () -> Unit) {
    var taskName by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var place by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(Priority.Normal) }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Task") },
        text = {
            Column {
                OutlinedTextField(
                    value = taskName,
                    onValueChange = { taskName = it },
                    label = { Text("Task Name") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") }
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = place,
                    onValueChange = { place = it },
                    label = { Text("Place") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box {
                    OutlinedTextField(
                        value = priority.name,
                        onValueChange = {},
                        label = { Text("Priority") },
                        readOnly = true,
                        modifier = Modifier.clickable { expanded = true }
                    )
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        Priority.values().forEach { prio ->
                            DropdownMenuItem(text = { Text(prio.name) }, onClick = {
                                priority = prio
                                expanded = false
                            })
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (taskName.isNotBlank()) {
                        onAddTask(
                            TaskInfo(
                                id = "", // The ID will be assigned in HomeScreen
                                name = taskName,
                                taskStatus = TaskStatus.PENDING,
                                description = description,
                                place = place,
                                priority = priority
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1677FF))
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {

    val tasks = remember {
        mutableStateListOf<TaskInfo>().apply {
            for (i in 1..20) {
                val status = when (i % 3) {
                    0 -> TaskStatus.DONE
                    1 -> TaskStatus.PENDING
                    else -> TaskStatus.IN_PROGRESS
                }
                val priority = when (i % 4) {
                    0 -> Priority.High
                    1 -> Priority.Medium
                    2 -> Priority.Normal
                    else -> Priority.Low
                }
                add(TaskInfo(i.toString(), "Task $i", status, priority = priority))
            }
        }
    }

    var showDialog by remember { mutableStateOf(false) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var selectedTab by remember { mutableStateOf(TaskView.Table) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    LaunchedEffect(successMessage) {
        if (successMessage != null) {
            delay(3000)
            successMessage = null
        }
    }

    if (showDialog) {
        AddTaskForm(
            onAddTask = {
                val newId = (tasks.size + 1).toString()
                tasks.add(it.copy(id = newId))
                showDialog = false
                successMessage = "Task added successfully"
            },
            onDismiss = { showDialog = false }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(12.dp))
                TaskView.values().forEach { view ->
                    NavigationDrawerItem(
                        label = { Text(view.title) },
                        selected = view == selectedTab,
                        onClick = {
                            scope.launch { drawerState.close() }
                            selectedTab = view
                        },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("TaskMine") },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                HamburgerIcon()
                            }
                        }
                    )
                }
            ) {
                paddingValues ->
                Column(modifier = Modifier.padding(paddingValues).padding(16.dp)) {
                    Button(
                        onClick = { showDialog = true },
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1677FF))
                    ) {
                        Text("Add Task")
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    when (selectedTab) {
                        TaskView.Table -> TaskTable(tasks, onUpdate = { index, task -> tasks[index] = task }, onDelete = { tasks.removeAt(it) })
                        TaskView.Card -> TaskCards(tasks, onUpdate = { index, task -> tasks[index] = task }, onDelete = { tasks.removeAt(it) })
                        TaskView.Kanban -> TaskKanban(tasks, onUpdate = { index, task -> tasks[index] = task })
                        TaskView.Calendar -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Calendar View not implemented")
                        }
                    }
                }
            }
            AnimatedVisibility(
                visible = successMessage != null,
                modifier = Modifier.align(Alignment.TopCenter),
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut() + slideOutVertically()
            ) {
                Surface(
                    modifier = Modifier.padding(top = 16.dp),
                    shape = RoundedCornerShape(8.dp),
                    shadowElevation = 8.dp
                ) {
                    Text(
                        text = successMessage ?: "",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TaskTable(tasks: List<TaskInfo>, onUpdate: (Int, TaskInfo) -> Unit, onDelete: (Int) -> Unit) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
    ) {
        LazyColumn {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Name", modifier = Modifier.weight(2f), fontWeight = FontWeight.Bold)
                    Text("Status", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    Text("Priority", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    Text(
                        "Actions",
                        modifier = Modifier.weight(2f),
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End
                    )
                }
                Divider()
            }

            itemsIndexed(tasks) { index, task ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(task.name, modifier = Modifier.weight(2f))
                    Box(modifier = Modifier.weight(1f)) {
                        StatusTag(task.taskStatus)
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        PriorityTag(task.priority)
                    }
                    Row(
                        modifier = Modifier.weight(2f),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = {
                                val newStatus = when (task.taskStatus) {
                                    TaskStatus.PENDING -> TaskStatus.IN_PROGRESS
                                    TaskStatus.IN_PROGRESS -> TaskStatus.DONE
                                    TaskStatus.DONE -> TaskStatus.PENDING
                                }
                                onUpdate(index, task.copy(taskStatus = newStatus))
                            }
                        ) {
                            Text("Update")
                        }
                        TextButton(
                            onClick = { onDelete(index) },
                            colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFFF4D4F))
                        ) {
                            Text("Delete")
                        }
                    }
                }
                if (index < tasks.size - 1) {
                    Divider()
                }
            }
        }
    }
}

@Composable
fun HamburgerIcon(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.size(24.dp),
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(MaterialTheme.colorScheme.onSurface))
        Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(MaterialTheme.colorScheme.onSurface))
        Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(MaterialTheme.colorScheme.onSurface))
    }
}

@Composable
fun AntDesignCard(modifier: Modifier = Modifier, priority: Priority, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(8.dp),
                clip = false,
                ambientColor = priority.color,
                spotColor = priority.color
            ),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
    ) {
        content()
    }
}

@Composable
fun TaskCards(tasks: List<TaskInfo>, onUpdate: (Int, TaskInfo) -> Unit, onDelete: (Int) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 128.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(tasks) { index, task ->
            AntDesignCard(priority = task.priority) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(task.name, style = MaterialTheme.typography.titleMedium)
                    task.description?.let {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(it, style = MaterialTheme.typography.bodyMedium)
                    }
                    task.place?.let {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(it, style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    StatusTag(task.taskStatus)
                    Spacer(modifier = Modifier.height(8.dp))
                    PriorityTag(task.priority)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(
                            onClick = {
                                val newStatus = when (task.taskStatus) {
                                    TaskStatus.PENDING -> TaskStatus.IN_PROGRESS
                                    TaskStatus.IN_PROGRESS -> TaskStatus.DONE
                                    TaskStatus.DONE -> TaskStatus.PENDING
                                }
                                onUpdate(index, task.copy(taskStatus = newStatus))
                            }
                        ) {
                            Text("Update")
                        }
                        TextButton(
                            onClick = { onDelete(index) },
                            colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFFF4D4F))
                        ) {
                            Text("Delete")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TaskKanban(tasks: List<TaskInfo>, onUpdate: (Int, TaskInfo) -> Unit) {
    var selectedPriorities by remember { mutableStateOf(Priority.values().toSet()) }
    var priorityExpanded by remember { mutableStateOf(false) }

    var selectedTaskStatuses by remember { mutableStateOf(TaskStatus.values().toSet()) }
    var statusExpanded by remember { mutableStateOf(false) }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                Button(onClick = { priorityExpanded = true }) {
                    Text("Filter by Priority")
                }
                DropdownMenu(expanded = priorityExpanded, onDismissRequest = { priorityExpanded = false }) {
                    Priority.values().forEach { priority ->
                        DropdownMenuItem(text = { Text(priority.name) }, onClick = { 
                            selectedPriorities = if (selectedPriorities.contains(priority)) {
                                selectedPriorities - priority
                            } else {
                                selectedPriorities + priority
                            }
                        })
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box {
                Button(onClick = { statusExpanded = true }) {
                    Text("Filter by Status")
                }
                DropdownMenu(expanded = statusExpanded, onDismissRequest = { statusExpanded = false }) {
                    TaskStatus.values().forEach { status ->
                        DropdownMenuItem(text = { Text(status.name) }, onClick = { 
                            selectedTaskStatuses = if (selectedTaskStatuses.contains(status)) {
                                selectedTaskStatuses - status
                            } else {
                                selectedTaskStatuses + status
                            }
                        })
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TaskStatus.values().forEach { status ->
                if (selectedTaskStatuses.contains(status)) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(status.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp))
                        LazyColumn {
                            itemsIndexed(tasks.filter { it.taskStatus == status && selectedPriorities.contains(it.priority) }) { index, task ->
                                AntDesignCard(priority = task.priority) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(task.name, style = MaterialTheme.typography.titleMedium)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        StatusTag(task.taskStatus)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        PriorityTag(task.priority)
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
