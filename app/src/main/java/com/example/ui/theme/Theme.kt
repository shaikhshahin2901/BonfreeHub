package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BonfreeLightColorScheme = lightColorScheme(
    primary = Burgundy,
    onPrimary = CrispWhite,
    primaryContainer = BurgundySoft,
    onPrimaryContainer = BurgundyDark,
    secondary = TealAccent,
    onSecondary = CrispWhite,
    secondaryContainer = TealSoft,
    onSecondaryContainer = NavyBlue,
    tertiary = OrangeAccent,
    onTertiary = CrispWhite,
    tertiaryContainer = OrangeSoft,
    onTertiaryContainer = InkPrimary,
    background = WarmBeige,
    onBackground = InkPrimary,
    surface = SoftCream,
    onSurface = InkPrimary,
    surfaceVariant = WarmBeigeMid,
    onSurfaceVariant = InkSecondary,
    outline = WarmBeigeBorder,
    outlineVariant = WarmBeigeMid,
    error = ErrorCrimson,
    onError = CrispWhite,
    errorContainer = ErrorContainerLight,
    onErrorContainer = InkPrimary
)

val BonfreeShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BonfreeHubTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BonfreeLightColorScheme,
        typography = BonfreeTypography,
        shapes = BonfreeShapes,
        content = content
    )
}
