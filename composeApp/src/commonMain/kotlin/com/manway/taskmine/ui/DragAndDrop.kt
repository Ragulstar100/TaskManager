package com.manway.taskmine.ui

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.toSize
import kotlin.math.roundToInt

class DragState {
    var isDragging by mutableStateOf(false)
    var dragPosition by mutableStateOf(Offset.Zero)
    var dragOffsetInItem by mutableStateOf(Offset.Zero)
    var draggableContent by mutableStateOf<(@Composable () -> Unit)?>(null)
    var dataToDrop by mutableStateOf<Any?>(null)
}

val LocalDragState = compositionLocalOf { DragState() }

@Composable
fun <T> Draggable(modifier: Modifier = Modifier, dataToDrop: T, content: @Composable () -> Unit) {
    val dragState = LocalDragState.current
    var currentPosition by remember { mutableStateOf(Offset.Zero) }

    Box(modifier = modifier
        .onGloballyPositioned {
            currentPosition = it.positionInWindow()
        }
        .pointerInput(Unit) {
            detectDragGestures(
                onDragStart = { offset ->
                    dragState.isDragging = true
                    dragState.dataToDrop = dataToDrop
                    dragState.draggableContent = { content() }
                    dragState.dragOffsetInItem = offset
                    dragState.dragPosition = currentPosition + offset
                },
                onDragEnd = {
                    dragState.isDragging = false
                    dragState.dragOffsetInItem = Offset.Zero
                }
            ) { change, dragAmount ->
                change.consume()
                dragState.dragPosition += dragAmount
            }
        }) {
        content()
    }
}

@Composable
fun <T> DragTarget(
    modifier: Modifier = Modifier,
    onDrop: (T) -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    val dragState = LocalDragState.current
    var boundingBox by remember { mutableStateOf<Rect?>(null) }

    LaunchedEffect(dragState.isDragging, boundingBox) {
        if (!dragState.isDragging && boundingBox?.contains(dragState.dragPosition) == true) {
            (dragState.dataToDrop as? T)?.let(onDrop)
        }
    }

    Box(modifier = modifier.onGloballyPositioned {
        boundingBox = it.getBoundsInWindow()
    }) {
        content()
    }
}

@Composable
fun DragAndDropContainer(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val state = remember { DragState() }
    CompositionLocalProvider(LocalDragState provides state) {
        Box(modifier = modifier) {
            content()
            if (state.isDragging) {
                state.draggableContent?.let { draggable ->
                    Box(
                        modifier = Modifier
                            .offset {
                                val p = state.dragPosition - state.dragOffsetInItem
                                IntOffset(p.x.roundToInt(), p.y.roundToInt())
                            }
                            .graphicsLayer(alpha = 0.5f)
                    ) {
                        draggable()
                    }
                }
            }
        }
    }
}

fun LayoutCoordinates.getBoundsInWindow(): Rect {
    return Rect(positionInWindow(), size.toSize())
}
