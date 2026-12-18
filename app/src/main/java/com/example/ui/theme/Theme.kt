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

enum class AppearanceMode(val label: String) {
    NIGHT("Night"),
    DAY("Day"),
    SYSTEM("System")
}

data class NoorayaExtraColors(
    val isNight: Boolean,
    val cardBorder: Color,
    val cardElevated: Color,
    val gold: Color,
    val goldContainer: Color,
    val emerald: Color,
    val emeraldContainer: Color,
    val textTertiary: Color,
    val navBarBackground: Color
)

val LocalNoorayaColors = staticCompositionLocalOf {
    NoorayaExtraColors(
        isNight = true,
        cardBorder = MidnightBorder,
        cardElevated = MidnightCardElevated,
        gold = NoorayaGold,
        goldContainer = NoorayaGoldContainer,
        emerald = NoorayaEmerald,
        emeraldContainer = NoorayaEmeraldContainer,
        textTertiary = NightTextTertiary,
        navBarBackground = Color(0xE615171C)
    )
}

private val NoorayaDarkColorScheme = darkColorScheme(
    primary = NoorayaGold,
    onPrimary = ObsidianBlack,
    primaryContainer = NoorayaGoldContainer,
    onPrimaryContainer = NoorayaGoldBright,
    secondary = NoorayaEmerald,
    onSecondary = Color.White,
    secondaryContainer = NoorayaEmeraldContainer,
    onSecondaryContainer = NoorayaEmeraldBright,
    tertiary = SukoonViolet,
    onTertiary = Color.White,
    background = ObsidianBlack,
    onBackground = NightTextPrimary,
    surface = MidnightSurface,
    onSurface = NightTextPrimary,
    surfaceVariant = MidnightCard,
    onSurfaceVariant = NightTextSecondary,
    outline = MidnightBorder,
    error = CrimsonRose,
    onError = Color.White
)

private val NoorayaLightColorScheme = lightColorScheme(
    primary = DayGold,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF7E9C4),
    onPrimaryContainer = Color(0xFF4A3706),
    secondary = DayEmerald,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD6EFE2),
    onSecondaryContainer = Color(0xFF0A3822),
    tertiary = SukoonViolet,
    onTertiary = Color.White,
    background = ParchmentWhite,
    onBackground = DayTextPrimary,
    surface = ParchmentSurface,
    onSurface = DayTextPrimary,
    surfaceVariant = ParchmentCard,
    onSurfaceVariant = DayTextSecondary,
    outline = ParchmentBorder,
    error = CrimsonRose,
    onError = Color.White
)

private val NoorayaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun NoorayaTheme(
    appearanceMode: AppearanceMode = AppearanceMode.NIGHT,
    content: @Composable () -> Unit
) {
    val isNight = when (appearanceMode) {
        AppearanceMode.NIGHT -> true
        AppearanceMode.DAY -> false
        AppearanceMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (isNight) NoorayaDarkColorScheme else NoorayaLightColorScheme
    val extraColors = if (isNight) {
        NoorayaExtraColors(
            isNight = true,
            cardBorder = MidnightBorder,
            cardElevated = MidnightCardElevated,
            gold = NoorayaGold,
            goldContainer = NoorayaGoldContainer,
            emerald = NoorayaEmerald,
            emeraldContainer = NoorayaEmeraldContainer,
            textTertiary = NightTextTertiary,
            navBarBackground = Color(0xEE14171D)
        )
    } else {
        NoorayaExtraColors(
            isNight = false,
            cardBorder = ParchmentBorder,
            cardElevated = Color(0xFFFAF8F3),
            gold = DayGold,
            goldContainer = Color(0xFFF6ECD1),
            emerald = DayEmerald,
            emeraldContainer = Color(0xFFDFF2E8),
            textTertiary = Color(0xFF7D8592),
            navBarBackground = Color(0xEEFFFFFF)
        )
    }

    CompositionLocalProvider(LocalNoorayaColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NoorayaTypography,
            shapes = NoorayaShapes,
            content = content
        )
    }
}
