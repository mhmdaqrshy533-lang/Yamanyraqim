package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val RaqimColorScheme = darkColorScheme(
    primary = AntiqueGold,
    onPrimary = MidnightDeep,
    primaryContainer = GoldContainer,
    onPrimaryContainer = SoftGold,
    secondary = EmeraldTeal,
    onSecondary = MidnightDeep,
    secondaryContainer = TealContainer,
    onSecondaryContainer = IvoryText,
    tertiary = SapphireBlue,
    onTertiary = MidnightDeep,
    tertiaryContainer = SapphireContainer,
    onTertiaryContainer = IvoryText,
    background = MidnightDeep,
    onBackground = IvoryText,
    surface = MidnightSurface,
    onSurface = IvoryText,
    surfaceVariant = MidnightElevated,
    onSurfaceVariant = SlateText,
    outline = GlassBorderSubtle,
    outlineVariant = GlassBorder,
    error = RoseAlert,
    onError = MidnightDeep,
    errorContainer = RoseContainer,
    onErrorContainer = IvoryText
)

val RaqimShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RaqimTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = RaqimColorScheme,
            typography = Typography,
            shapes = RaqimShapes,
            content = content
        )
    }
}
