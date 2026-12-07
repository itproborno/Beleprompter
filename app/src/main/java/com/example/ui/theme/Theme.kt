package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AppTheme

@Immutable
data class StudioExtraColors(
    val recordRed: Color = RecordRed,
    val textMuted: Color = AmberTextMuted
)

val LocalStudioColors = staticCompositionLocalOf { StudioExtraColors() }

private val AmberColorScheme = darkColorScheme(
    primary = AmberAccent,
    onPrimary = StudioBackground,
    primaryContainer = AmberDeep,
    onPrimaryContainer = TextPrimary,
    secondary = AmberBright,
    onSecondary = StudioBackground,
    tertiary = RecordRed,
    onTertiary = TextPrimary,
    background = StudioBackground,
    onBackground = TextPrimary,
    surface = AmberSurface,
    onSurface = TextPrimary,
    surfaceVariant = AmberSurfaceElevated,
    onSurfaceVariant = AmberTextSecondary,
    outline = AmberBorder,
    error = RecordRed,
    onError = TextPrimary
)

private val TealColorScheme = darkColorScheme(
    primary = TealAccent,
    onPrimary = StudioBackground,
    primaryContainer = TealDeep,
    onPrimaryContainer = TextPrimary,
    secondary = TealBright,
    onSecondary = StudioBackground,
    tertiary = RecordRed,
    onTertiary = TextPrimary,
    background = StudioBackground,
    onBackground = TextPrimary,
    surface = TealSurface,
    onSurface = TextPrimary,
    surfaceVariant = TealSurfaceElevated,
    onSurfaceVariant = TealTextSecondary,
    outline = TealBorder,
    error = RecordRed,
    onError = TextPrimary
)

private val CobaltColorScheme = darkColorScheme(
    primary = CobaltAccent,
    onPrimary = StudioBackground,
    primaryContainer = CobaltDeep,
    onPrimaryContainer = TextPrimary,
    secondary = CobaltBright,
    onSecondary = StudioBackground,
    tertiary = RecordRed,
    onTertiary = TextPrimary,
    background = StudioBackground,
    onBackground = TextPrimary,
    surface = CobaltSurface,
    onSurface = TextPrimary,
    surfaceVariant = CobaltSurfaceElevated,
    onSurfaceVariant = CobaltTextSecondary,
    outline = CobaltBorder,
    error = RecordRed,
    onError = TextPrimary
)

private val BeleprompterShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BeleprompterTheme(
    appTheme: AppTheme = AppTheme.AMBER,
    content: @Composable () -> Unit
) {
    val colorScheme = when (appTheme) {
        AppTheme.AMBER -> AmberColorScheme
        AppTheme.TEAL -> TealColorScheme
        AppTheme.COBALT -> CobaltColorScheme
    }
    val extraColors = when (appTheme) {
        AppTheme.AMBER -> StudioExtraColors(recordRed = RecordRed, textMuted = AmberTextMuted)
        AppTheme.TEAL -> StudioExtraColors(recordRed = RecordRed, textMuted = TealTextMuted)
        AppTheme.COBALT -> StudioExtraColors(recordRed = RecordRed, textMuted = CobaltTextMuted)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = BeleprompterTypography,
        shapes = BeleprompterShapes
    ) {
        CompositionLocalProvider(
            LocalStudioColors provides extraColors,
            LocalTextStyle provides TextStyle(
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            ),
            content = content
        )
    }
}
