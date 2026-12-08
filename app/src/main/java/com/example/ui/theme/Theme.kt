package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = RoyalCobalt,
    onPrimary = Color.White,
    primaryContainer = CobaltContainerLight,
    onPrimaryContainer = DeepCobalt,
    secondary = EmeraldMastery,
    onSecondary = Color.White,
    secondaryContainer = EmeraldSoftLight,
    onSecondaryContainer = EmeraldSoftDark,
    tertiary = AmberGold,
    onTertiary = Color.White,
    tertiaryContainer = AmberContainerLight,
    onTertiaryContainer = AmberContainerDark,
    error = CoralHard,
    onError = Color.White,
    errorContainer = CoralSoftLight,
    onErrorContainer = CoralSoftDark,
    background = PorcelainLight,
    onBackground = TextPrimaryLight,
    surface = CardWhite,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceVarLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = OutlineLight
)

private val DarkColors = darkColorScheme(
    primary = BrightSkyBlue,
    onPrimary = DeepCobalt,
    primaryContainer = CobaltContainerDark,
    onPrimaryContainer = CobaltContainerLight,
    secondary = EmeraldMint,
    onSecondary = EmeraldSoftDark,
    secondaryContainer = EmeraldSoftDark,
    onSecondaryContainer = EmeraldSoftLight,
    tertiary = AmberGoldBright,
    onTertiary = AmberContainerDark,
    tertiaryContainer = AmberContainerDark,
    onTertiaryContainer = AmberContainerLight,
    error = Color(0xFFF87171),
    onError = CoralSoftDark,
    errorContainer = CoralSoftDark,
    onErrorContainer = CoralSoftLight,
    background = MidnightDark,
    onBackground = TextPrimaryDark,
    surface = CardSlateDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceVarDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = OutlineDark
)

val MathsShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MathsMasterTheme(
    darkThemeOverride: String = "SYSTEM",
    useHindiTypography: Boolean = false,
    content: @Composable () -> Unit
) {
    val isDark = when (darkThemeOverride) {
        "DARK" -> true
        "LIGHT" -> false
        else -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (isDark) DarkColors else LightColors,
        typography = buildTypography(useHindiPrimary = useHindiTypography),
        shapes = MathsShapes,
        content = content
    )
}
