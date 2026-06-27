package com.example.utdpmipadang.ui.pendonor.components

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable

@Composable
fun AnimatedItem(
    visible: Boolean = true, // 🔥 kasih default
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically(initialOffsetY = { 40 })
    ) {
        content()
    }
}