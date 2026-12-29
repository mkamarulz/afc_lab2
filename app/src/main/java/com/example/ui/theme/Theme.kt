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
data class PyExtendedColors(
    val warningContainer: Color,
    val warningOnContainer: Color,
    val warningBorder: Color,
    val storedValueAccent: Color,
    val storedValueContainer: Color,
    val concessionAccent: Color,
    val concessionContainer: Color,
    val lineGold: Color,
    val lineGoldDeep: Color,
    val ticketInk: Color,
)

private val LightExtendedColors = PyExtendedColors(
    warningContainer = PyWarningBgLight,
    warningOnContainer = PyWarningInkLight,
    warningBorder = PyWarningBorderLight,
    storedValueAccent = PyEmeraldLight,
    storedValueContainer = PyEmeraldContainerLight,
    concessionAccent = PyConcessionLight,
    concessionContainer = PyConcessionContainerLight,
    lineGold = PyGold,
    lineGoldDeep = PyGoldDeep,
    ticketInk = PySlate900,
)

private val DarkExtendedColors = PyExtendedColors(
    warningContainer = PyWarningBgDark,
    warningOnContainer = PyWarningInkDark,
    warningBorder = PyWarningBorderDark,
    storedValueAccent = PyEmeraldDark,
    storedValueContainer = PyEmeraldContainerDark,
    concessionAccent = PyConcessionDark,
    concessionContainer = PyConcessionContainerDark,
    lineGold = PyGold,
    lineGoldDeep = PyGoldDeep,
    ticketInk = PyTextDark,
)

val LocalPyExtendedColors = staticCompositionLocalOf { LightExtendedColors }

private val PyDarkColorScheme = darkColorScheme(
    primary = PyGold,
    onPrimary = PyGoldInk,
    primaryContainer = PyGoldContainerDark,
    onPrimaryContainer = PyGoldOnContainerDark,
    secondary = PyEmeraldDark,
    onSecondary = Color(0xFF002116),
    secondaryContainer = PyEmeraldContainerDark,
    onSecondaryContainer = PyEmeraldDark,
    tertiary = PyConcessionDark,
    onTertiary = Color(0xFF0A203E),
    tertiaryContainer = PyConcessionContainerDark,
    onTertiaryContainer = PyConcessionDark,
    background = PyCanvasDark,
    onBackground = PyTextDark,
    surface = PySurfaceDark,
    onSurface = PyTextDark,
    surfaceVariant = PySurfaceHighDark,
    onSurfaceVariant = PyTextMutedDark,
    outline = PyOutlineDark,
    outlineVariant = Color(0xFF28303D),
    error = PyErrorDark,
    onError = Color(0xFF601410),
    errorContainer = PyErrorContainerDark,
    onErrorContainer = PyErrorDark,
)

private val PyLightColorScheme = lightColorScheme(
    primary = PyGold,
    onPrimary = PyGoldInk,
    primaryContainer = PyGoldContainerLight,
    onPrimaryContainer = PyGoldOnContainerLight,
    secondary = PyEmeraldLight,
    onSecondary = Color.White,
    secondaryContainer = PyEmeraldContainerLight,
    onSecondaryContainer = PyEmeraldLight,
    tertiary = PyConcessionLight,
    onTertiary = Color.White,
    tertiaryContainer = PyConcessionContainerLight,
    onTertiaryContainer = PyConcessionLight,
    background = PyCanvasLight,
    onBackground = PySlate900,
    surface = PyCardLight,
    onSurface = PySlate900,
    surfaceVariant = PySlate100,
    onSurfaceVariant = PySlate500,
    outline = PySlate300,
    outlineVariant = PySlate200,
    error = PyErrorLight,
    onError = Color.White,
    errorContainer = PyErrorContainerLight,
    onErrorContainer = PyErrorLight,
)

val PyShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun PyFareCalculatorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) PyDarkColorScheme else PyLightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalPyExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = PyShapes,
            content = content,
        )
    }
}
