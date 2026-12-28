package com.infusory.modelviewer.filament

import com.google.android.filament.Engine
import com.google.android.filament.EntityManager
import com.google.android.filament.gltfio.AssetLoader
import com.google.android.filament.gltfio.ResourceLoader
import com.google.android.filament.gltfio.UbershaderProvider

class FilamentHost {

    companion object {
        init {
            System.loadLibrary("filament-jni")
            System.loadLibrary("gltfio-jni")
        }
    }

    val engine: Engine = Engine.create()
    private val materials = UbershaderProvider(engine)
    val assetLoader = AssetLoader(engine, materials, EntityManager.get())
    val resourceLoader = ResourceLoader(engine)

    fun destroy() {
        resourceLoader.destroy()
        assetLoader.destroy()
        materials.destroy()
        engine.destroy()
    }
}
