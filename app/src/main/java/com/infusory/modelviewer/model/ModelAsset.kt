package com.infusory.modelviewer.model

import android.content.Context

enum class ModelAsset(val fileName: String, val title: String) {
    SOLAR_SYSTEM("solarsystem.glb", "Solar system"),
    BULB("Bulb.glb", "Bulb"),
    FIAGENA("Fiagena.glb", "Fiagena"),
    LUNGS("Lungs.glb", "Lungs"),
    MICROSCOPE("Microscope.glb", "Microscope")
}

class LoadedModel(val bytes: ByteArray, val labels: List<LabelPoint>)

object ModelFiles {
    fun read(context: Context, asset: ModelAsset): LoadedModel {
        val bytes = context.assets.open("models/${asset.fileName}").use { it.readBytes() }
        return LoadedModel(bytes, GlbLabelParser.parse(bytes))
    }
}
