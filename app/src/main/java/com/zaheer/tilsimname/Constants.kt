package com.zaheer.tilsimname

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val defaultFrequency = arrayOf(7,8,4)

val warmEditorialGradient = Brush.verticalGradient(
    colorStops = arrayOf(
        0.0f to Color(0xFFFFFDF9), // Top – clean ivory
        0.35f to Color(0xFFF6F0E5), // Upper middle
        0.7f to Color(0xFFEDE3D1),  // Lower middle
        1.0f to Color(0xFFE5D9C4)   // Bottom – soft warm beige
    )
)