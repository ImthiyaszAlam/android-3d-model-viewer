package com.infusory.modelviewer.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Size
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.infusory.modelviewer.filament.FilamentHost
import com.infusory.modelviewer.filament.ModelRenderer
import com.infusory.modelviewer.model.CardLayout
import com.infusory.modelviewer.model.ModelAsset
import com.infusory.modelviewer.model.ModelCardState
import com.infusory.modelviewer.model.ModelFiles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs

class ModelViewerViewModel(application: Application) : AndroidViewModel(application) {

    private val host = FilamentHost()
    private val cardList = mutableStateListOf<ModelCardState>()
    private var nextId = 0L

    val cards: List<ModelCardState> get() = cardList

    var errorMessage by mutableStateOf<String?>(null)
        private set


    fun addModel(asset: ModelAsset, canvasDp: Size) {
        viewModelScope.launch {
            try {
                val loaded = withContext(Dispatchers.IO) {
                    ModelFiles.read(getApplication(), asset)
                }
                val renderer = ModelRenderer(host, loaded.bytes)
                val slot = nextFreeSlot(canvasDp)
                cardList += ModelCardState(
                    id = nextId++,
                    title = asset.title,
                    renderer = renderer,
                    labels = loaded.labels,
                    initialX = slot.x,
                    initialY = slot.y,
                    initialSize = slot.size,
                )
            } catch (e: Exception) {
                errorMessage = "Could not load ${asset.title}: ${e.message}"
            }
        }
    }

    /** The first grid slot that no existing card occupies, so closed slots get reused. */
    private fun nextFreeSlot(canvasDp: Size): CardLayout.Slot {
        var index = 0
        while (true) {
            val slot = CardLayout.slot(index, canvasDp)
            val taken = cardList.any { card ->
                abs(card.x - slot.x) < 1f && abs(card.y - slot.y) < 1f
            }
            if (!taken) return slot
            index++
        }
    }


    fun removeCard(card: ModelCardState) {
        cardList.remove(card)
        card.destroy()
    }

    fun clearError() {
        errorMessage = null
    }

    override fun onCleared() {
        cardList.forEach { it.destroy() }
        cardList.clear()
        host.destroy()
    }

    private companion object {
        const val START_X_DP = 16f
        const val START_Y_DP = 96f
        const val CASCADE_STEP_DP = 28f
        const val CASCADE_SLOTS = 6
    }
}
