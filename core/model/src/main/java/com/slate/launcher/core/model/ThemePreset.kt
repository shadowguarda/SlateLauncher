package com.slate.launcher.core.model

import kotlinx.serialization.Serializable

/**
 * Curated color & visual presets inspired by Omalauncher, SysReadout, WindowsLauncher, and Material You.
 */
@Serializable
enum class ThemePreset(
    val displayName: String,
    val isDark: Boolean,
    val primaryHex: Long,
    val secondaryHex: Long,
    val surfaceHex: Long,
    val surfaceElevatedHex: Long,
    val onSurfaceHex: Long,
    val onSurfaceMutedHex: Long,
    val borderHex: Long,
) {
    AMBIENT_AUTO("Ambient Auto", true, 0xFF9ECAFF, 0xFFBBC7DB, 0x9912161F, 0xCC1B2230, 0xFFF4F7FB, 0xFFC2CBD9, 0x2EFFFFFF),
    FROSTED_GLASS("Frosted Glass", true, 0xFFA8C7FA, 0xFFD0BCFF, 0x78141A24, 0xA81E2634, 0xFFF8FAFC, 0xFFC8D2E0, 0x38FFFFFF),
    AMOLED_BLACK("AMOLED Black", true, 0xFF9ECAFF, 0xFFBBC7DB, 0xEB000000, 0xFF0A0A0A, 0xFFFFFFFF, 0xFFB0B8C4, 0x26FFFFFF),
    TOKYO_NIGHT("Tokyo Night", true, 0xFF7AA2F7, 0xFFBB9AF7, 0xE61A1B26, 0xF224283B, 0xFFC0CAF5, 0xFF7AA2F7, 0x337AA2F7),
    CATPPUCCIN_MOCHA("Catppuccin Mocha", true, 0xFFCBA6F7, 0xFFF5C2E7, 0xE61E1E2E, 0xF2313244, 0xFFCDD6F4, 0xFFA6ADC8, 0x33CBA6F7),
    CATPPUCCIN_LATTE("Catppuccin Latte", false, 0xFF8839EF, 0xFF1E66F5, 0xD9EFF1F5, 0xF2E6E9EF, 0xFF4C4F69, 0xFF6C6F85, 0x294C4F69),
    NORD("Nord Frost", true, 0xFF88C0D0, 0xFF81A1C1, 0xE62E3440, 0xF23B4252, 0xFFECEFF4, 0xFFD8DEE9, 0x3388C0D0),
    GRUVBOX("Gruvbox Dark", true, 0xFFFABD2F, 0xFFFE8019, 0xE6282828, 0xF23C3836, 0xFFEBDBB2, 0xFFBDAE93, 0x33FABD2F),
    ROSE_PINE("Rosé Pine", true, 0xFFEBBCBA, 0xFFC4A7E7, 0xE6191724, 0xF226233A, 0xFFE0DEF4, 0xFF908CAA, 0x33EBBCBA),
    EVERFOREST("Everforest", true, 0xFFA7C080, 0xFF83C092, 0xE6272E33, 0xF2374145, 0xFFD3C6AA, 0xFF9DA9A0, 0x33A7C080),
    KANAGAWA("Kanagawa", true, 0xFF7E9CD8, 0xFF957FB8, 0xE61F1F28, 0xF22A2A37, 0xFFDCD7BA, 0xFFC8C093, 0x337E9CD8),
    RETRO_82("Retro 82", true, 0xFFFF2A85, 0xFF00F0FF, 0xE6120B24, 0xF21F123D, 0xFFFCE8FF, 0xFF00F0FF, 0x44FF2A85),
    GREEN_PHOSPHOR("Green P1 Terminal", true, 0xFF39FF14, 0xFF00C853, 0xEB041206, 0xF5071E0B, 0xFF5CFF3B, 0xFF28B814, 0x4439FF14),
    AMBER_P3("Amber P3 Terminal", true, 0xFFFFB000, 0xFFFF8C00, 0xEB140C02, 0xF5221504, 0xFFFFCA4B, 0xFFD98A00, 0x44FFB000),
    WINDOWS_CLASSIC("Windows Classic", true, 0xFF008080, 0xFFC0C0C0, 0xEB004E4E, 0xF21C2A36, 0xFFFFFFFF, 0xFFD4D0C8, 0x4DFFFFFF),
}
