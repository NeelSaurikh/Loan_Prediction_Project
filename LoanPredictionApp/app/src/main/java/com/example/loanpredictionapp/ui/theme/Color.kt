package com.example.loanpredictionapp.ui.theme

import androidx.compose.ui.graphics.Color

/** Material 3 has no "success" role, so the approved palette is defined here. */
data class ApprovedColors(
    val container: Color,
    val onContainer: Color,
    val accent: Color,
)

val ApprovedLight = ApprovedColors(
    container = Color(0xFFD7F0DC),
    onContainer = Color(0xFF0B3D1A),
    accent = Color(0xFF1B7F3B),
)

val ApprovedDark = ApprovedColors(
    container = Color(0xFF12391E),
    onContainer = Color(0xFFBFEBC9),
    accent = Color(0xFF7BD18F),
)
