package com.breno2840.mgbaplay

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.TextView

/**
 * Temporary bootstrap screen for the native Android target.
 * This is intentionally not the final UI: Compose/Material 3 and SurfaceView
 * will be introduced after the NDK core build is proven.
 */
class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val status = runCatching { NativeBridge.backendStatus() }
            .getOrElse { "Falha ao carregar o backend nativo: ${it.message}" }

        val message = TextView(this).apply {
            text = "mGBA-Play\n\nBase Android nativa iniciada.\n\n$status"
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
            isFocusable = true
        }
        setContentView(
            message,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
    }
}
