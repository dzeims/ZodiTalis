package com.guntisapp.zoditalis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.flowWithLifecycle
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.window.layout.WindowInfoTracker
import kotlinx.coroutines.flow.map

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        val layouts = WindowInfoTracker.getOrCreate(this).windowLayoutInfo(this)
            .map { it.displayFeatures }
        setContent {
            val lifecycle = LocalLifecycleOwner.current.lifecycle
            val features by remember(lifecycle) { layouts.flowWithLifecycle(lifecycle) }
                .collectAsState(emptyList())
            ZodiTalis(features)
        }
    }
}
