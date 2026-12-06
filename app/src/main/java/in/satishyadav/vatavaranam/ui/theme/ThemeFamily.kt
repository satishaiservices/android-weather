package `in`.satishyadav.vatavaranam.ui.theme

import androidx.compose.ui.graphics.Color

data class ThemePaletteColors(
    val paletteName: String,
    val background: Color,
    val surface: Color,
    val primary: Color,
    val onSurface: Color,
    val onPrimary: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val secondary: Color,
    val outline: Color
)

/**
 * Five curated paired Daylight / Night theme families for Vātāvaraṇam.
 * Defaults to [COFFEE].
 */
enum class ThemeFamily(
    val displayName: String,
    val daylight: ThemePaletteColors,
    val night: ThemePaletteColors
) {
    COFFEE(
        displayName = "Coffee",
        daylight = ThemePaletteColors(
            paletteName = "Latte",
            background = Color(0xFFFAF4EE),
            surface = Color(0xFFEFE4D8),
            primary = Color(0xFF5C341E),
            onSurface = Color(0xFF23150D),
            onPrimary = Color(0xFFFAF4EE),
            surfaceVariant = Color(0xFFE5D5C4),
            onSurfaceVariant = Color(0xFF533E30),
            secondary = Color(0xFF7D5339),
            outline = Color(0xFFCBB6A2)
        ),
        night = ThemePaletteColors(
            paletteName = "Espresso",
            background = Color(0xFF18110D),
            surface = Color(0xFF261B14),
            primary = Color(0xFFDFB48C),
            onSurface = Color(0xFFF4ECE4),
            onPrimary = Color(0xFF2A180D),
            surfaceVariant = Color(0xFF34261D),
            onSurfaceVariant = Color(0xFFCDBBA9),
            secondary = Color(0xFFC3966F),
            outline = Color(0xFF523E30)
        )
    ),
    AQUATIC_BLUE(
        displayName = "Aquatic Blue",
        daylight = ThemePaletteColors(
            paletteName = "Mist",
            background = Color(0xFFF2F5F8),
            surface = Color(0xFFE1E8EF),
            primary = Color(0xFF0277BD),
            onSurface = Color(0xFF102027),
            onPrimary = Color(0xFFFFFFFF),
            surfaceVariant = Color(0xFFD2DCE6),
            onSurfaceVariant = Color(0xFF374C59),
            secondary = Color(0xFF0288D1),
            outline = Color(0xFFB0C1D0)
        ),
        night = ThemePaletteColors(
            paletteName = "Abyss",
            background = Color(0xFF0E151B),
            surface = Color(0xFF18242E),
            primary = Color(0xFF4FC3F7),
            onSurface = Color(0xFFE8F1F5),
            onPrimary = Color(0xFF072331),
            surfaceVariant = Color(0xFF223341),
            onSurfaceVariant = Color(0xFFB3C7D6),
            secondary = Color(0xFF81D4FA),
            outline = Color(0xFF33495B)
        )
    ),
    LAVENDER(
        displayName = "Lavender",
        daylight = ThemePaletteColors(
            paletteName = "Lilac",
            background = Color(0xFFF6F3FA),
            surface = Color(0xFFEAE2F5),
            primary = Color(0xFF6A1B9A),
            onSurface = Color(0xFF1E102B),
            onPrimary = Color(0xFFFFFFFF),
            surfaceVariant = Color(0xFFDFD3EE),
            onSurfaceVariant = Color(0xFF4B375E),
            secondary = Color(0xFF8E24AA),
            outline = Color(0xFFC2B2D8)
        ),
        night = ThemePaletteColors(
            paletteName = "Velvet",
            background = Color(0xFF16121E),
            surface = Color(0xFF231C30),
            primary = Color(0xFFCE93D8),
            onSurface = Color(0xFFF2ECF8),
            onPrimary = Color(0xFF2B1233),
            surfaceVariant = Color(0xFF302642),
            onSurfaceVariant = Color(0xFFC7B8D9),
            secondary = Color(0xFFBA68C8),
            outline = Color(0xFF4A3B62)
        )
    ),
    EMERALD_SAGE(
        displayName = "Emerald Sage",
        daylight = ThemePaletteColors(
            paletteName = "Mint",
            background = Color(0xFFF1F6F3),
            surface = Color(0xFFE0ECE5),
            primary = Color(0xFF1B5E20),
            onSurface = Color(0xFF0E2412),
            onPrimary = Color(0xFFFFFFFF),
            surfaceVariant = Color(0xFFD0E1D7),
            onSurfaceVariant = Color(0xFF314D39),
            secondary = Color(0xFF2E7D32),
            outline = Color(0xFFAEC6B7)
        ),
        night = ThemePaletteColors(
            paletteName = "Forest",
            background = Color(0xFF0F1713),
            surface = Color(0xFF192720),
            primary = Color(0xFF81C784),
            onSurface = Color(0xFFE6F2EA),
            onPrimary = Color(0xFF0D2912),
            surfaceVariant = Color(0xFF23362C),
            onSurfaceVariant = Color(0xFFB3CCB9),
            secondary = Color(0xFFA5D6A7),
            outline = Color(0xFF354F41)
        )
    ),
    CRIMSON_SLATE(
        displayName = "Crimson Slate",
        daylight = ThemePaletteColors(
            paletteName = "Alabaster",
            background = Color(0xFFF7F3F3),
            surface = Color(0xFFECE2E3),
            primary = Color(0xFF9A1B2E),
            onSurface = Color(0xFF261013),
            onPrimary = Color(0xFFFFFFFF),
            surfaceVariant = Color(0xFFE0D2D4),
            onSurfaceVariant = Color(0xFF58383D),
            secondary = Color(0xFFB71C1C),
            outline = Color(0xFFC9B2B6)
        ),
        night = ThemePaletteColors(
            paletteName = "Obsidian",
            background = Color(0xFF171112),
            surface = Color(0xFF261C1D),
            primary = Color(0xFFEF9A9A),
            onSurface = Color(0xFFF5EBEB),
            onPrimary = Color(0xFF3B1014),
            surfaceVariant = Color(0xFF352729),
            onSurfaceVariant = Color(0xFFD4BCBF),
            secondary = Color(0xFFE57373),
            outline = Color(0xFF533C3F)
        )
    );

    companion object {
        val DEFAULT: ThemeFamily = COFFEE

        fun fromStoredName(name: String?): ThemeFamily =
            entries.firstOrNull { it.name == name } ?: DEFAULT
    }
}
