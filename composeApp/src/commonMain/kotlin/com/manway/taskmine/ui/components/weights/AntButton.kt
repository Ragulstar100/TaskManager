package com.manway.taskmine.ui.components.weights

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class AntButtonType {
    Primary,
    Default
}

@Composable
fun AntButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    type: AntButtonType = AntButtonType.Default,
    content: @Composable () -> Unit
) {
    when (type) {
        AntButtonType.Primary -> Button(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(6.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1677FF))
        ) {
            content()
        }
        AntButtonType.Default -> TextButton(
            onClick = onClick,
            modifier = modifier
        ) {
            content()
        }
    }
}
