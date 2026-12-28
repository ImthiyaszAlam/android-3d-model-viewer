package com.infusory.modelviewer.model


import androidx.compose.ui.geometry.Size

/** Places cards in a two-column grid so they don't cover each other. */
object CardLayout {
    private const val GAP_DP = 12f

    data class Slot(val x: Float, val y: Float, val size: Float)

    fun slot(index: Int, canvasDp: Size): Slot {
        if (canvasDp.width <= 0f) {
            // Canvas not measured yet: use a safe default.
            return Slot(GAP_DP, GAP_DP, ModelCardState.DEFAULT_SIZE_DP)
        }
        val size = ((canvasDp.width - 3 * GAP_DP) / 2f)
            .coerceAtMost(ModelCardState.MAX_DP)
        val column = index % 2
        val row = index / 2
        return Slot(
            x = GAP_DP + column * (size + GAP_DP),
            y = GAP_DP + row * (size + GAP_DP),
            size = size,
        )
    }
}