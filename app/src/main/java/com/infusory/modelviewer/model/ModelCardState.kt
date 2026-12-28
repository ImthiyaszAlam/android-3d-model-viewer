package com.infusory.modelviewer.model

import android.view.Surface
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.infusory.modelviewer.filament.ModelRenderer

@Stable
class ModelCardState(
    val id: Long,
    val title: String,
    private val renderer: ModelRenderer,
    val labels: List<LabelPoint>,
    initialX: Float,
    initialY: Float,
    initialSize: Float,
) {
    var x by mutableFloatStateOf(initialX)
        private set
    var y by mutableFloatStateOf(initialY)
        private set
    var widthDp by mutableFloatStateOf(DEFAULT_SIZE_DP)
        private set
    var heightDp by mutableFloatStateOf(DEFAULT_SIZE_DP)
        private set

    var interactionMode by mutableStateOf(false)
    var labelsVisible by mutableStateOf(false)

    var labelTick by mutableIntStateOf(0)
        private set

    /** Normal mode moves the card, keeping it on screen. Interaction mode rotates the model. */
    fun drag(deltaPx: Offset, density: Float, canvasDp: Size) {
        if (interactionMode) {
            renderer.rotate(deltaPx.x, deltaPx.y)
        } else {
            x += deltaPx.x / density
            y += deltaPx.y / density
            keepOnScreen(canvasDp)
        }
    }

    /** Normal mode resizes the card, keeping its proportions and the screen limits. Interaction mode zooms the model. */
    fun pinch(factor: Float, canvasDp: Size) {
        if (interactionMode) {
            renderer.zoom(factor)
            return
        }
        val aspect = heightDp / widthDp
        val newWidth = (widthDp * factor).coerceIn(MIN_DP, maxWidth(canvasDp, aspect))
        widthDp = newWidth
        heightDp = newWidth * aspect
        keepOnScreen(canvasDp)
    }

    /** Shrinks the card if it no longer fits, then moves it back inside the canvas. Call when the canvas size changes. */
    fun fitTo(canvasDp: Size) {
        if (canvasDp.width <= 0f || canvasDp.height <= 0f) return // not measured yet
        val aspect = heightDp / widthDp
        val limit = maxWidth(canvasDp, aspect)
        if (widthDp > limit) {
            widthDp = limit
            heightDp = limit * aspect
        }
        keepOnScreen(canvasDp)
    }

    /** The largest width where both the card's width and its scaled height fit on the canvas. */
    private fun maxWidth(canvasDp: Size, aspect: Float): Float {
        if (canvasDp.width <= 0f || canvasDp.height <= 0f) return MAX_DP
        return minOf(MAX_DP, canvasDp.width, canvasDp.height / aspect).coerceAtLeast(MIN_DP)
    }

    private fun keepOnScreen(canvasDp: Size) {
        if (canvasDp.width <= 0f || canvasDp.height <= 0f) return
        x = x.coerceIn(0f, (canvasDp.width - widthDp).coerceAtLeast(0f))
        y = y.coerceIn(0f, (canvasDp.height - heightDp).coerceAtLeast(0f))
    }

    fun renderFrame() {
        renderer.render()
        if (labelsVisible) labelTick++
    }

    fun attachSurface(surface: Surface) = renderer.attachSurface(surface)

    fun resizeSurface(width: Int, height: Int) = renderer.resize(width, height)

    fun detachSurface() = renderer.detachSurface()

    fun projectLabel(world: FloatArray) = renderer.project(world)

    fun destroy() = renderer.destroy()

    companion object {
        const val DEFAULT_SIZE_DP = 320f
        const val MIN_DP = 160f
        const val MAX_DP = 900f
    }
}