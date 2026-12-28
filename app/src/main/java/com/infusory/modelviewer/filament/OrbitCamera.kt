package com.infusory.modelviewer.filament

import kotlin.math.cos
import kotlin.math.sin

/**
 * Orbit state around a model's centre. Rotation changes yaw and pitch;
 * zoom scales the distance from the centre.
 */
class OrbitCamera {
    var yaw = 0.6f
        private set
    var pitch = 0.35f
        private set
    var zoom = 1f
        private set

    fun rotate(dxPx: Float, dyPx: Float) {
        yaw -= dxPx * ROTATE_SPEED
        pitch = (pitch + dyPx * ROTATE_SPEED).coerceIn(-MAX_PITCH, MAX_PITCH)
    }

    /** A factor above 1 means fingers are spreading, so the camera moves closer. */
    fun zoomBy(factor: Float) {
        zoom = (zoom / factor).coerceIn(MIN_ZOOM, MAX_ZOOM)
    }

    fun eye(center: FloatArray, baseDistance: Float): FloatArray {
        val distance = baseDistance * zoom
        val cosPitch = cos(pitch)
        return floatArrayOf(
            center[0] + distance * sin(yaw) * cosPitch,
            center[1] + distance * sin(pitch),
            center[2] + distance * cos(yaw) * cosPitch
        )
    }

    private companion object {
        const val ROTATE_SPEED = 0.01f
        const val MAX_PITCH = 1.45f
        const val MIN_ZOOM = 0.25f
        const val MAX_ZOOM = 3f
    }
}
