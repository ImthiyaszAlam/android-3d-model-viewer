package com.infusory.modelviewer.ui

import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.infusory.modelviewer.model.ModelCardState

private const val FRAME_INTERVAL_NS = 1_000_000_000L / 30 // cap rendering at 30 fps

/**
 * One model in its own card. Normal mode: one-finger drag moves the card, pinch resizes it.
 * Interaction mode: one-finger drag rotates the model, pinch zooms it. The card stays still.
 */

@Composable
fun ModelCard(
    card: ModelCardState,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current.density

    LaunchedEffect(card) {
        var lastFrameNs = 0L
        while (true) {
            withFrameNanos { now ->
                if (now - lastFrameNs >= FRAME_INTERVAL_NS) {
                    lastFrameNs = now
                    card.renderFrame()
                }
            }
        }
    }

    Box(
        modifier = modifier
            .offset(card.x.dp, card.y.dp)
            .size(card.widthDp.dp, card.heightDp.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black)
            .pointerInput(card) { cardGestures(card, density) }
    ) {
        Column(Modifier.fillMaxSize()) {
            // The model and its labels get all the space above the controls.
            Box(Modifier
                .weight(1f)
                .fillMaxWidth()) {
                ModelSurface(card)
                LabelLayer(card)
            }
            CardControls(card = card, onClose = onClose)
        }
    }
}

@Composable
private fun ModelSurface(card: ModelCardState) {
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { context ->
            SurfaceView(context).apply {
                holder.addCallback(object : SurfaceHolder.Callback {
                    override fun surfaceCreated(holder: SurfaceHolder) =
                        card.attachSurface(holder.surface)

                    override fun surfaceChanged(
                        holder: SurfaceHolder,
                        format: Int,
                        width: Int,
                        height: Int
                    ) =
                        card.resizeSurface(width, height)

                    override fun surfaceDestroyed(holder: SurfaceHolder) =
                        card.detachSurface()
                })
            }
        },
    )
}


@Composable
private fun CardControls(card: ModelCardState, onClose: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outlineVariant),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            ControlChip(
                text = "Interact",
                active = card.interactionMode,
                accent = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
                onClick = { card.interactionMode = !card.interactionMode },
            )
            ControlChip(
                text = "Labels",
                active = card.labelsVisible,
                accent = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.weight(1f),
                onClick = { card.labelsVisible = !card.labelsVisible },
            )
            IconChip(
                icon = Icons.Filled.Close,
                contentDescription = "Close model",
                accent = MaterialTheme.colorScheme.error,
                modifier = Modifier.weight(0.6f),
                onClick = onClose,
            )
        }
    }
}

@Composable
private fun ControlChip(
    text: String,
    active: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(50)
    val fill = if (active) accent else Color.Transparent
    val border = if (active) accent else accent.copy(alpha = 0.45f)
    val content = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface

    Row(
        modifier = modifier
            .height(34.dp)
            .clip(shape)
            .background(fill)
            .border(1.dp, border, shape)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (active) {
            Box(
                Modifier
                    .size(6.dp)
                    .background(content, CircleShape),
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = content,
            maxLines = 1,
        )
    }
}

@Composable
private fun IconChip(
    icon: ImageVector,
    contentDescription: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .height(34.dp)
            .clip(shape)
            .border(1.dp, accent.copy(alpha = 0.45f), shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = accent,
            modifier = Modifier.size(18.dp),
        )
    }
}



/**
 * Routes gestures by pointer count: one finger drags, two or more fingers pinch.
 * Pinch and drag never run together, so the two modes cannot mix.
 */
private suspend fun PointerInputScope.cardGestures(card: ModelCardState, density: Float) {
    awaitEachGesture {
        awaitFirstDown()
        do {
            val event = awaitPointerEvent()
            val pressed = event.changes.filter { it.pressed }
            when {
                pressed.size >= 2 -> {
                    val zoom = event.calculateZoom()
                    if (zoom != 1f) card.pinch(zoom)
                    event.changes.forEach { if (it.positionChanged()) it.consume() }
                }

                pressed.size == 1 -> {
                    val change = pressed.first()
                    val delta = change.positionChange()
                    if (delta != Offset.Zero) {
                        card.drag(delta, density)
                        change.consume()
                    }
                }
            }
        } while (event.changes.any { it.pressed })
    }
}
