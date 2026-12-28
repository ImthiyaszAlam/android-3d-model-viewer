package com.infusory.modelviewer.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.infusory.modelviewer.model.ModelCardState

/** Draws part labels and leader lines over the model surface. */
@Composable
fun LabelLayer(card: ModelCardState, modifier: Modifier = Modifier) {
    if (!card.labelsVisible) return

    val measurer = rememberTextMeasurer()
    val textColor = MaterialTheme.colorScheme.onSurface
    val labelStyle = TextStyle(color = textColor, fontSize = 12.sp)

    Canvas(modifier.fillMaxSize()) {
        // Reading labelTick here makes this draw pass rerun each rendered frame,
        // so the labels follow the model without recomposing.
        @Suppress("UNUSED_VARIABLE")
        val tick = card.labelTick

        val pad = 4.dp.toPx()
        val leader = 48.dp.toPx()
        val rowSpacing = 26.dp.toPx()

        card.labels.forEachIndexed { index, label ->
            val point = card.projectLabel(label.world) ?: return@forEachIndexed
            val anchor = Offset(point.x, point.y)

            // A fixed fan-out keeps neighbouring labels apart. It is not full collision avoidance.
            val onLeft = anchor.x < size.width / 2f
            val direction = if (onLeft) -1f else 1f
            val row = (index % 4) - 1.5f
            val end = Offset(anchor.x + direction * leader, anchor.y + row * rowSpacing)

            drawLine(textColor, anchor, end, strokeWidth = 1.5.dp.toPx())
            drawCircle(Color(0xFFFF5252), radius = 3.dp.toPx(), center = anchor)

            val text = measurer.measure(label.text, labelStyle)
            val left = if (onLeft) end.x - text.size.width - pad * 2 else end.x
            val top = end.y - text.size.height / 2f - pad
            drawRoundRect(
                color = Color(0xCC000000),
                topLeft = Offset(left, top),
                size = Size(text.size.width + pad * 2, text.size.height + pad * 2),
                cornerRadius = CornerRadius(6.dp.toPx())
            )
            drawText(text, topLeft = Offset(left + pad, top + pad))
        }
    }
}
