package com.example.ui.theme

import android.app.Activity
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Composable
fun MyApplicationTheme(
    themeMode: String = "System",
    accentColorHex: String = "#0058bc",
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        "Dark" -> true
        "Light" -> false
        else -> isSystemInDarkTheme()
    }

    val primaryAccentColor = accentColorHex.toColor()

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = primaryAccentColor,
            onPrimary = Color.White,
            primaryContainer = primaryAccentColor.copy(alpha = 0.2f),
            onPrimaryContainer = primaryAccentColor,
            secondary = primaryAccentColor.copy(alpha = 0.7f),
            onSecondary = Color.White,
            background = iOSDarkBackground,
            onBackground = iOSDarkTextPrimary,
            surface = iOSDarkSurface,
            onSurface = iOSDarkTextPrimary,
            surfaceVariant = iOSDarkSurface,
            onSurfaceVariant = iOSDarkTextSecondary,
            outline = iOSDarkSeparator,
            outlineVariant = iOSDarkSeparator.copy(alpha = 0.5f),
            error = OverdueRed,
            onError = Color.White,
            errorContainer = OverdueRedContainer.copy(alpha = 0.2f),
            onErrorContainer = OverdueRed
        )
    } else {
        lightColorScheme(
            primary = primaryAccentColor,
            onPrimary = Color.White,
            primaryContainer = primaryAccentColor.copy(alpha = 0.15f),
            onPrimaryContainer = primaryAccentColor,
            secondary = primaryAccentColor.copy(alpha = 0.7f),
            onSecondary = Color.White,
            background = iOSLightBackground,
            onBackground = iOSLightTextPrimary,
            surface = iOSLightSurface,
            onSurface = iOSLightTextPrimary,
            surfaceVariant = iOSLightSurface,
            onSurfaceVariant = iOSLightTextSecondary,
            outline = iOSLightSeparator,
            outlineVariant = iOSLightSeparator.copy(alpha = 0.5f),
            error = OverdueRed,
            onError = Color.White,
            errorContainer = OverdueRedContainer,
            onErrorContainer = OverdueRedText
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = Color.Transparent.toArgb()
                window.navigationBarColor = Color.Transparent.toArgb()
                
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !darkTheme
                insetsController.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Main app content
            Box(modifier = Modifier.fillMaxSize()) {
                content()
            }
            
            // Premium custom animated status bar glow
            AnimatedStatusBarGlow(accentColor = primaryAccentColor)
        }
    }
}

@Composable
fun AnimatedStatusBarGlow(accentColor: Color) {
    val infiniteTransition = rememberInfiniteTransition(label = "glow")

    // Breathing neon pulse effect
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    // Flowing gradient movement effect
    val gradientOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1500f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "glow_offset"
    )

    val statusBarBgColor = MaterialTheme.colorScheme.background

    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Soft translucent scrim behind status bar icons to ensure 100% legibility
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            statusBarBgColor.copy(alpha = 0.85f),
                            statusBarBgColor.copy(alpha = 0.0f)
                        )
                    )
                )
        )

        // Pulsing, shifting horizontal neon accent line right below the status bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(1.5.dp)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = alpha * 0.2f),
                            accentColor.copy(alpha = alpha * 0.7f),
                            accentColor,
                            accentColor.copy(alpha = alpha * 0.7f),
                            accentColor.copy(alpha = alpha * 0.2f)
                        ),
                        startX = gradientOffset,
                        endX = gradientOffset + 600f
                    )
                )
        )
    }
}
