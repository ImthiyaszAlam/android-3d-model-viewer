package com.infusory.modelviewer.model

import com.infusory.modelviewer.filament.Math3D
import org.json.JSONArray
import org.json.JSONObject
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** A label's text and its node's position in model space. */
class LabelPoint(val text: String, val world: FloatArray)

/**
 * Reads the JSON chunk of a .glb and returns every node with extras.prop.
 * World positions are accumulated down the node hierarchy, which matches where
 * Filament places each part.
 */
object GlbLabelParser {
    private const val GLB_MAGIC = 0x46546C67   // "glTF"
    private const val CHUNK_JSON = 0x4E4F534A  // "JSON"

    fun parse(glb: ByteArray): List<LabelPoint> {
        val header = ByteBuffer.wrap(glb).order(ByteOrder.LITTLE_ENDIAN)
        require(header.getInt(0) == GLB_MAGIC) { "Not a GLB file" }
        require(header.getInt(16) == CHUNK_JSON) { "First GLB chunk is not JSON" }
        val jsonLength = header.getInt(12)
        val json = JSONObject(String(glb, 20, jsonLength, Charsets.UTF_8))

        val nodes = json.optJSONArray("nodes") ?: return emptyList()
        val parentOf = parentIndices(nodes)
        val worlds = arrayOfNulls<FloatArray>(nodes.length())

        fun worldOf(index: Int): FloatArray {
            worlds[index]?.let { return it }
            val local = localMatrix(nodes.getJSONObject(index))
            val parent = parentOf[index]
            val world = if (parent >= 0) Math3D.multiply(worldOf(parent), local) else local
            worlds[index] = world
            return world
        }

        return (0 until nodes.length()).mapNotNull { index ->
            val prop = nodes.getJSONObject(index)
                .optJSONObject("extras")
                ?.optString("prop", "")
                .orEmpty()
            if (prop.isBlank()) return@mapNotNull null
            val m = worldOf(index)
            LabelPoint(prop, floatArrayOf(m[12], m[13], m[14]))
        }
    }

    private fun parentIndices(nodes: JSONArray): IntArray {
        val parents = IntArray(nodes.length()) { -1 }
        for (i in 0 until nodes.length()) {
            val children = nodes.getJSONObject(i).optJSONArray("children") ?: continue
            for (k in 0 until children.length()) parents[children.getInt(k)] = i
        }
        return parents
    }

    private fun localMatrix(node: JSONObject): FloatArray {
        node.optJSONArray("matrix")?.let { matrix ->
            return FloatArray(16) { matrix.getDouble(it).toFloat() }
        }
        return Math3D.fromTRS(
            node.optJSONArray("translation").toFloats(floatArrayOf(0f, 0f, 0f)),
            node.optJSONArray("rotation").toFloats(floatArrayOf(0f, 0f, 0f, 1f)),
            node.optJSONArray("scale").toFloats(floatArrayOf(1f, 1f, 1f))
        )
    }

    private fun JSONArray?.toFloats(default: FloatArray): FloatArray =
        if (this == null) default else FloatArray(length()) { getDouble(it).toFloat() }
}
