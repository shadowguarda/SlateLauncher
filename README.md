# Slate Launcher

A next-generation, modular Android Home Launcher (`android.intent.category.HOME` + `LAUNCHER`) built with Jetpack Compose, Material 3, Hilt, Room, and DataStore.

[![Latest Release](https://img.shields.io/github/v/release/shadowguarda/SlateLauncher?style=for-the-badge)](https://github.com/shadowguarda/SlateLauncher/releases/latest)

## Features
- **15 Selectable Themes**: Ambient Auto (Material You / Wallpaper Palette), Frosted Glass (`RenderEffect` blur on API 31+), AMOLED Black, Tokyo Night, Catppuccin Mocha & Latte, Nord Frost, Gruvbox Dark, Rosé Pine, Everforest, Kanagawa, Retro 82, Green P1 Terminal, Amber P3 Terminal, and Windows Classic.
- **In-App Wallpaper Studio**: Keep your phone's system wallpaper untouched (`Device` mode), or choose from 8 built-in Slate gradient presets or any gallery image rendered **only inside Slate** with adjustable Blur (0–25dp) & Dim (0–75%).
- **3 Adaptive Home Layouts**: `Grid`, `Smart Arch` (thumb-reach arc), and `Focus List` (single-column with inline notification previews).
- **At-a-Glance & SysReadout Telemetry**: Live clock, date, battery, RAM, free storage, temperature, and network strip.
- **Smart Categorized Drawer**: Auto-categorizes apps (`ApplicationInfo.category` + heuristics + custom overrides), Left/Right/Bottom one-handed category rail, alphabetical wave scrubber, Rename App, Change Category, Pin to Dock/Favorites, and Hide.
- **Omni-Search**: Instant fuzzy/initials app search, `LauncherApps.getShortcuts`, inline math & unit evaluator (`245*1.15`, `10 km to mi`), optional single-match auto-launch, and Web / Play Store fallback.
- **Widget Stack**: Real `AppWidgetHost` + `AppWidgetManager` binding in an expandable swipeable sheet.
- **Custom Icon Engine**: Squircle, Circle, Teardrop, Rounded Square, ADW/Nova/Go third-party icon packs, Android 13+ monochrome themed icons, and off-main-thread `LruCache` icon decoding.
- **Gestures, Privacy & Backup**: Customizable Swipe Up/Down/Left/Right & Double-Tap (including optional `AccessibilityService` lock screen), `NotificationListenerService` badges & previews, `BiometricPrompt` Hidden Space, and `.slate.json` Backup/Restore.

## Architecture
- `:app` — `HomeActivity`, `SlateApplication`, `SlateNotificationListener`, `SlateAccessibilityService`
- `:core:model` — Domain models, `ThemePreset`, `WallpaperConfig`, `SlateBackup`
- `:core:data` — `AppRepository` (`LauncherApps`), `AppCategorizer`, Room DB, DataStore, `WallpaperRepository`, `SystemReadoutRepository`, `BackupRepository`
- `:core:ui` — Ambient Theme Engine, `SlateWallpaperLayer`, Glassmorphism, Spring/Haptics, Icon Pack & Shape Engine
- `:feature:home`, `:feature:drawer`, `:feature:search`, `:feature:widgets`, `:feature:settings`
