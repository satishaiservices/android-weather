package `in`.satishyadav.vatavaranam.ui.theme

/**
 * User-selectable theme mode controlling whether Vātāvaraṇam follows the
 * automatic 06:00 / 18:00 day-night cycle or locks to a single polarity.
 */
enum class ThemeMode(val label: String, val description: String) {
    AUTO(
        label = "Auto (06:00 / 18:00)",
        description = "Daylight 06:00 AM–05:59 PM, Night 06:00 PM–05:59 AM"
    ),
    DAY(
        label = "Daylight",
        description = "Always use the bright daylight palette"
    ),
    NIGHT(
        label = "Night",
        description = "Always use the low-glare night palette"
    );

    companion object {
        fun fromStoredName(name: String?): ThemeMode =
            entries.firstOrNull { it.name == name } ?: AUTO
    }
}
