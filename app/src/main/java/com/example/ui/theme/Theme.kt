package com.example.ui.theme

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

enum class StudioThemePreset(val label: String, val subtitle: String) {
    BURGUNDY_GLASS("Burgundy Glass", "Signature v63 translucent wine dark"),
    VELVET_CRIMSON("Velvet Crimson", "Deep obsidian studio with ruby glow"),
    WARM_IVORY("Warm Ivory", "Editorial alabaster & wine ink")
}

@Immutable
data class StudioGlassTokens(
    val isDark: Boolean,
    val glassFill: Color,
    val glassFillElevated: Color,
    val glassBorder: Color,
    val glassHighlight: Color,
    val ambientGlowPrimary: Color,
    val ambientGlowSecondary: Color,
    val dockBackground: Color,
    val positive: Color,
    val warning: Color,
    val alert: Color,
    val champagne: Color,
    val violet: Color,
    val sky: Color
)

val LocalStudioGlass = staticCompositionLocalOf {
    StudioGlassTokens(
        isDark = true,
        glassFill = BurgundySurface.copy(alpha = 0.78f),
        glassFillElevated = BurgundySurfaceElevated.copy(alpha = 0.88f),
        glassBorder = RoseQuartz.copy(alpha = 0.16f),
        glassHighlight = Color.White.copy(alpha = 0.08f),
        ambientGlowPrimary = CrimsonBloom.copy(alpha = 0.28f),
        ambientGlowSecondary = RoseCoral.copy(alpha = 0.14f),
        dockBackground = BurgundyDockSurface.copy(alpha = 0.92f),
        positive = StudioEmerald,
        warning = StudioAmber,
        alert = StudioRuby,
        champagne = ChampagneGold,
        violet = StudioViolet,
        sky = StudioSky
    )
}

private val BurgundyGlassColorScheme = darkColorScheme(
    primary = RoseCoral,
    onPrimary = BurgundyVoid,
    primaryContainer = CrimsonBloom.copy(alpha = 0.24f),
    onPrimaryContainer = SoftBlush,
    secondary = ChampagneGold,
    onSecondary = BurgundyVoid,
    secondaryContainer = BurgundySurfaceHighest,
    onSecondaryContainer = ChampagneGold,
    tertiary = StudioViolet,
    onTertiary = BurgundyVoid,
    background = BurgundyCanvas,
    onBackground = SoftBlush,
    surface = BurgundySurface,
    onSurface = SoftBlush,
    surfaceVariant = BurgundySurfaceElevated,
    onSurfaceVariant = MutedMauve,
    surfaceContainerLowest = BurgundyVoid,
    surfaceContainerLow = BurgundyDockSurface,
    surfaceContainer = BurgundySurface,
    surfaceContainerHigh = BurgundySurfaceElevated,
    surfaceContainerHighest = BurgundySurfaceHighest,
    outline = SubtlePlumOutline,
    outlineVariant = RoseQuartz.copy(alpha = 0.14f),
    error = StudioRuby,
    onError = BurgundyVoid
)

private val VelvetCrimsonColorScheme = darkColorScheme(
    primary = CrimsonAccent,
    onPrimary = Color.White,
    primaryContainer = CrimsonAccent.copy(alpha = 0.22f),
    onPrimaryContainer = SoftBlush,
    secondary = ChampagneGold,
    onSecondary = CrimsonVoid,
    secondaryContainer = CrimsonElevated,
    onSecondaryContainer = ChampagneGold,
    tertiary = StudioSky,
    onTertiary = CrimsonVoid,
    background = CrimsonVoid,
    onBackground = SoftBlush,
    surface = CrimsonSurface,
    onSurface = SoftBlush,
    surfaceVariant = CrimsonElevated,
    onSurfaceVariant = MutedMauve,
    surfaceContainerLowest = CrimsonVoid,
    surfaceContainerLow = CrimsonSurface,
    surfaceContainer = CrimsonSurface,
    surfaceContainerHigh = CrimsonElevated,
    surfaceContainerHighest = BurgundySurfaceHighest,
    outline = SubtlePlumOutline,
    outlineVariant = CrimsonAccent.copy(alpha = 0.18f),
    error = StudioRuby,
    onError = CrimsonVoid
)

