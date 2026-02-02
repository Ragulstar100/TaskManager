package com.manway.taskmine.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.manway.taskmine.model.TaskGroup
import com.manway.taskmine.ui.components.icons.ContentCopy
import com.manway.taskmine.ui.components.weights.AntButton
import com.manway.taskmine.ui.components.weights.AntIcon
import com.manway.taskmine.ui.components.weights.AntIconButton
import com.manway.taskmine.ui.components.weights.AntText
import com.manway.taskmine.util.getCurrentTimeMillis
import kotlinx.serialization.json.Json

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(onNavigateToHome: () -> Unit, onAddTaskGroup: () -> Unit) {
    var showDialog by remember { mutableStateOf(false) }
    val taskGroups = remember { mutableStateListOf<TaskGroup>() }

    if (showDialog) {
        AddTaskGroupDialog(
            onDismiss = { showDialog = false },
            onAddTaskGroup = { taskGroup ->
                taskGroups.add(taskGroup.copy(id = (taskGroups.size + 1).toString()))
                showDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { AntText("TaskMine") },
                actions = {
                    AntButton(onClick = onNavigateToHome) {
                        AntText("Go to Home")
                    }
                    AntIconButton(onClick = { showDialog = true }) {
                        AntText("A", style = MaterialTheme.typography.titleLarge)
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp)) {
            item {
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    AntText("Name", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    AntText("Description", modifier = Modifier.weight(2f), style = MaterialTheme.typography.titleMedium)
                }
                Divider()
            }
            items(taskGroups) { group ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    AntText(group.name, modifier = Modifier.weight(1f))
                    AntText(group.description ?: "", modifier = Modifier.weight(2f))
                }
                Divider()
            }
        }
    }
}

@Composable
fun AddTaskGroupDialog(onDismiss: () -> Unit, onAddTaskGroup: (TaskGroup) -> Unit) {
    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("Form", "JSON")

    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var jsonString by remember { mutableStateOf("") }
    val clipboardManager = LocalClipboardManager.current

    val jsonPlaceholder = """
        {
          "id": "1",
          "name": "New Task Group",
          "description": "This is a new task group created from JSON.",
          "createdAt": ${getCurrentTimeMillis()}
        }
    """.trimIndent()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { AntText("Add Task Group") },
        text = {
            Column {
                TabRow(selectedTabIndex = selectedTabIndex) {
                    tabs.forEachIndexed { index, title ->
                        Tab(selected = selectedTabIndex == index, onClick = { selectedTabIndex = index }, text = { AntText(title) })
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                when (selectedTabIndex) {
                    0 -> {
                        Column {
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { AntText("Group Name") },
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = description,
                                onValueChange = { description = it },
                                label = { AntText("Description") }
                            )
                        }
                    }
                    1 -> {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AntText("JSON Data", style = MaterialTheme.typography.bodyMedium)
                                AntIconButton(onClick = { clipboardManager.setText(AnnotatedString(jsonPlaceholder)) }) {
                                    AntIcon(imageVector = ContentCopy, contentDescription = "Copy JSON Placeholder")
                                }
                            }
                            OutlinedTextField(
                                value = jsonString,
                                onValueChange = { jsonString = it },
                                placeholder = { AntText(jsonPlaceholder) },
                                maxLines = 8,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            AntButton(
                onClick = {
                    if (selectedTabIndex == 0 && name.isNotBlank()) {
                        onAddTaskGroup(TaskGroup(id = "", name = name, description = description, createdAt = getCurrentTimeMillis()))
                    } else if (selectedTabIndex == 1 && jsonString.isNotBlank()) {
                        try {
                            val taskGroup = Json.decodeFromString<TaskGroup>(jsonString)
                            onAddTaskGroup(taskGroup)
                        } catch (e: Exception) {
                            println("JSON parsing failed: ${e.message}")
                        }
                    }
                    onDismiss()
                }
            ) {
                AntText("Add")
            }
        },
        dismissButton = {
            AntButton(onClick = onDismiss) {
                AntText("Cancel")
            }
        }
    )
}
