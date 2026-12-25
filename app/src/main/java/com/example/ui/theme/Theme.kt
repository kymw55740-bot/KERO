package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Immutable
data class HamsaSemanticColors(
    val matchText: Color,
    val matchBg: Color,
    val warnText: Color,
    val warnBg: Color,
    val missText: Color,
    val missBg: Color,
    val isDark: Boolean,
)

val LocalHamsaSemanticColors = staticCompositionLocalOf {
    HamsaSemanticColors(
        matchText = MatchGreenLight,
        matchBg = MatchGreenBgLight,
        warnText = WarnAmberLight,
        warnBg = WarnAmberBgLight,
        missText = MissRoseLight,
        missBg = MissRoseBgLight,
        isDark = false,
    )
}

private val DarkColorScheme = darkColorScheme(
    primary = TealPrimaryDark,
    onPrimary = TealOnPrimaryDark,
    primaryContainer = TealContainerDark,
    onPrimaryContainer = TealOnContainerDark,
    secondary = SlateSecondaryDark,
    onSecondary = SlateOnSecondaryDark,
    secondaryContainer = SlateContainerDark,
    onSecondaryContainer = SlateOnContainerDark,
    tertiary = AmberTertiaryDark,
    onTertiary = AmberOnTertiaryDark,
    tertiaryContainer = AmberContainerDark,
    onTertiaryContainer = AmberOnContainerDark,
    background = NightBackgroundDark,
    onBackground = NightOnSurfaceDark,
    surface = NightSurfaceDark,
    onSurface = NightOnSurfaceDark,
    surfaceVariant = NightSurfaceHighDark,
    onSurfaceVariant = NightOnSurfaceVariantDark,
    surfaceContainerLowest = NightBackgroundDark,
    surfaceContainerLow = NightSurfaceLowDark,
    surfaceContainer = NightSurfaceDark,
    surfaceContainerHigh = NightSurfaceHighDark,
    surfaceContainerHighest = NightSurfaceHighestDark,
    outline = NightOutlineDark,
    outlineVariant = NightOutlineVariantDark,
    error = MissRoseDark,
    errorContainer = MissRoseBgDark,
)

private val LightColorScheme = lightColorScheme(
    primary = TealPrimaryLight,
    onPrimary = TealOnPrimaryLight,
    primaryContainer = TealContainerLight,
    onPrimaryContainer = TealOnContainerLight,
    secondary = SlateSecondaryLight,
    onSecondary = SlateOnSecondaryLight,
    secondaryContainer = SlateContainerLight,
    onSecondaryContainer = SlateOnContainerLight,
    tertiary = AmberTertiaryLight,
    onTertiary = AmberOnTertiaryLight,
    tertiaryContainer = AmberContainerLight,
    onTertiaryContainer = AmberOnContainerLight,
    background = PaperBackgroundLight,
    onBackground = PaperOnSurfaceLight,
    surface = PaperSurfaceLight,
    onSurface = PaperOnSurfaceLight,
    surfaceVariant = PaperSurfaceHighLight,
    onSurfaceVariant = PaperOnSurfaceVariantLight,
    surfaceContainerLowest = PaperSurfaceLight,
    surfaceContainerLow = PaperSurfaceLowLight,
    surfaceContainer = PaperSurfaceLight,
    surfaceContainerHigh = PaperSurfaceHighLight,
    surfaceContainerHighest = PaperSurfaceHighestLight,
    outline = PaperOutlineLight,
    outlineVariant = PaperOutlineVariantLight,
    error = MissRoseLight,
    errorContainer = MissRoseBgLight,
)

private val HamsaShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun HamsaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) {
        HamsaSemanticColors(
            matchText = MatchGreenDark,
            matchBg = MatchGreenBgDark,
            warnText = WarnAmberDark,
            warnBg = WarnAmberBgDark,
            missText = MissRoseDark,
            missBg = MissRoseBgDark,
            isDark = true,
        )
    } else {
        HamsaSemanticColors(
            matchText = MatchGreenLight,
            matchBg = MatchGreenBgLight,
            warnText = WarnAmberLight,
            warnBg = WarnAmberBgLight,
            missText = MissRoseLight,
            missBg = MissRoseBgLight,
            isDark = false,
        )
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalHamsaSemanticColors provides semanticColors,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = HamsaTypography,
            shapes = HamsaShapes,
            content = content,
        )
    }
}
