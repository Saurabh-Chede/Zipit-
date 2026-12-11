package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ZipitLightColorScheme = lightColorScheme(
    primary = ZipitOrange,
    onPrimary = Color.White,
    primaryContainer = ZipitOrangeTint,
    onPrimaryContainer = ZipitOrangeOnTint,
    secondary = ZipitCarbon,
    onSecondary = Color.White,
    secondaryContainer = ZipitSurfaceSubtle,
    onSecondaryContainer = ZipitTextPrimary,
    tertiary = ZipitObsidian,
    onTertiary = Color.White,
    background = ZipitBackground,
    onBackground = ZipitTextPrimary,
    surface = ZipitSurface,
    onSurface = ZipitTextPrimary,
    surfaceVariant = ZipitSurfaceSubtle,
    onSurfaceVariant = ZipitTextSecondary,
    surfaceContainerLowest = ZipitSurface,
    surfaceContainerLow = Color(0xFFFAFAFB),
    surfaceContainer = ZipitSurfaceSubtle,
    surfaceContainerHigh = ZipitSurfaceMuted,
    outline = ZipitBorder,
    outlineVariant = ZipitBorderStrong,
    error = StatusIssue,
    onError = Color.White,
    errorContainer = StatusIssueBg,
    onErrorContainer = StatusIssue,
)

val ZipitShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun ZipitDeliveryTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = ZipitLightColorScheme,
        typography = Typography,
        shapes = ZipitShapes,
        content = content,
    )
}
