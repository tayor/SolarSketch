package app.solarsketch.android.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import app.solarsketch.android.solarsketch.data.AppThemeMode

private val LightColorScheme = lightColorScheme(
    primary = ForestPrimary,
    onPrimary = Color.White,
    primaryContainer = ForestContainer,
    onPrimaryContainer = OnForestContainer,
    secondary = SolarAmber,
    onSecondary = Color(0xFF2B1800),
    secondaryContainer = SolarAmberContainer,
    onSecondaryContainer = OnSolarAmberContainer,
    tertiary = InfoBlue,
    onTertiary = Color.White,
    tertiaryContainer = InfoBlueContainer,
    onTertiaryContainer = OnInfoBlueContainer,
    background = ParchmentBackground,
    onBackground = InkPrimaryLight,
    surface = CardSurfaceLight,
    onSurface = InkPrimaryLight,
    surfaceVariant = SoftWarmSurfaceVariant,
    onSurfaceVariant = InkSecondaryLight,
    outline = OutlineWarm,
    outlineVariant = Color(0xFFE3DDD0),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAF8F2),
    surfaceContainer = Color(0xFFF2EFE5),
    surfaceContainerHigh = Color(0xFFEBE6D9),
    surfaceContainerHighest = Color(0xFFE2DCCB),
    error = DangerRed,
    onError = Color.White,
    errorContainer = DangerRedContainer,
    onErrorContainer = OnDangerRedContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = ForestPrimaryDark,
    onPrimary = Color(0xFF072916),
    primaryContainer = ForestContainerDark,
    onPrimaryContainer = OnForestContainerDark,
    secondary = SolarAmber,
    onSecondary = Color(0xFF2B1800),
    secondaryContainer = Color(0xFF473210),
    onSecondaryContainer = Color(0xFFFFE1B0),
    tertiary = Color(0xFF7CB8F7),
    onTertiary = Color(0xFF062547),
    tertiaryContainer = Color(0xFF153252),
    onTertiaryContainer = Color(0xFFD6E8FF),
    background = WorkshopDarkBg,
    onBackground = InkPrimaryDark,
    surface = WorkshopDarkSurface,
    onSurface = InkPrimaryDark,
    surfaceVariant = WorkshopDarkSurfaceHigh,
    onSurfaceVariant = InkSecondaryDark,
    outline = WorkshopDarkOutline,
    outlineVariant = Color(0xFF28342C),
    surfaceContainerLowest = Color(0xFF0B0F0D),
    surfaceContainerLow = Color(0xFF151C18),
    surfaceContainer = Color(0xFF1C2520),
    surfaceContainerHigh = Color(0xFF243029),
    surfaceContainerHighest = Color(0xFF2D3B32),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF560A0A),
    errorContainer = Color(0xFF4A1818),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val AmoledColorScheme = DarkColorScheme.copy(
    background = AmoledBlackBg,
    surface = AmoledSurface,
    surfaceVariant = AmoledSurfaceHigh,
    outlineVariant = Color(0xFF1D2720),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF0A0E0B),
    surfaceContainer = Color(0xFF101612),
    surfaceContainerHigh = Color(0xFF17201A),
    surfaceContainerHighest = Color(0xFF1F2B23)
)

private val SolarSketchShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SolarSketchTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT_HIGH_CONTRAST,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        AppThemeMode.SYSTEM -> systemDark
        AppThemeMode.LIGHT_HIGH_CONTRAST -> false
        AppThemeMode.DARK, AppThemeMode.AMOLED_BLACK -> true
    }
    val colorScheme = when (themeMode) {
        AppThemeMode.SYSTEM -> if (systemDark) DarkColorScheme else LightColorScheme
        AppThemeMode.LIGHT_HIGH_CONTRAST -> LightColorScheme
        AppThemeMode.DARK -> DarkColorScheme
        AppThemeMode.AMOLED_BLACK -> AmoledColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SolarSketchTypography,
        shapes = SolarSketchShapes,
        content = content
    )
}
