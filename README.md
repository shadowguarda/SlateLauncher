# Slate Launcher

A modern, modular Android Home Launcher built with Jetpack Compose, Material 3, Hilt, Room, and DataStore.

## Architecture
- `:app` — `HomeActivity` (`HOME` & `DEFAULT`), `SlateApplication`, root navigation
- `:core:model` — Domain models (`AppItem`, `AppCategory`, layout/theme/gesture configs)
- `:core:data` — `LauncherApps` discovery & callback, `AppCategorizer`, Room database, DataStore preferences
- `:core:ui` — Ambient Theme Engine & Slate Design System
- `:feature:home`, `:feature:widgets`, `:feature:drawer`, `:feature:search`, `:feature:settings`

## Automated Builds & Releases
Every push to `main` or `v*` tag triggers GitHub Actions (`.github/workflows/release.yml`) to run unit tests, build R8-minified release & debug APKs, and publish them to the **Latest** GitHub Release.
