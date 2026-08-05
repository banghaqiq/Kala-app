package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Standard iOS Colors
val iOSLightBackground = Color(0xFFF2F2F7)
val iOSLightSurface = Color(0xFFFFFFFF)
val iOSLightTextPrimary = Color(0xFF1C1C1E)
val iOSLightTextSecondary = Color(0xFF4E4E52)
val iOSLightSeparator = Color(0xFFD1D1D6)

// Dark Slate / Pure Black Colors
val iOSDarkBackground = Color(0xFF000000)
val iOSDarkSurface = Color(0xFF1C1C1E)
val iOSDarkTextPrimary = Color(0xFFFFFFFF)
val iOSDarkTextSecondary = Color(0xFFAEAEB2)
val iOSDarkSeparator = Color(0xFF38383A)

// Status / Accent Colors
val OverdueRed = Color(0xFFFF453A)
val CompletedGreen = Color(0xFF34C759)
val OverdueRedContainer = Color(0xFFFFD6D4)
val OverdueRedText = Color(0xFFFF3B30)

// Predefined Theme Accents
val AccentTeal = Color(0xFF006A65)
val AccentBlue = Color(0xFF0058BC)
val AccentPurple = Color(0xFF8A2BB9)
val AccentOrange = Color(0xFFFF8C00)
val AccentViolet = Color(0xFF7201A2)

fun String.toColor(defaultColor: Color = AccentBlue): Color {
    return try {
        Color(android.graphics.Color.parseColor(this))
    } catch (e: Exception) {
        defaultColor
    }
}
