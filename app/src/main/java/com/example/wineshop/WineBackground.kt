package com.example.wineshop

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun WineBackground(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(WineBg)) {
        Box(modifier = Modifier.fillMaxSize().background(WineTint))
        content()
    }
}