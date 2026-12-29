package br.com.planoconcursos.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Light = lightColorScheme(
    primary = Color(0xFF0B6B45), onPrimary = Color.White,
    primaryContainer = Color(0xFFC7F0DA), onPrimaryContainer = Color(0xFF052E1D),
    background = Color(0xFFF3FAF6), surface = Color(0xFFF3FAF6),
)
private val Dark = darkColorScheme(
    primary = Color(0xFF6FDBA8), onPrimary = Color(0xFF00391F),
    primaryContainer = Color(0xFF0B5134), onPrimaryContainer = Color(0xFFC7F0DA),
    background = Color(0xFF0C1912), surface = Color(0xFF0C1912),
)

object ChartColors {
    val total = Color(0xFF9E9E9E)
    val hits = Color(0xFF1E6FD9)
    val misses = Color(0xFFD93A3A)
}

@Composable
fun PlanoTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, content = content)
