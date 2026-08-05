package com.example

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.toColor
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun test_color_parsing_success() {
        // Test parsing of a valid hex color string
        val hex = "#3b82f6"
        val expectedColor = Color(0xFF3B82F6)
        val parsedColor = hex.toColor()
        assertEquals(expectedColor, parsedColor)
    }

    @Test
    fun test_color_parsing_fallback() {
        // Test fallback on invalid hex color string
        val invalidHex = "invalid_color_code"
        val fallbackColor = Color(0xFF0058BC)
        val parsedColor = invalidHex.toColor(fallbackColor)
        assertEquals(fallbackColor, parsedColor)
    }
}
