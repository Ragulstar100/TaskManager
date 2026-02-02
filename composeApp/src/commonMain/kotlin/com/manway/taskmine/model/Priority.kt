package com.manway.taskmine.model

import androidx.compose.ui.graphics.Color

enum class Priority(val color: Color) {
    High(Color.Red),
    Medium(Color.Green),
    Normal(Color.Blue),
    Low(Color.Gray)
}
