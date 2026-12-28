package com.infusory.modelviewer.model

import android.view.Surface
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import com.infusory.modelviewer.filament.ModelRenderer

/**
 * UI state for one model card. Positions and sizes are in dp; gesture deltas arrive in pixels
 * and are converted here. Owned by the ViewModel so it survives configuration changes.
 */
@Stable
class ModelCardState(
    val id: Long,
    val title: String,
    private val renderer: ModelRenderer,
    val labels: List<LabelPoint>,
    initialX: Float,
    initialY: Float,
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

    /** Bumped once per rendered frame so the label layer redraws without recomposing. */
    var labelTick by mutableIntStateOf(0)
        private set

    /** Normal mode moves the card. Interaction mode rotates the model. */
    fun drag(deltaPx: Offset, density: Float) {
        if (interactionMode) {
            renderer.rotate(deltaPx.x, deltaPx.y)
        } else {
            x += deltaPx.x / density
            y += deltaPx.y / density
        }
    }

    /** Normal mode resizes the card (keeping its aspect ratio). Interaction mode zooms the model. */
    fun pinch(factor: Float) {
        if (interactionMode) {
            renderer.zoom(factor)
            return
        }
        val newWidth = (widthDp * factor).coerceIn(MIN_DP, MAX_DP)
        val ratio = newWidth / widthDp
        widthDp = newWidth
        heightDp = (heightDp * ratio).coerceIn(MIN_DP, MAX_DP)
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
