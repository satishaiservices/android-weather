package `in`.satishyadav.vatavaranam.ui.theme

import android.app.Activity
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

data class ActiveThemeMetadata(
    val family: ThemeFamily = ThemeFamily.DEFAULT,
    val mode: ThemeMode = ThemeMode.AUTO,
    val isNight: Boolean = false,
    val palette: ThemePaletteColors = ThemeFamily.DEFAULT.daylight
)

val LocalVatavaranamTheme = staticCompositionLocalOf { ActiveThemeMetadata() }

private val VatavaranamTypography = Typography(
    displayLarge = TextStyle(
        fontSize = 64.sp,
        lineHeight = 68.sp,
        fontWeight = FontWeight.Light,
        letterSpacing = (-1.5).sp
    ),
    headlineMedium = TextStyle(
        fontSize = 26.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Medium
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Normal
    ),
    bodyMedium = TextStyle(
        fontSize = 13.sp,
        lineHeight = 19.sp,
        fontWeight = FontWeight.Normal
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium
    )
)

fun ThemeFamily.toColorScheme(isNight: Boolean): ColorScheme {
    val palette = if (isNight) night else daylight
    return if (isNight) {
        darkColorScheme(
            primary = palette.primary,
            onPrimary = palette.onPrimary,
            primaryContainer = palette.surfaceVariant,
            onPrimaryContainer = palette.onSurface,
            secondary = palette.secondary,
            onSecondary = palette.onPrimary,
            secondaryContainer = palette.surface,
            onSecondaryContainer = palette.onSurface,
            background = palette.background,
            onBackground = palette.onSurface,
            surface = palette.surface,
            onSurface = palette.onSurface,
            surfaceVariant = palette.surfaceVariant,
            onSurfaceVariant = palette.onSurfaceVariant,
            outline = palette.outline
        )
    } else {
        lightColorScheme(
            primary = palette.primary,
            onPrimary = palette.onPrimary,
            primaryContainer = palette.surfaceVariant,
            onPrimaryContainer = palette.onSurface,
            secondary = palette.secondary,
            onSecondary = palette.onPrimary,
            secondaryContainer = palette.surface,
            onSecondaryContainer = palette.onSurface,
            background = palette.background,
            onBackground = palette.onSurface,
            surface = palette.surface,
            onSurface = palette.onSurface,
            surfaceVariant = palette.surfaceVariant,
            onSurfaceVariant = palette.onSurfaceVariant,
            outline = palette.outline
        )
    }
}

@Composable
fun VatavaranamTheme(
    family: ThemeFamily = ThemeFamily.DEFAULT,
    mode: ThemeMode = ThemeMode.AUTO,
    isNight: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = if (isNight) family.night else family.daylight
    val colorScheme = family.toColorScheme(isNight)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !isNight
            insetsController.isAppearanceLightNavigationBars = !isNight
        }
    }

    val metadata = ActiveThemeMetadata(
        family = family,
        mode = mode,
        isNight = isNight,
        palette = palette
    )

    CompositionLocalProvider(LocalVatavaranamTheme provides metadata) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = VatavaranamTypography,
            content = content
        )
    }
}
