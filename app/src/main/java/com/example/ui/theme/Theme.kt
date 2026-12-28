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
import androidx.compose.ui.unit.dp

@Immutable
data class TransGuardStatusColors(
    val normal: Color,
    val normalContainer: Color,
    val elevated: Color,
    val elevatedContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val critical: Color,
    val criticalContainer: Color,
    val hairline: Color,
    val isDark: Boolean,
)

val LocalStatusColors = staticCompositionLocalOf {
    TransGuardStatusColors(
        normal = GridEmerald,
        normalContainer = GridEmeraldContainer,
        elevated = GridCyanInfo,
        elevatedContainer = GridCyanInfoContainer,
        warning = ThermalAmber,
        warningContainer = ThermalAmberContainer,
        critical = ArcCrimson,
        criticalContainer = ArcCrimsonContainer,
        hairline = SlateOutline,
        isDark = true,
    )
}

private val DarkColorScheme = darkColorScheme(
    primary = AmberPrimary,
    onPrimary = AmberOnPrimary,
    primaryContainer = AmberPrimaryContainer,
    onPrimaryContainer = AmberOnContainer,
    secondary = CyanSecondary,
    onSecondary = CyanOnSecondary,
    secondaryContainer = CyanSecondaryContainer,
    onSecondaryContainer = CyanOnContainer,
    tertiary = GridEmerald,
    onTertiary = Color(0xFF002116),
    tertiaryContainer = GridEmeraldContainer,
    onTertiaryContainer = Color(0xFF9AF5CE),
    background = ObsidianBackground,
    onBackground = InkPrimaryDark,
    surface = SlateSurface,
    onSurface = InkPrimaryDark,
    surfaceVariant = SlateSurfaceHigh,
    onSurfaceVariant = InkSecondaryDark,
    surfaceContainerLowest = ObsidianBackground,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = SlateSurfaceHigh,
    surfaceContainerHigh = SlateSurfaceHighest,
    surfaceContainerHighest = Color(0xFF2B3748),
    outline = SlateOutline,
    outlineVariant = SlateOutlineSubtle,
    error = ArcCrimson,
    onError = Color(0xFFFFFFFF),
    errorContainer = ArcCrimsonContainer,
    onErrorContainer = Color(0xFFFFB4B4),
)

private val LightColorScheme = lightColorScheme(
    primary = AmberPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = AmberContainerLight,
    onPrimaryContainer = Color(0xFF451A03),
    secondary = CyanSecondaryLight,
    onSecondary = Color.White,
    secondaryContainer = CyanContainerLight,
    onSecondaryContainer = Color(0xFF0C4A6E),
    tertiary = GridEmeraldLight,
    onTertiary = Color.White,
    tertiaryContainer = GridEmeraldContainerLight,
    onTertiaryContainer = Color(0xFF064E3B),
    background = SteelBackground,
    onBackground = InkPrimaryLight,
    surface = PureSurface,
    onSurface = InkPrimaryLight,
    surfaceVariant = MistSurfaceHigh,
    onSurfaceVariant = InkSecondaryLight,
    surfaceContainerLowest = PureSurface,
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = MistSurfaceHigh,
    surfaceContainerHigh = MistSurfaceHighest,
    surfaceContainerHighest = Color(0xFFCBD5E1),
    outline = SteelOutline,
    outlineVariant = Color(0xFFE2E8F0),
    error = ArcCrimsonLight,
    onError = Color.White,
    errorContainer = ArcCrimsonContainerLight,
    onErrorContainer = Color(0xFF7F1D1D),
)

private val TransGuardShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

enum class ThemeMode { DARK, LIGHT, SYSTEM }

@Composable
fun TransGuardTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    useTeluguFont: Boolean = false,
    content: @Composable () -> Unit,
) {
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (useDark) DarkColorScheme else LightColorScheme
    val statusColors = if (useDark) {
        TransGuardStatusColors(
            normal = GridEmerald,
            normalContainer = GridEmeraldContainer,
            elevated = GridCyanInfo,
            elevatedContainer = GridCyanInfoContainer,
            warning = ThermalAmber,
            warningContainer = ThermalAmberContainer,
            critical = ArcCrimson,
            criticalContainer = ArcCrimsonContainer,
            hairline = SlateOutline,
            isDark = true,
        )
    } else {
        TransGuardStatusColors(
            normal = GridEmeraldLight,
            normalContainer = GridEmeraldContainerLight,
            elevated = CyanSecondaryLight,
            elevatedContainer = CyanContainerLight,
            warning = ThermalAmberLight,
            warningContainer = ThermalAmberContainerLight,
            critical = ArcCrimsonLight,
            criticalContainer = ArcCrimsonContainerLight,
            hairline = SteelOutline,
            isDark = false,
        )
    }

    val typography = if (useTeluguFont) TeluguTypography else TransGuardTypography

    CompositionLocalProvider(LocalStatusColors provides statusColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = TransGuardShapes,
            content = content,
        )
    }
}

object TransGuardTokens {
    val status: TransGuardStatusColors
        @Composable get() = LocalStatusColors.current
}
