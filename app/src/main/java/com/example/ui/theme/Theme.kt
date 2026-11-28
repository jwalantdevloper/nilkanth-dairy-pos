package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class ExtendedColors(
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val onInfoContainer: Color,
    val navyHeader: Color,
    val onNavyHeader: Color,
    val cardBorder: Color
)

val LocalExtendedColors = staticCompositionLocalOf {
    ExtendedColors(
        success = EmeraldSecondary,
        successContainer = EmeraldContainerLight,
        onSuccessContainer = EmeraldOnContainerLight,
        warning = AmberWarning,
        warningContainer = AmberWarningContainerLight,
        onWarningContainer = Color(0xFF78350F),
        info = SkyInfo,
        infoContainer = SkyInfoContainerLight,
        onInfoContainer = Color(0xFF0C4A6E),
        navyHeader = NavyPrimary,
        onNavyHeader = Color.White,
        cardBorder = LightOutline
    )
}

private val LightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = NavyPrimary,
    secondary = EmeraldSecondary,
    onSecondary = Color.White,
    secondaryContainer = EmeraldContainerLight,
    onSecondaryContainer = EmeraldOnContainerLight,
    tertiary = SkyInfo,
    onTertiary = Color.White,
    tertiaryContainer = SkyInfoContainerLight,
    onTertiaryContainer = Color(0xFF0C4A6E),
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = Color(0xFFF1F5F9),
    surfaceContainerHigh = Color(0xFFE2E8F0),
    outline = LightOutline,
    outlineVariant = Color(0xFFCBD5E1),
    error = CrimsonError,
    onError = Color.White,
    errorContainer = CrimsonErrorContainerLight,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val DarkColorScheme = darkColorScheme(
    primary = NavyDarkAccent,
    onPrimary = Color(0xFF081426),
    primaryContainer = NavyPrimaryContainer,
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = EmeraldDarkAccent,
    onSecondary = Color(0xFF052E16),
    secondaryContainer = EmeraldContainerDark,
    onSecondaryContainer = Color(0xFFBBF7D0),
    tertiary = Color(0xFF38BDF8),
    onTertiary = Color(0xFF082F49),
    tertiaryContainer = SkyInfoContainerDark,
    onTertiaryContainer = Color(0xFFE0F2FE),
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = Color(0xFF182238),
    surfaceContainerHigh = DarkSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = Color(0xFF334155),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = CrimsonErrorContainerDark,
    onErrorContainer = Color(0xFFFECACA)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun NilkanthDairyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) {
        ExtendedColors(
            success = EmeraldDarkAccent,
            successContainer = EmeraldContainerDark,
            onSuccessContainer = Color(0xFFBBF7D0),
            warning = Color(0xFFFBBF24),
            warningContainer = AmberWarningContainerDark,
            onWarningContainer = Color(0xFFFDE68A),
            info = Color(0xFF38BDF8),
            infoContainer = SkyInfoContainerDark,
            onInfoContainer = Color(0xFFBAE6FD),
            navyHeader = Color(0xFF0B1528),
            onNavyHeader = Color(0xFFF1F5F9),
            cardBorder = DarkOutline
        )
    } else {
        ExtendedColors(
            success = EmeraldSecondary,
            successContainer = EmeraldContainerLight,
            onSuccessContainer = EmeraldOnContainerLight,
            warning = AmberWarning,
            warningContainer = AmberWarningContainerLight,
            onWarningContainer = Color(0xFF78350F),
            info = SkyInfo,
            infoContainer = SkyInfoContainerLight,
            onInfoContainer = Color(0xFF0C4A6E),
            navyHeader = NavyPrimary,
            onNavyHeader = Color.White,
            cardBorder = LightOutline
        )
    }

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
