package com.slate.launcher.core.model

import kotlinx.serialization.Serializable

/**
 * Smart app drawer categories modeled after Smart Launcher's ergonomic classification.
 */
@Serializable
enum class AppCategory(val displayName: String, val sortOrder: Int) {
    COMMUNICATION("Communication", 0),
    INTERNET("Internet", 1),
    MEDIA("Media", 2),
    GAMES("Games", 3),
    PRODUCTIVITY("Productivity", 4),
    FINANCE("Finance", 5),
    PHOTOGRAPHY("Photography", 6),
    UTILITIES("Utilities", 7),
    SETTINGS("Settings", 8),
}
