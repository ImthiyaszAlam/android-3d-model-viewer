package com.infusory.modelviewer.ui.theme


import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ModelViewerShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),   // model cards
    large = RoundedCornerShape(18.dp),    // picker rows
    extraLarge = RoundedCornerShape(24.dp), // dialogs
)

@Composable
fun ModelViewerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ModelViewerColors,
        shapes = ModelViewerShapes,
        content = content,
    )
}