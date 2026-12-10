package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = DarkEmeraldPrimary,
    onPrimary = Color(0xFF003734),
    primaryContainer = DarkEmeraldContainer,
    onPrimaryContainer = ThermalEmeraldContainer,
    secondary = DarkMaounaSecondary,
    onSecondary = Color(0xFF033822),
    secondaryContainer = Color(0xFF1A4734),
    onSecondaryContainer = MaounaOliveContainer,
    tertiary = DarkAmberTertiary,
    onTertiary = Color(0xFF472A00),
    tertiaryContainer = Color(0xFF663E00),
    onTertiaryContainer = TravertineAmberContainer,
    background = DarkForestBackground,
    onBackground = DarkInk,
    surface = DarkForestSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkForestSurfaceVariant,
    onSurfaceVariant = DarkMuted,
    outline = Color(0xFF3E4E4B)
)

private val LightColorScheme = lightColorScheme(
    primary = ThermalEmerald,
    onPrimary = Color.White,
    primaryContainer = ThermalEmeraldContainer,
    onPrimaryContainer = OnThermalEmeraldContainer,
    secondary = MaounaOlive,
    onSecondary = Color.White,
    secondaryContainer = MaounaOliveContainer,
    onSecondaryContainer = OnMaounaOliveContainer,
    tertiary = TravertineAmber,
    onTertiary = Color.White,
    tertiaryContainer = TravertineAmberContainer,
    onTertiaryContainer = OnTravertineAmberContainer,
    background = LimestoneBackground,
    onBackground = SlateInk,
    surface = LimestoneSurface,
    onSurface = SlateInk,
    surfaceVariant = LimestoneSurfaceVariant,
    onSurfaceVariant = SlateMuted,
    outline = LimestoneOutline
)

val MasarShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MasarGuelmaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MasarTypography,
        shapes = MasarShapes,
        content = content
    )
}
