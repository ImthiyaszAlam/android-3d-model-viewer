package com.infusory.modelviewer.filament

import kotlin.math.sqrt
import kotlin.math.tan

/** Column-major 4x4 helpers using the OpenGL and Filament conventions. */
object Math3D {

    fun lookAt(eye: FloatArray, center: FloatArray, up: FloatArray): FloatArray {
        val f = normalize(subtract(center, eye))
        val s = normalize(cross(f, up))
        val u = cross(s, f)
        return floatArrayOf(
            s[0], u[0], -f[0], 0f,
            s[1], u[1], -f[1], 0f,
            s[2], u[2], -f[2], 0f,
            -dot(s, eye), -dot(u, eye), dot(f, eye), 1f
        )
    }

    fun perspective(fovYDeg: Float, aspect: Float, near: Float, far: Float): FloatArray {
        val f = (1.0 / tan(Math.toRadians(fovYDeg.toDouble()) / 2.0)).toFloat()
        return floatArrayOf(
            f / aspect, 0f, 0f, 0f,
            0f, f, 0f, 0f,
            0f, 0f, (far + near) / (near - far), -1f,
            0f, 0f, (2f * far * near) / (near - far), 0f
        )
    }

    /** Returns a * b. */
    fun multiply(a: FloatArray, b: FloatArray): FloatArray {
        val out = FloatArray(16)
        for (column in 0..3) for (row in 0..3) {
            var sum = 0f
            for (k in 0..3) sum += a[k * 4 + row] * b[column * 4 + k]
            out[column * 4 + row] = sum
        }
        return out
    }

    /** Returns m * v for a vec4. */
    fun transform(m: FloatArray, v: FloatArray): FloatArray = FloatArray(4) { row ->
        m[row] * v[0] + m[4 + row] * v[1] + m[8 + row] * v[2] + m[12 + row] * v[3]
    }

    /** Builds translation * rotation * scale from a position, a unit quaternion (x, y, z, w) and a scale. */
    fun fromTRS(t: FloatArray, q: FloatArray, s: FloatArray): FloatArray {
        val x = q[0]; val y = q[1]; val z = q[2]; val w = q[3]
        val xx = x * x; val yy = y * y; val zz = z * z
        val xy = x * y; val xz = x * z; val yz = y * z
        val wx = w * x; val wy = w * y; val wz = w * z
        return floatArrayOf(
            (1f - 2f * (yy + zz)) * s[0], 2f * (xy + wz) * s[0], 2f * (xz - wy) * s[0], 0f,
            2f * (xy - wz) * s[1], (1f - 2f * (xx + zz)) * s[1], 2f * (yz + wx) * s[1], 0f,
            2f * (xz + wy) * s[2], 2f * (yz - wx) * s[2], (1f - 2f * (xx + yy)) * s[2], 0f,
            t[0], t[1], t[2], 1f
        )
    }

    private fun subtract(a: FloatArray, b: FloatArray) =
        floatArrayOf(a[0] - b[0], a[1] - b[1], a[2] - b[2])

    private fun dot(a: FloatArray, b: FloatArray) = a[0] * b[0] + a[1] * b[1] + a[2] * b[2]

    private fun cross(a: FloatArray, b: FloatArray) = floatArrayOf(
        a[1] * b[2] - a[2] * b[1],
        a[2] * b[0] - a[0] * b[2],
        a[0] * b[1] - a[1] * b[0]
    )

    private fun normalize(v: FloatArray): FloatArray {
        val length = sqrt(dot(v, v)).coerceAtLeast(1e-9f)
        return floatArrayOf(v[0] / length, v[1] / length, v[2] / length)
    }
}
