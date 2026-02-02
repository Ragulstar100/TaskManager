
package com.manway.taskmine

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.manway.taskmine.ui.HomeScreen
import com.manway.taskmine.ui.MainScreen
import kotlin.math.roundToInt


// --- Device Presets ---
data class Device(val name: String, val size: DpSize)

val devicePresets = listOf(
    Device("Pixel 5 (Portrait)", DpSize(412.dp, 892.dp)),
    Device("Pixel 5 (Landscape)", DpSize(892.dp, 412.dp)),
    Device("Nexus 7 (Portrait)", DpSize(600.dp, 960.dp)),
    Device("Nexus 7 (Landscape)", DpSize(960.dp, 600.dp)),
    Device("Pixel Fold (Outer)", DpSize(412.dp, 1076.dp)),
    Device("Pixel Fold (Inner)", DpSize(848.dp, 1076.dp))
)

@Composable
fun App() {
    var currentScreen by remember { mutableStateOf("Main") }

    MaterialTheme {
        when (currentScreen) {
            "Main" -> MainScreen(onNavigateToHome = { currentScreen = "Home" }, onAddTaskGroup = {})
            "Home" -> DeveloperLayout { HomeScreen() }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeveloperLayout(children: @Composable () -> Unit) {
    var isDevViewVisible by remember { mutableStateOf(false) }

    // Set "Pixel 5 (Portrait)" as the default device
    val defaultDevice = devicePresets.find { it.name == "Pixel 5 (Portrait)" } ?: devicePresets.first()

    // State for modal position and size, initialized with the default device preset
    var modalOffset by remember { mutableStateOf(Offset(200f, 100f)) }
    var modalSize by remember { mutableStateOf(defaultDevice.size) }
    var selectedDeviceName by remember { mutableStateOf(defaultDevice.name) }
    var devicesMenuExpanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Main App Content (Desktop view)
        Scaffold(
            floatingActionButton = {
                FloatingActionButton(onClick = { isDevViewVisible = !isDevViewVisible }) {
                    Text("Dev")
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                children()
            }
        }

        // Floating, draggable, resizable modal
        if (isDevViewVisible) {
            val density = LocalDensity.current
            Surface(
                modifier = Modifier
                    .offset { IntOffset(modalOffset.x.roundToInt(), modalOffset.y.roundToInt()) }
                    .size(modalSize)
                    .shadow(8.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f))
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Content
                    Column {
                        // Title bar with device selector dropdown
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                                .pointerInput(Unit) { // This pointerInput is for dragging the whole window
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        modalOffset += dragAmount
                                    }
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box {
                                Row(
                                    modifier = Modifier.clickable { devicesMenuExpanded = true },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(selectedDeviceName, style = MaterialTheme.typography.titleSmall)
                                    Text(" ▼", style = MaterialTheme.typography.titleSmall)
                                }
                                DropdownMenu(
                                    expanded = devicesMenuExpanded,
                                    onDismissRequest = { devicesMenuExpanded = false }
                                ) {
                                    devicePresets.forEach { device ->
                                        DropdownMenuItem(
                                            text = { Text(device.name) },
                                            onClick = {
                                                modalSize = device.size
                                                selectedDeviceName = device.name
                                                devicesMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // App content inside the modal
                        Box(modifier = Modifier.weight(1f)) {
                            children()
                        }
                    }

                    // Resize handle (bottom right)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(20.dp)
                            .pointerInput(Unit) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    val newSize = with(density) {
                                        DpSize(
                                            (modalSize.width.toPx() + dragAmount.x).toDp(),
                                            (modalSize.height.toPx() + dragAmount.y).toDp()
                                        )
                                    }
                                    // Some minimum size constraint
                                    if (newSize.width > 200.dp && newSize.height > 300.dp) {
                                        modalSize = newSize
                                    }
                                }
                            }
                    ) {
                        // A visual for the handle
                        Box(modifier= Modifier.fillMaxSize().padding(4.dp).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), CircleShape))
                    }
                }
            }
        }
    }
}
