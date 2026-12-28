package com.infusory.modelviewer.filament

import android.graphics.PointF
import android.view.Surface
import com.google.android.filament.Camera
import com.google.android.filament.Engine
import com.google.android.filament.EntityManager
import com.google.android.filament.LightManager
import com.google.android.filament.Renderer
import com.google.android.filament.Scene
import com.google.android.filament.SwapChain
import com.google.android.filament.View
import com.google.android.filament.Viewport
import com.google.android.filament.gltfio.FilamentAsset
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.max

/**
 * Owns every Filament object for one model: swap chain, view, scene, camera, lights and asset.
 * The asset root stays untransformed, so only the camera moves and label positions
 * match the glTF node positions exactly.
 */
class ModelRenderer(host: FilamentHost, glb: ByteArray) {

    private val engine: Engine = host.engine
    private val assetLoader = host.assetLoader
    private val renderer: Renderer = engine.createRenderer()
    private val scene: Scene = engine.createScene()
    private val view: View = engine.createView()
    private val cameraEntity: Int = EntityManager.get().create()
    private val camera: Camera = engine.createCamera(cameraEntity)
    private val lightEntities = mutableListOf<Int>()
    private val asset: FilamentAsset
    private val center: FloatArray
    private val baseDistance: Float
    private val near: Float
    private val far: Float
    private val orbit = OrbitCamera()

    private var swapChain: SwapChain? = null
    private var viewWidth = 1
    private var viewHeight = 1
    private var destroyed = false

    init {
        val buffer = ByteBuffer.allocateDirect(glb.size).order(ByteOrder.nativeOrder())
        buffer.put(glb)
        buffer.flip()
        asset = assetLoader.createAsset(buffer) ?: error("Filament could not parse the GLB")
        host.resourceLoader.loadResources(asset)
        asset.releaseSourceData()

        val box = asset.boundingBox
        center = box.center.copyOf()
        val extent = max(box.halfExtent[0], max(box.halfExtent[1], box.halfExtent[2]))
            .coerceAtLeast(1e-3f)
        baseDistance = extent * 2.8f
        near = baseDistance * 0.01f
        far = baseDistance * 20f

        view.camera = camera
        view.scene = scene
        // Cheapest rendering path: the biggest GPU savings on weak devices.
        view.antiAliasing = View.AntiAliasing.NONE
        view.isPostProcessingEnabled = false
        renderer.clearOptions = Renderer.ClearOptions().apply {
            clearColor = floatArrayOf(0.1f, 0.1f, 0.12f, 1f)
            clear = true
        }

        scene.addEntities(asset.entities)
        addDirectionalLight(-0.5f, -1f, -0.4f, intensity = 90_000f)
        addDirectionalLight(0.6f, -0.3f, 0.5f, intensity = 30_000f)
    }

    private fun addDirectionalLight(x: Float, y: Float, z: Float, intensity: Float) {
        val entity = EntityManager.get().create()
        LightManager.Builder(LightManager.Type.DIRECTIONAL)
            .color(1f, 1f, 1f)
            .intensity(intensity)
            .direction(x, y, z)
            .castShadows(false)
            .build(engine, entity)
        scene.addEntity(entity)
        lightEntities += entity
    }

    fun attachSurface(surface: Surface) {
        if (destroyed) return
        detachSurface()
        swapChain = engine.createSwapChain(surface)
    }

    fun detachSurface() {
        swapChain?.let { engine.destroySwapChain(it) }
        swapChain = null
    }

    fun resize(width: Int, height: Int) {
        if (destroyed || width <= 0 || height <= 0) return
        viewWidth = width
        viewHeight = height
        view.viewport = Viewport(0, 0, width, height)
    }

    /** Rotates the model. Deltas are in pixels. */
    fun rotate(dxPx: Float, dyPx: Float) = orbit.rotate(dxPx, dyPx)

    /** Zooms the model. A factor above 1 zooms in. */
    fun zoom(factor: Float) = orbit.zoomBy(factor)

    fun render() {
        if (destroyed) return
        val target = swapChain ?: return
        applyCamera()
        if (renderer.beginFrame(target, System.nanoTime())) {
            renderer.render(view)
            renderer.endFrame()
        }
    }

    /** Projects a point in model space to pixel coordinates on the surface, or null if it is behind the camera. */
    fun project(world: FloatArray): PointF? {
        val eye = orbit.eye(center, baseDistance)
        val viewMatrix = Math3D.lookAt(eye, center, UP)
        val projection = Math3D.perspective(FOV_DEG, aspect(), near, far)
        val clip = Math3D.transform(
            Math3D.multiply(projection, viewMatrix),
            floatArrayOf(world[0], world[1], world[2], 1f)
        )
        if (clip[3] <= 0f) return null
        val ndcX = clip[0] / clip[3]
        val ndcY = clip[1] / clip[3]
        return PointF(
            (ndcX * 0.5f + 0.5f) * viewWidth,
            (1f - (ndcY * 0.5f + 0.5f)) * viewHeight
        )
    }

    private fun aspect(): Float = viewWidth.toFloat() / viewHeight.toFloat()

    private fun applyCamera() {
        val eye = orbit.eye(center, baseDistance)
        camera.lookAt(
            eye[0].toDouble(), eye[1].toDouble(), eye[2].toDouble(),
            center[0].toDouble(), center[1].toDouble(), center[2].toDouble(),
            UP[0].toDouble(), UP[1].toDouble(), UP[2].toDouble()
        )
        camera.setProjection(
            FOV_DEG.toDouble(), aspect().toDouble(), near.toDouble(), far.toDouble(),
            Camera.Fov.VERTICAL
        )
    }

    fun destroy() {
        if (destroyed) return
        destroyed = true
        detachSurface()
        engine.destroyView(view)
        engine.destroyRenderer(renderer)
        engine.destroyScene(scene)
        engine.destroyCameraComponent(cameraEntity)
        engine.destroyEntity(cameraEntity)
        lightEntities.forEach { engine.destroyEntity(it) }
        lightEntities.clear()
        assetLoader.destroyAsset(asset)
    }

    private companion object {
        const val FOV_DEG = 45f
        val UP = floatArrayOf(0f, 1f, 0f)
    }
}