private val WarmIvoryColorScheme = lightColorScheme(
    primary = WinePrimary,
    onPrimary = Color.White,
    primaryContainer = WinePrimary.copy(alpha = 0.11f),
    onPrimaryContainer = WinePrimary,
    secondary = WineSecondary,
    onSecondary = Color.White,
    secondaryContainer = IvoryElevated,
    onSecondaryContainer = WineInk,
    tertiary = StudioViolet,
    onTertiary = Color.White,
    background = IvoryCanvas,
    onBackground = WineInk,
    surface = IvorySurface,
    onSurface = WineInk,
    surfaceVariant = IvoryElevated,
    onSurfaceVariant = WineMuted,
    surfaceContainerLowest = IvorySurface,
    surfaceContainerLow = IvoryCanvas,
    surfaceContainer = IvorySurface,
    surfaceContainerHigh = IvoryElevated,
    surfaceContainerHighest = IvoryBorder,
    outline = IvoryBorder,
    outlineVariant = WinePrimary.copy(alpha = 0.12f),
    error = CrimsonBloom,
    onError = Color.White
)

private val StudioShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun VelvetStudioTheme(
    preset: StudioThemePreset = StudioThemePreset.BURGUNDY_GLASS,
    content: @Composable () -> Unit
) {
    val colorScheme = when (preset) {
        StudioThemePreset.BURGUNDY_GLASS -> BurgundyGlassColorScheme
        StudioThemePreset.VELVET_CRIMSON -> VelvetCrimsonColorScheme
        StudioThemePreset.WARM_IVORY -> WarmIvoryColorScheme
    }

    val glassTokens = when (preset) {
        StudioThemePreset.BURGUNDY_GLASS -> StudioGlassTokens(
            isDark = true,
            glassFill = BurgundySurface.copy(alpha = 0.78f),
            glassFillElevated = BurgundySurfaceElevated.copy(alpha = 0.88f),
            glassBorder = RoseQuartz.copy(alpha = 0.16f),
            glassHighlight = Color.White.copy(alpha = 0.08f),
            ambientGlowPrimary = CrimsonBloom.copy(alpha = 0.28f),
            ambientGlowSecondary = RoseCoral.copy(alpha = 0.14f),
            dockBackground = BurgundyDockSurface.copy(alpha = 0.94f),
            positive = StudioEmerald,
            warning = StudioAmber,
            alert = StudioRuby,
            champagne = ChampagneGold,
            violet = StudioViolet,
            sky = StudioSky
        )

        StudioThemePreset.VELVET_CRIMSON -> StudioGlassTokens(
            isDark = true,
            glassFill = CrimsonSurface.copy(alpha = 0.82f),
            glassFillElevated = CrimsonElevated.copy(alpha = 0.92f),
            glassBorder = CrimsonAccent.copy(alpha = 0.22f),
            glassHighlight = Color.White.copy(alpha = 0.07f),
            ambientGlowPrimary = CrimsonAccent.copy(alpha = 0.30f),
            ambientGlowSecondary = ChampagneGold.copy(alpha = 0.10f),
            dockBackground = CrimsonVoid.copy(alpha = 0.95f),
            positive = StudioEmerald,
            warning = StudioAmber,
            alert = StudioRuby,
            champagne = ChampagneGold,
            violet = StudioViolet,
            sky = StudioSky
        )

        StudioThemePreset.WARM_IVORY -> StudioGlassTokens(
            isDark = false,
            glassFill = IvorySurface.copy(alpha = 0.92f),
            glassFillElevated = IvoryElevated.copy(alpha = 0.96f),
            glassBorder = WinePrimary.copy(alpha = 0.14f),
            glassHighlight = Color.White.copy(alpha = 0.70f),
            ambientGlowPrimary = WinePrimary.copy(alpha = 0.10f),
            ambientGlowSecondary = RoseCoral.copy(alpha = 0.12f),
            dockBackground = IvorySurface.copy(alpha = 0.96f),
            positive = Color(0xFF059669),
            warning = Color(0xFFD97706),
            alert = CrimsonBloom,
            champagne = Color(0xFFB45309),
            violet = Color(0xFF7C3AED),
            sky = Color(0xFF0284C7)
        )
    }

    CompositionLocalProvider(LocalStudioGlass provides glassTokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = StudioTypography,
            shapes = StudioShapes,
            content = content
        )
    }
}
