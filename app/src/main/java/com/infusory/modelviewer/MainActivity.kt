package com.infusory.modelviewer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import com.infusory.modelviewer.ui.ModelViewerScreen
import com.infusory.modelviewer.ui.theme.ModelViewerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ModelViewerTheme {
                ModelViewerScreen()
            }
        }
    }
}
