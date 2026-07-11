package com.example.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

private val CosmicColorScheme = darkColorScheme(
    primary = CosmicViolet,
    onPrimary = Color.White,
    secondary = ElectricCyan,
    onSecondary = Color.Black,
    tertiary = CyberPink,
    onTertiary = Color.White,
    background = MidnightBlue,
    onBackground = StarWhite,
    surface = DeepSpaceBlue,
    onSurface = StarWhite,
    surfaceVariant = NebulaPurple,
    onSurfaceVariant = StarSilver,
    error = Color(0xFFFF5252),
    onError = Color.Black
)

@Composable
fun FrostedCosmicBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightBlue)
    ) {
        // Draw the glowing ambient blobs and space stars
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // 1. Purple blur blob (top left)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NebulaPurpleGlow, Color.Transparent),
                    center = Offset(width * -0.1f, height * -0.1f),
                    radius = width * 0.7f
                ),
                center = Offset(width * -0.1f, height * -0.1f),
                radius = width * 0.7f
            )

            // 2. Indigo blur blob (bottom right)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(DeepIndigoGlow, Color.Transparent),
                    center = Offset(width * 1.1f, height * 1.1f),
                    radius = width * 0.7f
                ),
                center = Offset(width * 1.1f, height * 1.1f),
                radius = width * 0.7f
            )

            // 3. Stars (exact placement as in HTML or well distributed)
            // Star 1: top right
            drawCircle(
                color = Color.White,
                radius = 4f,
                center = Offset(width * 0.9f, height * 0.2f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.3f),
                radius = 12f,
                center = Offset(width * 0.9f, height * 0.2f)
            )

            // Star 2: left center
            drawCircle(
                color = Color.White.copy(alpha = 0.6f),
                radius = 2.5f,
                center = Offset(width * 0.15f, height * 0.45f)
            )

            // Star 3: bottom center-left
            drawCircle(
                color = Color.White,
                radius = 4f,
                center = Offset(width * 0.4f, height * 0.7f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.25f),
                radius = 15f,
                center = Offset(width * 0.4f, height * 0.7f)
            )
        }

        // Render children on top of background canvas
        content()
    }
}

// We force the astronomy cosmic theme (isSystemInDarkTheme is bypassed or defaults to dark)
// to preserve the strict space aesthetic requested by the user.
@Composable
fun CosmicGambitTheme(
    darkTheme: Boolean = true, // Force dark space theme by default
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CosmicColorScheme,
        typography = Typography,
        content = content
    )
}

