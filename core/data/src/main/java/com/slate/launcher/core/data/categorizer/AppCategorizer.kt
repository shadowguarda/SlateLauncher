package com.slate.launcher.core.data.categorizer

import android.content.pm.ApplicationInfo
import android.os.Build
import com.slate.launcher.core.model.AppCategory
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Classifies installed applications into Smart Launcher-style categories using
 * Android's Play Store metadata (`ApplicationInfo.category` on API 26+) combined with
 * package-name and label heuristics.
 */
@Singleton
class AppCategorizer @Inject constructor() {

    fun classify(
        packageName: String,
        label: String,
        appInfo: ApplicationInfo,
    ): AppCategory {
        val category = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            appInfo.category
        } else {
            ApplicationInfo.CATEGORY_UNDEFINED
        }
        return classify(packageName, label, category)
    }

    internal fun classify(
        packageName: String,
        label: String,
        appCategory: Int,
    ): AppCategory {
        val pkg = packageName.lowercase()
        val name = label.lowercase()

        // 1. High-confidence package/keyword heuristics first for core system & common apps
        heuristicCategory(pkg, name)?.let { return it }

        // 2. Android API 26+ ApplicationInfo.category metadata
        when (appCategory) {
            ApplicationInfo.CATEGORY_GAME -> return AppCategory.GAMES
            ApplicationInfo.CATEGORY_AUDIO,
            ApplicationInfo.CATEGORY_VIDEO -> return AppCategory.MEDIA
            ApplicationInfo.CATEGORY_IMAGE -> return AppCategory.PHOTOGRAPHY
            ApplicationInfo.CATEGORY_SOCIAL -> return AppCategory.COMMUNICATION
            ApplicationInfo.CATEGORY_NEWS -> return AppCategory.INTERNET
            ApplicationInfo.CATEGORY_MAPS -> return AppCategory.UTILITIES
            ApplicationInfo.CATEGORY_PRODUCTIVITY -> return AppCategory.PRODUCTIVITY
            ApplicationInfo.CATEGORY_ACCESSIBILITY -> return AppCategory.SETTINGS
        }

        // 3. Fallback
        return AppCategory.UTILITIES
    }

    private fun heuristicCategory(pkg: String, name: String): AppCategory? {
        return when {
            pkg.contains("settings") || pkg.contains("permission") || pkg.contains("setupwizard") ->
                AppCategory.SETTINGS

            pkg.contains("dialer") || pkg.contains("messaging") || pkg.contains("mms") ||
                pkg.contains("contacts") || pkg.contains("whatsapp") || pkg.contains("telegram") ||
                pkg.contains("signal") || pkg.contains("discord") || pkg.contains("slack") ||
                pkg.contains("gmail") || pkg == "com.google.android.gm" || pkg.contains("mail") ||
                pkg.contains("messages") || name.contains("gmail") ->
                AppCategory.COMMUNICATION

            pkg.contains("chrome") || pkg.contains("browser") || pkg.contains("firefox") ||
                pkg.contains("brave") || pkg.contains("duckduckgo") || pkg.contains("opera") ||
                pkg.contains("reddit") || pkg.contains("wikipedia") ->
                AppCategory.INTERNET

            pkg.contains("camera") || pkg.contains("gallery") || pkg.contains("photos") ||
                pkg.contains("lightroom") || pkg.contains("snapseed") ->
                AppCategory.PHOTOGRAPHY

            pkg.contains("spotify") || pkg.contains("youtube") || pkg.contains("netflix") ||
                pkg.contains("music") || pkg.contains("vlc") || pkg.contains("podcast") ||
                pkg.contains("twitch") || pkg.contains("plex") ->
                AppCategory.MEDIA

            pkg.contains("bank") || pkg.contains("wallet") || pkg.contains("paypal") ||
                pkg.contains("venmo") || pkg.contains("cashapp") || pkg.contains("finance") ||
                name.contains("bank") || name.contains("wallet") ->
                AppCategory.FINANCE

            pkg.contains("docs") || pkg.contains("sheets") || pkg.contains("notion") ||
                pkg.contains("keep") || pkg.contains("notes") || pkg.contains("calendar") ||
                pkg.contains("todo") || pkg.contains("obsidian") || pkg.contains("drive") ->
                AppCategory.PRODUCTIVITY

            pkg.contains("game") || name.contains("chess") || name.contains("sudoku") ->
                AppCategory.GAMES

            else -> null
        }
    }
}
